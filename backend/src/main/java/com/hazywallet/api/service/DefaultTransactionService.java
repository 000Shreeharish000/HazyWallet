package com.hazywallet.api.service;

import com.hazywallet.api.dto.TransactionDTO;
import com.hazywallet.api.dto.TransactionRequest;
import com.hazywallet.api.entity.*;
import com.hazywallet.api.exception.DailyLimitExceededException;
import com.hazywallet.api.exception.ResourceNotFoundException;
import com.hazywallet.api.mapper.DtoMapper;
import com.hazywallet.api.repository.MerchantRepository;
import com.hazywallet.api.repository.TransactionRepository;
import com.hazywallet.api.repository.UserRepository;
import com.hazywallet.api.repository.WalletRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service("defaultTransactionService")
public class DefaultTransactionService implements TransactionService {

    private static final Logger logger = LoggerFactory.getLogger(DefaultTransactionService.class);

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final MerchantRepository merchantRepository;
    private final TransactionRepository transactionRepository;
    private final PaymentStrategyFactory paymentStrategyFactory;
    private final NotificationSubject notificationSubject;
    private final DtoMapper dtoMapper;
    
    // We can conditionally use Kafka or log if template is not available or mock it for compile safety
    private final KafkaTemplate<String, String> kafkaTemplate;

