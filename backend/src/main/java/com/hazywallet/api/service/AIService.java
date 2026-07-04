package com.hazywallet.api.service;

import com.hazywallet.api.dto.AIReportDTO;
import com.hazywallet.api.dto.TransactionRequest;
import java.util.List;

public interface AIService {
    Double assessTransactionRisk(Long userId, TransactionRequest request);
    AIReportDTO generateUserReport(Long userId, String reportType);
    List<AIReportDTO> getUserReports(Long userId);
}
