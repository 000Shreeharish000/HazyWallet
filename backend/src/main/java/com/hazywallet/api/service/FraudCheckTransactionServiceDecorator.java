package com.hazywallet.api.service;

import com.hazywallet.api.dto.TransactionDTO;
import com.hazywallet.api.dto.TransactionRequest;
import com.hazywallet.api.exception.FraudSuspicionException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@Primary
public class FraudCheckTransactionServiceDecorator implements TransactionService {

    private final TransactionService delegate;
    private final AIService aiService;

    public FraudCheckTransactionServiceDecorator(
            @Qualifier("defaultTransactionService") TransactionService delegate,
            AIService aiService) {
        this.delegate = delegate;
        this.aiService = aiService;
    }

    @Override
    public TransactionDTO createTransaction(Long senderUserId, TransactionRequest request) {
        // Intercept and evaluate risk using the AI Agent pipeline
        Double riskScore = aiService.assessTransactionRisk(senderUserId, request);
        
        if (riskScore > 0.8) {
            throw new FraudSuspicionException(String.format(
                    "Transaction blocked: High fraud risk score of %.2f (exceeds threshold 0.80).", riskScore));
        }

        // Delegate execution
        TransactionDTO dto = delegate.createTransaction(senderUserId, request);
        
        // Add final assessed risk score to the response payload
        dto.setRiskScore(riskScore);
        return dto;
    }

    @Override
    public List<TransactionDTO> getTransactionHistory(Long userId) {
        return delegate.getTransactionHistory(userId);
    }
}
