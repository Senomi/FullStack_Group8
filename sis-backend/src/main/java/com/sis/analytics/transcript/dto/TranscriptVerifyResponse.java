package com.sis.analytics.transcript.dto;

import com.sis.analytics.transcript.entity.TranscriptStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Public verification result: valid or not, plus limited facts only (name, programme, CGPA,
 * issue date). Never the marks (section 8.6).
 *
 * @param status {@code null} when no transcript has this number
 */
public record TranscriptVerifyResponse(
        String transcriptNo,
        boolean valid,
        TranscriptStatus status,
        String studentName,
        String programme,
        BigDecimal cgpa,
        LocalDate issueDate,
        String message) {
}
