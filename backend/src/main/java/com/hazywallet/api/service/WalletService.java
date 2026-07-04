package com.hazywallet.api.service;

import com.hazywallet.api.dto.WalletDTO;
import java.math.BigDecimal;

public interface WalletService {
    WalletDTO getWalletByUserId(Long userId);
    WalletDTO updateDailyLimit(Long userId, BigDecimal newLimit);
    WalletDTO depositMockFunds(Long userId, BigDecimal amount);
}
