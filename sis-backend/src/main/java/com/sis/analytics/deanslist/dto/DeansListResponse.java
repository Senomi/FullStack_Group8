package com.sis.analytics.deanslist.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * The current Dean's List of an academic year.
 *
 * @param studyYear the {@code year} filter that was applied (year of study), or {@code null}
 * @param stale     a published mark changed after generation; an admin should regenerate
 */
public record DeansListResponse(
        Long academicYearId,
        String academicYearName,
        int version,
        LocalDateTime generatedAt,
        String generatedBy,
        boolean stale,
        Integer studyYear,
        List<DeansListEntryResponse> entries) {
}