    public DefaultTransactionService(
            UserRepository userRepository,
            WalletRepository walletRepository,
            MerchantRepository merchantRepository,
            TransactionRepository transactionRepository,
            PaymentStrategyFactory paymentStrategyFactory,
            NotificationSubject notificationSubject,
            DtoMapper dtoMapper,
            org.springframework.beans.factory.annotation.Autowired(required = false) KafkaTemplate<String, String> kafkaTemplate) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.merchantRepository = merchantRepository;
        this.transactionRepository = transactionRepository;
        this.paymentStrategyFactory = paymentStrategyFactory;
        this.notificationSubject = notificationSubject;
        this.dtoMapper = dtoMapper;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    @Transactional
    public TransactionDTO createTransaction(Long senderUserId, TransactionRequest request) {
        logger.info("Initiating transaction processing for user: {}", senderUserId);
        
        PaymentMethod method;
        try {
            method = PaymentMethod.valueOf(request.getPaymentMethod().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid payment method: " + request.getPaymentMethod());
        }

        Wallet senderWallet = null;
        Wallet receiverWallet = null;
        Merchant merchant = null;

        // Resolve Sender Wallet (unless it's a card deposit where cards are external sources)
        if (method != PaymentMethod.CARD) {
            senderWallet = walletRepository.findByUser_Id(senderUserId)
                    .orElseThrow(() -> new ResourceNotFoundException("Sender wallet not found"));
            
            // Check Daily Limits
            checkDailyLimit(senderWallet, request.getAmount());
        }

        // Resolve Receiver Wallet
        if (method == PaymentMethod.CARD) {
            // Card deposit credits the user's own wallet
            receiverWallet = walletRepository.findByUser_Id(senderUserId)
                    .orElseThrow(() -> new ResourceNotFoundException("Target wallet not found for card deposit"));
        } else {
            // Find receiver
            if (request.getReceiverWalletId() != null) {
                receiverWallet = walletRepository.findById(request.getReceiverWalletId())
                        .orElseThrow(() -> new ResourceNotFoundException("Receiver wallet not found"));
            } else if (request.getReceiverEmail() != null) {
                User recUser = userRepository.findByEmail(request.getReceiverEmail())
                        .orElseThrow(() -> new ResourceNotFoundException("Receiver user not found"));
                receiverWallet = walletRepository.findByUser_Id(recUser.getId())
                        .orElseThrow(() -> new ResourceNotFoundException("Receiver wallet not found"));
            } else if (request.getUpiId() != null) {
                merchant = merchantRepository.findByUpiId(request.getUpiId())
                        .orElseThrow(() -> new ResourceNotFoundException("Merchant not found with UPI ID: " + request.getUpiId()));
                receiverWallet = walletRepository.findByUser_Id(merchant.getOwner().getId())
                        .orElseThrow(() -> new ResourceNotFoundException("Merchant owner wallet not found"));
            } else if (request.getMerchantId() != null) {
                merchant = merchantRepository.findById(request.getMerchantId())
                        .orElseThrow(() -> new ResourceNotFoundException("Merchant not found"));
                receiverWallet = walletRepository.findByUser_Id(merchant.getOwner().getId())
                        .orElseThrow(() -> new ResourceNotFoundException("Merchant owner wallet not found"));
            } else {
                throw new IllegalArgumentException("Missing transfer destination details (email, wallet ID, UPI, or merchant ID)");
            }
        }

        // Apply payment strategy using Factory
        PaymentStrategy strategy = paymentStrategyFactory.getStrategy(request.getPaymentMethod());
        Transaction transaction = strategy.executePayment(senderWallet, receiverWallet, request.getAmount(), request);

        // Link merchant if applicable
        if (merchant != null) {
            transaction.setMerchant(merchant);
        }

        // Save states
        if (senderWallet != null) {
            walletRepository.save(senderWallet);
        }
        if (receiverWallet != null) {
            walletRepository.save(receiverWallet);
        }

        // Save transaction record
        Transaction savedTransaction = transactionRepository.save(transaction);

        // Publish to Kafka Event Bus
        publishTransactionEvent(savedTransaction);

        // Notify Observers
        notificationSubject.notifyObservers(savedTransaction);

        return dtoMapper.toTransactionDTO(savedTransaction);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionDTO> getTransactionHistory(Long userId) {
        Wallet wallet = walletRepository.findByUser_Id(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));
        
        List<Transaction> txs = transactionRepository.findBySenderWallet_WalletIdOrReceiverWallet_WalletIdOrderByCreatedAtDesc(
                wallet.getWalletId(), wallet.getWalletId());
        
        return txs.stream()
                .map(dtoMapper::toTransactionDTO)
                .collect(Collectors.toList());
    }

    private void checkDailyLimit(Wallet wallet, BigDecimal amount) {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        // Fetch all transactions today where sender is this wallet
        List<Transaction> todayTxs = transactionRepository.findBySenderWallet_WalletIdOrReceiverWallet_WalletIdOrderByCreatedAtDesc(
                wallet.getWalletId(), wallet.getWalletId());

        BigDecimal todaySpent = todayTxs.stream()
                .filter(t -> t.getCreatedAt().isAfter(startOfDay))
                .filter(t -> t.getSenderWallet() != null && t.getSenderWallet().getWalletId().equals(wallet.getWalletId()))
                .filter(t -> t.getStatus() == TransactionStatus.SUCCESS)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalProjected = todaySpent.add(amount);
        if (totalProjected.compareTo(wallet.getDailyLimit()) > 0) {
            throw new DailyLimitExceededException(String.format("Daily limit exceeded. Limit: %s, Today's Spent: %s, Attempted: %s",
                    wallet.getDailyLimit(), todaySpent, amount));
        }
    }

    private void publishTransactionEvent(Transaction tx) {
        try {
            String message = String.format("{\"transactionId\":\"%s\",\"amount\":%s,\"status\":\"%s\",\"sender\":\"%s\",\"receiver\":\"%s\"}",
                    tx.getTransactionId(), tx.getAmount(), tx.getStatus(),
                    tx.getSenderWallet() != null ? tx.getSenderWallet().getUser().getEmail() : "Card",
                    tx.getReceiverWallet() != null ? tx.getReceiverWallet().getUser().getEmail() : "External");
            
            logger.info("[KAFKA EVENT] Publishing message to 'transactions' topic: {}", message);
            if (kafkaTemplate != null) {
                kafkaTemplate.send("transactions", tx.getTransactionId(), message);
            } else {
                logger.info("[KAFKA EVENT] Kafka is not configured. Simulating event publish.");
            }
        } catch (Exception ex) {
            logger.error("Failed to publish event to Kafka", ex);
            // We do not roll back the transaction if event publishing fails to keep transactions robust
        }
    }
}
