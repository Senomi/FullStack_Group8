package com.sis.analytics.integration.port.dto;

/** One subject in a student's CONFIRMED semester registration (owned by Member 02). */
public record RegisteredSubjectInfo(Long studentId, Long semesterId, Long subjectId) {
}
