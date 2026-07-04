package com.hazywallet.api.controller;

import com.hazywallet.api.dto.TransactionDTO;
import com.hazywallet.api.dto.TransactionRequest;
import com.hazywallet.api.security.UserPrincipal;
import com.hazywallet.api.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    public ResponseEntity<TransactionDTO> initiateTransaction(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody TransactionRequest request) {
        TransactionDTO dto = transactionService.createTransaction(principal.getId(), request);
        return new ResponseEntity<>(dto, HttpStatus.CREATED);
    }

    @GetMapping("/history")
    public ResponseEntity<List<TransactionDTO>> getTransactionHistory(@AuthenticationPrincipal UserPrincipal principal) {
        List<TransactionDTO> history = transactionService.getTransactionHistory(principal.getId());
        return ResponseEntity.ok(history);
    }
}
