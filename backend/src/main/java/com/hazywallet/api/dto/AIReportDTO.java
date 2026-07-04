package com.hazywallet.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AIReportDTO {
    private Long id;
    private Long userId;
    private String type;
    private String summary;
    private String riskLevel;
    private LocalDateTime createdAt;
}
