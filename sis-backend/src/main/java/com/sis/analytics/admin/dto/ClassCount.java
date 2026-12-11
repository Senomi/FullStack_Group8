package com.sis.analytics.admin.dto;

import com.sis.analytics.calculation.model.DegreeClass;

/** Number of students whose current CGPA falls in one degree class. */
public record ClassCount(DegreeClass degreeClass, String label, long count) {
}
