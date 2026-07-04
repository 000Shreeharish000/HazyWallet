package com.hazywallet.api.service;

import com.hazywallet.api.dto.TransactionRequest;
import com.hazywallet.api.entity.PaymentMethod;
import com.hazywallet.api.entity.Transaction;
import com.hazywallet.api.entity.TransactionStatus;
import com.hazywallet.api.entity.Wallet;
import com.hazywallet.api.exception.InsufficientFundsException;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;

@Service("WALLET_PAYMENT")
public class WalletPaymentStrategy implements PaymentStrategy {

    @Override
    public Transaction executePayment(Wallet sender, Wallet receiver, BigDecimal amount, TransactionRequest request) {
        if (sender == null || receiver == null) {
            throw new IllegalArgumentException("Wallet transfer requires both sender and receiver wallets");
        }

        if (sender.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient funds in sender wallet. Current balance: " + sender.getBalance());
        }

        // Adjust balances
        sender.setBalance(sender.getBalance().subtract(amount));
        receiver.setBalance(receiver.getBalance().add(amount));

        return Transaction.builder()
                .senderWallet(sender)
                .receiverWallet(receiver)
                .amount(amount)
                .paymentMethod(PaymentMethod.WALLET)
                .status(TransactionStatus.SUCCESS)
                .build();
    }
}
