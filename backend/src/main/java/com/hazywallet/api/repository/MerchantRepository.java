package com.hazywallet.api.repository;

import com.hazywallet.api.entity.Merchant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface MerchantRepository extends JpaRepository<Merchant, Long> {
    Optional<Merchant> findByUpiId(String upiId);
    List<Merchant> findByCategory(String category);
}
