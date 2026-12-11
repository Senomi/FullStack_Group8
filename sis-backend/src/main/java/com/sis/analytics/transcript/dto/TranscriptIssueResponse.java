package com.sis.analytics.transcript.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Result of issuing an official transcript. */
public record TranscriptIssueResponse(
        String transcriptNo,
        Long studentId,
        String registrationNo,
        LocalDateTime issuedAt,
        BigDecimal cgpa,
        String degreeClass,
        String snapshotHash,
        String verifyUrl,
        boolean pdfStored) {
}
