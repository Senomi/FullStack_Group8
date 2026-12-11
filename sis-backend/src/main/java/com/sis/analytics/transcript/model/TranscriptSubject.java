package com.sis.analytics.transcript.model;

import java.math.BigDecimal;

/**
 * One subject line on a transcript. {@code grade} is the grade used for GPA
 * (a normal repeat shows the capped grade); {@code gradePoint} is {@code null} for MC.
 */
public record TranscriptSubject(
        String code,
        String name,
        int credits,
        String grade,
        BigDecimal gradePoint,
        boolean gpaSubject,
        boolean repeat,
        boolean medicalResit) {
}
