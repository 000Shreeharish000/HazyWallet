package com.hazywallet.api.repository;

import com.hazywallet.api.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, String> {
    List<Transaction> findBySenderWallet_WalletIdOrReceiverWallet_WalletIdOrderByCreatedAtDesc(Long senderWalletId, Long receiverWalletId);
    List<Transaction> findByMerchant_MerchantIdOrderByCreatedAtDesc(Long merchantId);
}
