package com.sis.analytics.transcript.model;

import java.math.BigDecimal;
import java.util.List;

/** One curriculum semester on a transcript with its GPA ({@code null} when nothing counted yet). */
public record TranscriptSemester(
        int level,
        int semesterNo,
        String label,
        BigDecimal gpa,
        int credits,
        List<TranscriptSubject> subjects) {
}
