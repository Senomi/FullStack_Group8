package com.sis.analytics.deanslist.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** "Am I on a Dean's List?" for the logged-in student, across all academic years. */
public record MyDeansListResponse(Long studentId, boolean onDeansList, List<Entry> entries) {

    /** One academic year in which the student is listed. */
    public record Entry(Long academicYearId, String academicYearName, int position, int studyYear,
                        BigDecimal yearGpa, LocalDateTime generatedAt) {
    }
}
