package com.sis.analytics.calculation.model;

import java.math.BigDecimal;

/**
 * One row of the grading scale (section 7.4).
 *
 * @param grade       grade code, for example {@code A-}, {@code AB} or {@code MC}
 * @param minMarks    lowest whole mark for this grade, or {@code null} for AB / MC
 * @param maxMarks    highest whole mark for this grade, or {@code null} for AB / MC
 * @param gradePoint  grade point, or {@code null} when the grade carries no points (MC)
 * @param countsInGpa whether the grade is included in GPA calculations
 * @param passing     whether the grade is a pass (default: C- or better)
 * @param sortOrder   display order, best grade first
 */
public record GradeBand(
        String grade,
        Integer minMarks,
        Integer maxMarks,
        BigDecimal gradePoint,
        boolean countsInGpa,
        boolean passing,
        int sortOrder) {

    /** True when the grade comes from a marks range (A+ to E), false for AB and MC. */
    public boolean hasMarksRange() {
        return minMarks != null && maxMarks != null;
    }

    /** True when the grade is a real attempt with points (everything except MC). */
    public boolean hasPoints() {
        return gradePoint != null;
    }

    /** True when {@code marks} falls inside this band's marks range. */
    public boolean covers(int marks) {
        return hasMarksRange() && marks >= minMarks && marks <= maxMarks;
    }
}
