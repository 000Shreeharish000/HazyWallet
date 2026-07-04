package com.hazywallet.api.service;

import com.hazywallet.api.dto.WalletDTO;
import com.hazywallet.api.entity.Wallet;
import com.hazywallet.api.exception.ResourceNotFoundException;
import com.hazywallet.api.mapper.DtoMapper;
import com.hazywallet.api.repository.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;

@Service
public class WalletServiceImpl implements WalletService {

    private final WalletRepository walletRepository;
    private final DtoMapper dtoMapper;

    public WalletServiceImpl(WalletRepository walletRepository, DtoMapper dtoMapper) {
        this.walletRepository = walletRepository;
        this.dtoMapper = dtoMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public WalletDTO getWalletByUserId(Long userId) {
        Wallet wallet = walletRepository.findByUser_Id(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found for user: " + userId));
        return dtoMapper.toWalletDTO(wallet);
    }

    @Override
    @Transactional
    public WalletDTO updateDailyLimit(Long userId, BigDecimal newLimit) {
        if (newLimit.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Daily limit cannot be negative");
        }
        Wallet wallet = walletRepository.findByUser_Id(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found for user: " + userId));
        
        wallet.setDailyLimit(newLimit);
        Wallet saved = walletRepository.save(wallet);
        return dtoMapper.toWalletDTO(saved);
    }

    @Override
    @Transactional
    public WalletDTO depositMockFunds(Long userId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }
        Wallet wallet = walletRepository.findByUser_Id(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found for user: " + userId));

        wallet.setBalance(wallet.getBalance().add(amount));
        Wallet saved = walletRepository.save(wallet);
        return dtoMapper.toWalletDTO(saved);
    }
}
