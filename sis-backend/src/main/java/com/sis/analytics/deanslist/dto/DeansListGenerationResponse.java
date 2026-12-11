package com.sis.analytics.deanslist.dto;

import java.time.LocalDateTime;

/** Result of generating (or regenerating) a Dean's List. */
public record DeansListGenerationResponse(
        Long academicYearId,
        String academicYearName,
        int version,
        LocalDateTime generatedAt,
        int candidates,
        int listed,
        int excluded) {
}
