package com.hazywallet.api.service;

import com.hazywallet.api.dto.TransactionDTO;
import com.hazywallet.api.dto.TransactionRequest;
import java.util.List;

public interface TransactionService {
    TransactionDTO createTransaction(Long senderUserId, TransactionRequest request);
    List<TransactionDTO> getTransactionHistory(Long userId);
}
