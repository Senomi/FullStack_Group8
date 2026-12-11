package com.sis.analytics.calculation.model;

import java.math.BigDecimal;

/**
 * A credit-weighted average.
 *
 * @param gpa         rounded once to 2 decimals (HALF_UP), {@code null} when no credits count
 * @param credits     credits that were counted
 * @param gradePoints sum of credit x grade point (unrounded)
 */
public record GpaFigure(BigDecimal gpa, int credits, BigDecimal gradePoints) {

    public static GpaFigure empty() {
        return new GpaFigure(null, 0, BigDecimal.ZERO);
    }

    public boolean hasCredits() {
        return credits > 0 && gpa != null;
    }
}
