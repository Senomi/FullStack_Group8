package com.sis.analytics.admin.dto;

import java.math.BigDecimal;

/** Headline figures of one batch (intake year). */
public record BatchSummary(
        Integer intakeYear,
        long students,
        long activeStudents,
        long studentsWithResults,
        BigDecimal averageCgpa) {
}
