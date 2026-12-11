package com.sis.analytics.student.dto;

import com.sis.analytics.calculation.model.SemesterGpa;

import java.math.BigDecimal;

/** Semester-wise GPA line for the student dashboard (gpa is {@code null} until something counts). */
public record SemesterGpaResponse(
        int level,
        int semesterNo,
        String label,
        BigDecimal gpa,
        int credits,
        BigDecimal gradePoints,
        BigDecimal cumulativeGpa,
        int cumulativeCredits,
        int subjectCount) {

    public static SemesterGpaResponse from(SemesterGpa semester) {
        return new SemesterGpaResponse(semester.level(), semester.semesterNo(), semester.label(),
                semester.semester().gpa(), semester.semester().credits(), semester.semester().gradePoints(),
                semester.cumulative().gpa(), semester.cumulative().credits(), semester.subjectCount());
    }
}
