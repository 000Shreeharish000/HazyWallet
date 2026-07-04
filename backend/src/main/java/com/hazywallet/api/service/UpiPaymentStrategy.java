package com.hazywallet.api.service;

import com.hazywallet.api.dto.TransactionRequest;
import com.hazywallet.api.entity.PaymentMethod;
import com.hazywallet.api.entity.Transaction;
import com.hazywallet.api.entity.TransactionStatus;
import com.hazywallet.api.entity.Wallet;
import com.hazywallet.api.exception.InsufficientFundsException;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;

@Service("UPI_PAYMENT")
public class UpiPaymentStrategy implements PaymentStrategy {

    @Override
    public Transaction executePayment(Wallet sender, Wallet receiver, BigDecimal amount, TransactionRequest request) {
        if (sender == null) {
            throw new IllegalArgumentException("UPI payments require a sender wallet");
        }

        if (sender.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient funds for UPI payment. Current balance: " + sender.getBalance());
        }

        // Deduct from sender
        sender.setBalance(sender.getBalance().subtract(amount));

        // Credit receiver (if receiver exists inside the system)
        if (receiver != null) {
            receiver.setBalance(receiver.getBalance().add(amount));
        }

        return Transaction.builder()
                .senderWallet(sender)
                .receiverWallet(receiver)
                .amount(amount)
                .paymentMethod(PaymentMethod.UPI)
                .status(TransactionStatus.SUCCESS)
                .build();
    }
}
