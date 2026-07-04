package com.hazywallet.api.service;

import com.hazywallet.api.dto.AIReportDTO;
import com.hazywallet.api.dto.TransactionRequest;
import com.hazywallet.api.entity.*;
import com.hazywallet.api.exception.ResourceNotFoundException;
import com.hazywallet.api.mapper.DtoMapper;
import com.hazywallet.api.repository.AIReportRepository;
import com.hazywallet.api.repository.TransactionRepository;
import com.hazywallet.api.repository.UserRepository;
import com.hazywallet.api.repository.WalletRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AIServiceImpl implements AIService {

    private static final Logger logger = LoggerFactory.getLogger(AIServiceImpl.class);

    private final AIReportRepository aiReportRepository;
    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final DtoMapper dtoMapper;

    public AIServiceImpl(
            AIReportRepository aiReportRepository,
            UserRepository userRepository,
            WalletRepository walletRepository,
            TransactionRepository transactionRepository,
            DtoMapper dtoMapper) {
        this.aiReportRepository = aiReportRepository;
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
        this.dtoMapper = dtoMapper;
    }

    @Override
    public Double assessTransactionRisk(Long userId, TransactionRequest request) {
        logger.info("[AI PIPELINE] Triggering risk assessment agents pipeline...");

        // 1. Payment Agent: Assesses basic payment parameters
        logger.info("[AI] Payment Agent: Checking parameters. Method: {}, Amount: {}", request.getPaymentMethod(), request.getAmount());
        double baseRisk = 0.05;

        // 2. Fraud Agent: Inspects velocity and high-risk signals
        logger.info("[AI] Fraud Agent: Analyzing transaction context...");
        double fraudFactor = 0.0;
        
        // High amount triggers fraud alarms
        if (request.getAmount().compareTo(new BigDecimal("4000.00")) > 0) {
            fraudFactor += 0.80; // Suspicious single large amount
            logger.warn("[AI] Fraud Agent Alert: High value transaction detected!");
        } else if (request.getAmount().compareTo(new BigDecimal("1000.00")) > 0) {
            fraudFactor += 0.40;
        }

        // Test flag: Card starting with '9999' is simulated as stolen/high fraud
        if (request.getCardNumber() != null && request.getCardNumber().startsWith("9999")) {
            fraudFactor += 0.90;
            logger.warn("[AI] Fraud Agent Alert: Blacklisted card number detected!");
        }

        // 3. Risk Agent: Computes composite risk score
        double finalRiskScore = baseRisk + fraudFactor;
        if (finalRiskScore > 1.0) {
            finalRiskScore = 1.0;
        }

        logger.info("[AI] Risk Agent: Final composite risk score evaluated at: {}", finalRiskScore);
        return finalRiskScore;
    }

    @Override
    @Transactional
    public AIReportDTO generateUserReport(Long userId, String reportType) {
        logger.info("[AI PIPELINE] Generating Insight Report for user: {}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        Wallet wallet = walletRepository.findByUser_Id(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));

        // Fetch user transaction history to give to agents
        List<Transaction> txs = transactionRepository.findBySenderWallet_WalletIdOrReceiverWallet_WalletIdOrderByCreatedAtDesc(
                wallet.getWalletId(), wallet.getWalletId());

        BigDecimal totalDebited = txs.stream()
                .filter(t -> t.getSenderWallet() != null && t.getSenderWallet().getWalletId().equals(wallet.getWalletId()))
                .filter(t -> t.getStatus() == TransactionStatus.SUCCESS)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 4. Budget Agent: Audit spending profiles
        logger.info("[AI] Budget Agent: Auditing user transaction patterns...");
        String budgetFeedback = totalDebited.compareTo(BigDecimal.ZERO) == 0 ? 
                "No debit transactions found. Your spending is at $0.00, meaning you are fully within budget!" :
                String.format("You have spent a total of $%s this session. The Budget Agent notes that your daily limit is set to $%s. You have utilized %.1f%% of your daily capacity.",
                        totalDebited, wallet.getDailyLimit(), 
                        totalDebited.multiply(new BigDecimal(100)).divide(wallet.getDailyLimit(), 1, BigDecimal.ROUND_HALF_UP).doubleValue());

        // 5. Recommendation Agent: Create custom suggestions
        logger.info("[AI] Recommendation Agent: Constructing tailored financial saving recommendations...");
        String recommendation = totalDebited.compareTo(new BigDecimal("100.00")) > 0 ?
                "Recommendation Agent Suggestion: You have moderate spending on dining/shopping. Try transferring funds using peer-to-peer UPI mode for eligible discounts, or keep a reserves buffer of $200.00 in your wallet." :
                "Recommendation Agent Suggestion: Your spending levels are outstandingly low. To maximize utility, explore our Merchant ratings panel to discover top businesses in food, grocery and tech categories.";

        // 6. Customer Support Agent: Draft closing advice
        logger.info("[AI] Customer Support Agent: Finalizing report tone...");
        String supportContact = "Customer Support Agent Note: If any transactions listed in this analysis were unauthorized, you can freeze your wallet instantly from the limits dashboard or request immediate human support.";

        // Assemble agents pipeline responses
        String reportSummary = String.format(
                "### HazyWallet AI Insights Report (%s)\n\n" +
                "**1. Budget Analysis (Budget Agent)**\n%s\n\n" +
                "**2. Saving Opportunities (Recommendation Agent)**\n%s\n\n" +
                "**3. Security & Safety (Customer Support Agent)**\n%s",
                reportType.toUpperCase(), budgetFeedback, recommendation, supportContact
        );

        RiskLevel calculatedRisk = totalDebited.compareTo(new BigDecimal("3000.00")) > 0 ? RiskLevel.HIGH :
                (totalDebited.compareTo(new BigDecimal("1000.00")) > 0 ? RiskLevel.MEDIUM : RiskLevel.LOW);

        AIReport report = AIReport.builder()
                .user(user)
                .type(reportType.toUpperCase())
                .summary(reportSummary)
                .riskLevel(calculatedRisk)
                .createdAt(LocalDateTime.now())
                .build();

        AIReport saved = aiReportRepository.save(report);
        return dtoMapper.toAIReportDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AIReportDTO> getUserReports(Long userId) {
        return aiReportRepository.findByUser_IdOrderByCreatedAtDesc(userId).stream()
                .map(dtoMapper::toAIReportDTO)
                .collect(Collectors.toList());
    }
}
