package com.sis.analytics.calculation.model;

import java.math.BigDecimal;

/**
 * Lower GPA limits of each degree class. Defaults (section 8.2): First 3.70, Second Upper 3.30,
 * Second Lower 3.00, General pass 2.00; below 2.00 is a fail.
 */
public record DegreeClassBands(BigDecimal firstClass, BigDecimal secondUpper,
                               BigDecimal secondLower, BigDecimal generalPass) {

    public static DegreeClassBands defaults() {
        return new DegreeClassBands(new BigDecimal("3.70"), new BigDecimal("3.30"),
                new BigDecimal("3.00"), new BigDecimal("2.00"));
    }

    /** Class for a rounded GPA, or {@code null} when there is no GPA yet. */
    public DegreeClass classify(BigDecimal gpa) {
        if (gpa == null) {
            return null;
        }
        if (gpa.compareTo(firstClass) >= 0) {
            return DegreeClass.FIRST_CLASS;
        }
        if (gpa.compareTo(secondUpper) >= 0) {
            return DegreeClass.SECOND_UPPER;
        }
        if (gpa.compareTo(secondLower) >= 0) {
            return DegreeClass.SECOND_LOWER;
        }
        if (gpa.compareTo(generalPass) >= 0) {
            return DegreeClass.GENERAL_PASS;
        }
        return DegreeClass.FAIL;
    }
}
