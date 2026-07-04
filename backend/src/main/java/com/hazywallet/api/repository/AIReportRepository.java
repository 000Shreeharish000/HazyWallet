package com.hazywallet.api.repository;

import com.hazywallet.api.entity.AIReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AIReportRepository extends JpaRepository<AIReport, Long> {
    List<AIReport> findByUser_IdOrderByCreatedAtDesc(Long userId);
}
