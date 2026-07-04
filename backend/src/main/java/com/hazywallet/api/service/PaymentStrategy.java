package com.hazywallet.api.service;

import com.hazywallet.api.dto.TransactionRequest;
import com.hazywallet.api.entity.Transaction;
import com.hazywallet.api.entity.Wallet;
import java.math.BigDecimal;

public interface PaymentStrategy {
    Transaction executePayment(Wallet sender, Wallet receiver, BigDecimal amount, TransactionRequest request);
}
