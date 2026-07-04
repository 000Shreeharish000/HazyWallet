package com.hazywallet.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionRequest {

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
    private BigDecimal amount;

    @NotNull(message = "Payment method is required")
    private String paymentMethod; // UPI, WALLET, CARD

    private String receiverEmail; // For email transfers

    private Long receiverWalletId; // For wallet-to-wallet

    private String upiId; // For UPI merchant payments

    private Long merchantId; // For merchant payments

    private String gatewayName; // STRIPE, PAYPAL (for third-party adapters)
    
    private String cardNumber;
    private String cardExpiry;
    private String cardCvv;
}
