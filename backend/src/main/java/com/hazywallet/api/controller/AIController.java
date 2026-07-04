package com.hazywallet.api.controller;

import com.hazywallet.api.dto.AIReportDTO;
import com.hazywallet.api.security.UserPrincipal;
import com.hazywallet.api.service.AIService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AIController {

    private final AIService aiService;

    public AIController(AIService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/report")
    public ResponseEntity<AIReportDTO> generateReport(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody Map<String, String> requestBody) {
        String type = requestBody.getOrDefault("type", "WEEKLY");
        AIReportDTO report = aiService.generateUserReport(principal.getId(), type);
        return new ResponseEntity<>(report, HttpStatus.CREATED);
    }

    @GetMapping("/reports")
    public ResponseEntity<List<AIReportDTO>> getUserReports(@AuthenticationPrincipal UserPrincipal principal) {
        List<AIReportDTO> reports = aiService.getUserReports(principal.getId());
        return ResponseEntity.ok(reports);
    }
}
