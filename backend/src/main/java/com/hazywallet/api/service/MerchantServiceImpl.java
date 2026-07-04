package com.hazywallet.api.service;

import com.hazywallet.api.dto.MerchantDTO;
import com.hazywallet.api.entity.Merchant;
import com.hazywallet.api.entity.User;
import com.hazywallet.api.exception.ResourceNotFoundException;
import com.hazywallet.api.mapper.DtoMapper;
import com.hazywallet.api.repository.MerchantRepository;
import com.hazywallet.api.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MerchantServiceImpl implements MerchantService {

    private final MerchantRepository merchantRepository;
    private final UserRepository userRepository;
    private final DtoMapper dtoMapper;

    public MerchantServiceImpl(MerchantRepository merchantRepository, UserRepository userRepository, DtoMapper dtoMapper) {
        this.merchantRepository = merchantRepository;
        this.userRepository = userRepository;
        this.dtoMapper = dtoMapper;
    }

    @Override
    @Transactional
    public MerchantDTO createMerchant(Long ownerId, MerchantDTO request) {
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Owner user profile not found"));

        Merchant merchant = Merchant.builder()
                .businessName(request.getBusinessName())
                .owner(owner)
                .upiId(request.getUpiId())
                .category(request.getCategory())
                .rating(5.0) // default rating for new merchants
                .build();

        Merchant saved = merchantRepository.save(merchant);
        return dtoMapper.toMerchantDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MerchantDTO> getAllMerchants() {
        return merchantRepository.findAll().stream()
                .map(dtoMapper::toMerchantDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public MerchantDTO getMerchantById(Long id) {
        Merchant m = merchantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Merchant not found with ID: " + id));
        return dtoMapper.toMerchantDTO(m);
    }
}
