package com.sis.analytics.student.dto;

import com.sis.analytics.calculation.model.GradeCount;

import java.util.List;

/** Grade counts across a student's counted subjects, as label/value pairs for charts. */
public record GradeDistributionResponse(Long studentId, long totalCounted, List<GradeCount> distribution) {
}
