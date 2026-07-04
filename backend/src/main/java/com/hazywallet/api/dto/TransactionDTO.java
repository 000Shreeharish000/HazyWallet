package com.hazywallet.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionDTO {
    private String transactionId;
    private Long senderWalletId;
    private String senderEmail;
    private String senderName;
    private Long receiverWalletId;
    private String receiverEmail;
    private String receiverName;
    private BigDecimal amount;
    private String status;
    private String paymentMethod;
    private Long merchantId;
    private String merchantBusinessName;
    private Double riskScore;
    private LocalDateTime createdAt;
}
