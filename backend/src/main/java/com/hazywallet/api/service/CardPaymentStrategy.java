package com.hazywallet.api.service;

import com.hazywallet.api.dto.TransactionRequest;
import com.hazywallet.api.entity.PaymentMethod;
import com.hazywallet.api.entity.Transaction;
import com.hazywallet.api.entity.TransactionStatus;
import com.hazywallet.api.entity.Wallet;
import com.hazywallet.api.exception.CustomException;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;

@Service("CARD_PAYMENT")
public class CardPaymentStrategy implements PaymentStrategy {

    private final List<PaymentGatewayAdapter> gatewayAdapters;

    public CardPaymentStrategy(List<PaymentGatewayAdapter> gatewayAdapters) {
        this.gatewayAdapters = gatewayAdapters;
    }

    @Override
    public Transaction executePayment(Wallet sender, Wallet receiver, BigDecimal amount, TransactionRequest request) {
        if (receiver == null) {
            throw new IllegalArgumentException("Card payment requires a target wallet (receiver)");
        }

        // Determine which gateway adapter to use
        String selectedGateway = request.getGatewayName() != null ? request.getGatewayName() : "STRIPE";
        PaymentGatewayAdapter adapter = gatewayAdapters.stream()
                .filter(a -> a.getGatewayName().equalsIgnoreCase(selectedGateway))
                .findFirst()
                .orElseThrow(() -> new CustomException("No payment adapter found for gateway: " + selectedGateway));

        String cardDetails = String.format("Card: %s, Expiry: %s", request.getCardNumber(), request.getCardExpiry());
        
        // Execute payment via adapter
        boolean isSuccess = adapter.processExternalPayment(cardDetails, amount);

        if (!isSuccess) {
            return Transaction.builder()
                    .senderWallet(sender)
                    .receiverWallet(receiver)
                    .amount(amount)
                    .paymentMethod(PaymentMethod.CARD)
                    .status(TransactionStatus.FAILED)
                    .build();
        }

        // Credit target wallet
        receiver.setBalance(receiver.getBalance().add(amount));

        return Transaction.builder()
                .senderWallet(sender)
                .receiverWallet(receiver)
                .amount(amount)
                .paymentMethod(PaymentMethod.CARD)
                .status(TransactionStatus.SUCCESS)
                .build();
    }
}
