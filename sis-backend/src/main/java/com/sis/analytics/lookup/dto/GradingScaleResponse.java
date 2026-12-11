package com.sis.analytics.lookup.dto;

import com.sis.analytics.calculation.model.GradeBand;

import java.math.BigDecimal;

/** One grade of the grading scale (marks range null for AB and MC). */
public record GradingScaleResponse(
        String grade,
        Integer minMarks,
        Integer maxMarks,
        BigDecimal gradePoint,
        boolean countsInGpa,
        boolean passing) {

    public static GradingScaleResponse from(GradeBand band) {
        return new GradingScaleResponse(band.grade(), band.minMarks(), band.maxMarks(), band.gradePoint(),
                band.countsInGpa(), band.passing());
    }
}
