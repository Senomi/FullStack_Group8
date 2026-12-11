package com.sis.analytics.integration.port.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * A PUBLISHED examination result (owned by Member 03). After a revision this is the
 * corrected row.
 *
 * @param totalMarks whole-mark total, {@code null} for ABSENT and MEDICAL rows
 * @param grade      A+ to E, or AB (absent) or MC (medical)
 */
public record PublishedResultInfo(
        Long resultId,
        Long studentId,
        Long subjectId,
        Long semesterId,
        BigDecimal totalMarks,
        String grade,
        LocalDateTime publishedAt) {
}
