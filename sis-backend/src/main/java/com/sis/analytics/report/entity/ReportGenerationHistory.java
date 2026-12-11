package com.sis.analytics.report.entity;

import com.sis.analytics.support.persistence.AnalyticsBaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/** One line of table {@code report_generation_history}: who generated which report and when. */
@Entity
@Table(name = "report_generation_history")
public class ReportGenerationHistory extends AnalyticsBaseEntity {

    @Enumerated(EnumType.STRING)
    @Column(name = "report_type", nullable = false, length = 20, columnDefinition = "VARCHAR(20)")
    private ReportType reportType;

    /** What the report is about, for example a transcript number, "Batch 2022" or "2024/2025". */
    @Column(name = "reference", nullable = false, length = 100)
    private String reference;

    @Column(name = "details", length = 500)
    private String details;

    @Column(name = "item_count", nullable = false)
    private int itemCount;

    @Column(name = "generated_by_user_id")
    private Long generatedByUserId;

    @Column(name = "generated_by", length = 100)
    private String generatedBy;

    @Column(name = "generated_at", nullable = false)
    private LocalDateTime generatedAt;

    protected ReportGenerationHistory() {
        // for JPA
    }

    public ReportGenerationHistory(ReportType reportType, String reference, String details, int itemCount,
                                   Long generatedByUserId, String generatedBy, LocalDateTime generatedAt) {
        this.reportType = reportType;
        this.reference = reference;
        this.details = details;
        this.itemCount = itemCount;
        this.generatedByUserId = generatedByUserId;
        this.generatedBy = generatedBy;
        this.generatedAt = generatedAt;
    }

    public ReportType getReportType() {
        return reportType;
    }

    public String getReference() {
        return reference;
    }

    public String getDetails() {
        return details;
    }

    public int getItemCount() {
        return itemCount;
    }

    public Long getGeneratedByUserId() {
        return generatedByUserId;
    }

    public String getGeneratedBy() {
        return generatedBy;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }
}
