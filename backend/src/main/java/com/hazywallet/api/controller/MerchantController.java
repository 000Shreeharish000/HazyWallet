package com.hazywallet.api.controller;

import com.hazywallet.api.dto.MerchantDTO;
import com.hazywallet.api.security.UserPrincipal;
import com.hazywallet.api.service.MerchantService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/merchants")
public class MerchantController {

    private final MerchantService merchantService;

    public MerchantController(MerchantService merchantService) {
        this.merchantService = merchantService;
    }

    @PostMapping
    public ResponseEntity<MerchantDTO> createMerchant(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody MerchantDTO merchantDTO) {
        MerchantDTO created = merchantService.createMerchant(principal.getId(), merchantDTO);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<MerchantDTO>> getAllMerchants() {
        List<MerchantDTO> merchants = merchantService.getAllMerchants();
        return ResponseEntity.ok(merchants);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MerchantDTO> getMerchantById(@PathVariable Long id) {
        MerchantDTO merchant = merchantService.getMerchantById(id);
        return ResponseEntity.ok(merchant);
    }
}
