package com.hazywallet.api.mapper;

import com.hazywallet.api.dto.*;
import com.hazywallet.api.entity.*;
import org.springframework.stereotype.Component;

@Component
public class DtoMapper {

    public UserDTO toUserDTO(User user) {
        if (user == null) return null;
        return UserDTO.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole().name())
                .status(user.getStatus().name())
                .createdAt(user.getCreatedAt())
                .build();
    }

    public WalletDTO toWalletDTO(Wallet wallet) {
        if (wallet == null) return null;
        return WalletDTO.builder()
                .walletId(wallet.getWalletId())
                .userId(wallet.getUser().getId())
                .userEmail(wallet.getUser().getEmail())
                .balance(wallet.getBalance())
                .currency(wallet.getCurrency())
                .dailyLimit(wallet.getDailyLimit())
                .status(wallet.getStatus().name())
                .build();
    }

    public TransactionDTO toTransactionDTO(Transaction transaction) {
        if (transaction == null) return null;

        TransactionDTO.TransactionDTOBuilder builder = TransactionDTO.builder()
                .transactionId(transaction.getTransactionId())
                .amount(transaction.getAmount())
                .status(transaction.getStatus().name())
                .paymentMethod(transaction.getPaymentMethod().name())
                .riskScore(transaction.getRiskScore())
                .createdAt(transaction.getCreatedAt());

        if (transaction.getSenderWallet() != null) {
            builder.senderWalletId(transaction.getSenderWallet().getWalletId())
                   .senderEmail(transaction.getSenderWallet().getUser().getEmail())
                   .senderName(transaction.getSenderWallet().getUser().getName());
        }

        if (transaction.getReceiverWallet() != null) {
            builder.receiverWalletId(transaction.getReceiverWallet().getWalletId())
                   .receiverEmail(transaction.getReceiverWallet().getUser().getEmail())
                   .receiverName(transaction.getReceiverWallet().getUser().getName());
        }

        if (transaction.getMerchant() != null) {
            builder.merchantId(transaction.getMerchant().getMerchantId())
                   .merchantBusinessName(transaction.getMerchant().getBusinessName());
        }

        return builder.build();
    }

    public MerchantDTO toMerchantDTO(Merchant merchant) {
        if (merchant == null) return null;
        return MerchantDTO.builder()
                .merchantId(merchant.getMerchantId())
                .businessName(merchant.getBusinessName())
                .ownerId(merchant.getOwner().getId())
                .ownerName(merchant.getOwner().getName())
                .upiId(merchant.getUpiId())
                .category(merchant.getCategory())
                .rating(merchant.getRating())
                .build();
    }

    public NotificationDTO toNotificationDTO(Notification notification) {
        if (notification == null) return null;
        return NotificationDTO.builder()
                .id(notification.getId())
                .userId(notification.getUser().getId())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .status(notification.getStatus().name())
                .type(notification.getType())
                .createdAt(notification.getCreatedAt())
                .build();
    }

    public AIReportDTO toAIReportDTO(AIReport report) {
        if (report == null) return null;
        return AIReportDTO.builder()
                .id(report.getId())
                .userId(report.getUser().getId())
                .type(report.getType())
                .summary(report.getSummary())
                .riskLevel(report.getRiskLevel().name())
                .createdAt(report.getCreatedAt())
                .build();
    }
}
