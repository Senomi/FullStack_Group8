package com.sis.analytics.calculation.model;

import java.math.BigDecimal;

/**
 * GPA of one level (year 1 to 4).
 *
 * @param changeFromPreviousYear this year's GPA minus the previous year's, {@code null} for the first year
 */
public record YearGpa(int level, GpaFigure year, BigDecimal changeFromPreviousYear) {
}
