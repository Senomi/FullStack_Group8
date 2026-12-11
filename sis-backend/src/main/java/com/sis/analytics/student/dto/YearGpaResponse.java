package com.sis.analytics.student.dto;

import com.sis.analytics.calculation.model.YearGpa;

import java.math.BigDecimal;

/** Year-wise GPA with the change from the previous year (yearly comparison chart). */
public record YearGpaResponse(
        int level,
        String label,
        BigDecimal gpa,
        int credits,
        BigDecimal gradePoints,
        BigDecimal changeFromPreviousYear) {

    public static YearGpaResponse from(YearGpa year) {
        return new YearGpaResponse(year.level(), "Year " + year.level(), year.year().gpa(), year.year().credits(),
                year.year().gradePoints(), year.changeFromPreviousYear());
    }
}
