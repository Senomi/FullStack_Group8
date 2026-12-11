package com.sis.analytics.integration.port.dto;

/**
 * An APPROVED repeat application (owned by Member 02).
 *
 * @param targetSemesterId semester in which the repeat is sat
 */
public record RepeatApplicationInfo(Long id, Long studentId, Long subjectId, Long targetSemesterId) {
}
