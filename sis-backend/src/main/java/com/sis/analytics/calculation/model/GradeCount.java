package com.sis.analytics.calculation.model;

/** Number of results with one grade, as a label/value pair for charts. */
public record GradeCount(String grade, long count) {
}
