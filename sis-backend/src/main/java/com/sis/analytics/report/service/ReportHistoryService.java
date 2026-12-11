package com.sis.analytics.report.service;

import com.sis.analytics.report.dto.ReportHistoryResponse;
import com.sis.analytics.report.entity.ReportGenerationHistory;
import com.sis.analytics.report.entity.ReportType;
import com.sis.analytics.report.repository.ReportGenerationHistoryRepository;
import com.sis.analytics.support.security.CurrentUser;
import com.sis.analytics.support.web.AnalyticsPage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/** Report generation history: transcripts issued, rankings and Dean's Lists generated. */
@Service
public class ReportHistoryService {

    private final ReportGenerationHistoryRepository repository;

    public ReportHistoryService(ReportGenerationHistoryRepository repository) {
        this.repository = repository;
    }

    /** Adds a line; runs inside the caller's transaction so it is saved only if the report is. */
    @Transactional
    public void record(ReportType type, String reference, String details, int itemCount, CurrentUser user) {
        repository.save(new ReportGenerationHistory(type, reference, truncate(details, 500), itemCount,
                user == null ? null : user.userId(), user == null ? null : user.username(), LocalDateTime.now()));
    }

    @Transactional(readOnly = true)
    public AnalyticsPage<ReportHistoryResponse> list(ReportType type, int page, int size) {
        PageRequest request = PageRequest.of(Math.max(0, page), Math.max(1, Math.min(size, 100)));
        Page<ReportGenerationHistory> result = type == null
                ? repository.findAllByOrderByGeneratedAtDescIdDesc(request)
                : repository.findByReportTypeOrderByGeneratedAtDescIdDesc(type, request);
        return AnalyticsPage.of(result.getContent().stream().map(ReportHistoryResponse::from).toList(),
                result.getNumber(), result.getSize(), result.getTotalElements());
    }

    private static String truncate(String value, int max) {
        return value == null || value.length() <= max ? value : value.substring(0, max);
    }
}
