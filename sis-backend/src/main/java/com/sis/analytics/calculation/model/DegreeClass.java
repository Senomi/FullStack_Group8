package com.sis.analytics.calculation.model;

/** Degree class derived from the CGPA using configurable bands (section 8.2). */
public enum DegreeClass {
    FIRST_CLASS("First Class"),
    SECOND_UPPER("Second Class (Upper Division)"),
    SECOND_LOWER("Second Class (Lower Division)"),
    GENERAL_PASS("General Pass"),
    FAIL("Fail");

    private final String label;

    DegreeClass(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
