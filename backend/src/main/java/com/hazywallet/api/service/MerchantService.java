package com.hazywallet.api.service;

import com.hazywallet.api.dto.MerchantDTO;
import java.util.List;

public interface MerchantService {
    MerchantDTO createMerchant(Long ownerId, MerchantDTO request);
    List<MerchantDTO> getAllMerchants();
    MerchantDTO getMerchantById(Long id);
}
