package com.sis.analytics.integration.port.dto;

/** A semester (number 1 or 2) of an academic year (owned by Member 02). */
public record SemesterInfo(Long id, Long academicYearId, int number) {
}
