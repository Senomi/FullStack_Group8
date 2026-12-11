package com.sis.analytics.student.dto;

import com.sis.analytics.calculation.model.DegreeClass;

import java.math.BigDecimal;

/** Overall CGPA (all counted subjects to date) and the degree class it gives. */
public record OverallGpaResponse(
        BigDecimal cgpa,
        int credits,
        BigDecimal gradePoints,
        int creditsEarned,
        DegreeClass degreeClass,
        String degreeClassLabel) {
}
