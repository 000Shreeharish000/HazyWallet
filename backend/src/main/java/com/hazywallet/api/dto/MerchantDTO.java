package com.hazywallet.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MerchantDTO {
    private Long merchantId;
    private String businessName;
    private Long ownerId;
    private String ownerName;
    private String upiId;
    private String category;
    private Double rating;
}
