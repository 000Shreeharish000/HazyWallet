package com.hazywallet.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WalletDTO {
    private Long walletId;
    private Long userId;
    private String userEmail;
    private BigDecimal balance;
    private String currency;
    private BigDecimal dailyLimit;
    private String status;
}
