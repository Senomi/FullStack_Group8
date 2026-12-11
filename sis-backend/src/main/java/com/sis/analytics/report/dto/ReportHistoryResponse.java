package com.sis.analytics.report.dto;

import com.sis.analytics.report.entity.ReportGenerationHistory;
import com.sis.analytics.report.entity.ReportType;

import java.time.LocalDateTime;

public record ReportHistoryResponse(
        Long id,
        ReportType reportType,
        String reference,
        String details,
        int itemCount,
        String generatedBy,
        LocalDateTime generatedAt) {

    public static ReportHistoryResponse from(ReportGenerationHistory entity) {
        return new ReportHistoryResponse(entity.getId(), entity.getReportType(), entity.getReference(),
                entity.getDetails(), entity.getItemCount(), entity.getGeneratedBy(), entity.getGeneratedAt());
    }
}
