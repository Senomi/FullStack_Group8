package com.sis.analytics.transcript.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Everything printed on a transcript (section 8.6). For an issued transcript this object is
 * stored as a canonical JSON snapshot and hashed with SHA-256, so it can be verified and
 * re-printed exactly as issued.
 *
 * @param gpaCredits    credits counted in the CGPA
 * @param creditsEarned credits of passed subjects (non-GPA subjects included)
 * @param degreeClass   degree class label, {@code null} before any GPA exists
 * @param generatedOn   date the figures were calculated
 */
public record TranscriptData(
        String universityName,
        String facultyName,
        Long studentId,
        String registrationNo,
        String studentName,
        String programme,
        Integer intakeYear,
        List<TranscriptSemester> semesters,
        List<TranscriptYear> years,
        BigDecimal computerScienceGpa,
        BigDecimal electronicsGpa,
        BigDecimal cgpa,
        int gpaCredits,
        int creditsEarned,
        String degreeClass,
        LocalDate generatedOn) {
}
