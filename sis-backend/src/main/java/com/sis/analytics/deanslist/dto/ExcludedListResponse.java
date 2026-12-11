package com.sis.analytics.deanslist.dto;

import java.time.LocalDateTime;
import java.util.List;

/** Students excluded from an academic year's current Dean's List. */
public record ExcludedListResponse(
        Long academicYearId,
        String academicYearName,
        int version,
        LocalDateTime generatedAt,
        boolean stale,
        List<ExcludedStudentResponse> entries) {
}
