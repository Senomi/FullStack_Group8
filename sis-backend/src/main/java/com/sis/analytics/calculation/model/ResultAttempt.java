package com.sis.analytics.calculation.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * One PUBLISHED examination result (Member 03), joined with its subject and semester (Member 02).
 * <p>
 * The subject fields describe where the subject sits in the curriculum (level and semester
 * number); the sitting fields describe when this attempt was taken. They differ for repeats.
 *
 * @param chronology sortable key of the sitting semester (earlier sittings are smaller)
 */
public record ResultAttempt(
        Long resultId,
        Long studentId,
        Long subjectId,
        String subjectCode,
        String subjectName,
        int credits,
        int level,
        int semesterNo,
        SubjectStream stream,
        boolean gpaSubject,
        Long semesterId,
        Long academicYearId,
        long chronology,
        String grade,
        BigDecimal marks,
        LocalDateTime publishedAt) {
}
