package com.hazywallet.api.controller;

import com.hazywallet.api.dto.WalletDTO;
import com.hazywallet.api.security.UserPrincipal;
import com.hazywallet.api.service.WalletService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/wallets")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @GetMapping("/me")
    public ResponseEntity<WalletDTO> getMyWallet(@AuthenticationPrincipal UserPrincipal principal) {
        WalletDTO wallet = walletService.getWalletByUserId(principal.getId());
        return ResponseEntity.ok(wallet);
    }

    @PutMapping("/me/limit")
    public ResponseEntity<WalletDTO> updateDailyLimit(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody Map<String, BigDecimal> requestBody) {
        BigDecimal newLimit = requestBody.get("limit");
        if (newLimit == null) {
            throw new IllegalArgumentException("Field 'limit' is required");
        }
        WalletDTO wallet = walletService.updateDailyLimit(principal.getId(), newLimit);
        return ResponseEntity.ok(wallet);
    }

    @PostMapping("/me/deposit")
    public ResponseEntity<WalletDTO> depositFunds(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody Map<String, BigDecimal> requestBody) {
        BigDecimal amount = requestBody.get("amount");
        if (amount == null) {
            throw new IllegalArgumentException("Field 'amount' is required");
        }
        WalletDTO wallet = walletService.depositMockFunds(principal.getId(), amount);
        return ResponseEntity.ok(wallet);
    }
}
