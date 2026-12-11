package com.sis.analytics.lookup.dto;

/** A batch (intake year) for dropdowns. */
public record BatchResponse(int intakeYear, long students, long activeStudents) {
}
