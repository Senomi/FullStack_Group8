package com.sis.analytics.integration.port.dto;

import java.time.LocalDate;

/** An academic year such as 2025/2026 (owned by Member 02). */
public record AcademicYearInfo(
        Long id,
        String name,
        LocalDate startDate,
        LocalDate endDate,
        boolean current) {

    /** True when {@code date} lies between the start and end date (both inclusive). */
    public boolean contains(LocalDate date) {
        return date != null && startDate != null && endDate != null
                && !date.isBefore(startDate) && !date.isAfter(endDate);
    }
}
