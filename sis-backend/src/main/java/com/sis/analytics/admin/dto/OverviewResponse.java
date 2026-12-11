package com.sis.analytics.admin.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * University-level KPIs for the admin dashboard.
 *
 * @param passRate passing grades / graded published results, as a percentage (AB counts as a fail, MC is left out)
 */
public record OverviewResponse(
        long totalStudents,
        long activeStudents,
        long studentsWithResults,
        BigDecimal averageCgpa,
        BigDecimal passRate,
        long publishedResults,
        long subjectsWithResults,
        List<ClassCount> degreeClassDistribution,
        List<BatchSummary> batches,
        LocalDateTime generatedAt) {
}
