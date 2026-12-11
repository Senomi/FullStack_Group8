package com.sis.analytics.calculation.model;

import java.math.BigDecimal;

/**
 * Pass rate and mark statistics for a set of published results (section 8.3).
 *
 * @param results      published results considered
 * @param graded       results with a real grade (MC excluded); the pass-rate denominator
 * @param passed       graded results with a passing grade (AB counts as a fail)
 * @param passRate     passed / graded as a percentage with 2 decimals, {@code null} when nothing is graded
 * @param withMarks    results that carry a mark (AB and MC carry none)
 */
public record MarksStatistics(
        long results,
        long graded,
        long passed,
        BigDecimal passRate,
        long withMarks,
        BigDecimal mean,
        BigDecimal median,
        BigDecimal highest,
        BigDecimal lowest) {
}
