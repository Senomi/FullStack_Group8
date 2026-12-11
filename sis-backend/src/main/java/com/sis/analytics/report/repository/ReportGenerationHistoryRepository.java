package com.sis.analytics.report.repository;

import com.sis.analytics.report.entity.ReportGenerationHistory;
import com.sis.analytics.report.entity.ReportType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReportGenerationHistoryRepository extends JpaRepository<ReportGenerationHistory, Long> {

    Page<ReportGenerationHistory> findAllByOrderByGeneratedAtDescIdDesc(Pageable pageable);

    Page<ReportGenerationHistory> findByReportTypeOrderByGeneratedAtDescIdDesc(ReportType reportType, Pageable pageable);
}
