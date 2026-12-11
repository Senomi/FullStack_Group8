package com.sis.analytics.admin.dto;

import com.sis.analytics.calculation.model.GradeCount;
import com.sis.analytics.calculation.model.MarksStatistics;
import com.sis.analytics.calculation.model.SubjectStream;

import java.util.List;

/** Pass rate, mean and grade spread of one subject's published results. */
public record SubjectPerformanceResponse(
        String subjectCode,
        String subjectName,
        int credits,
        int level,
        int semesterNo,
        SubjectStream stream,
        boolean gpaSubject,
        Long academicYearId,
        Long semesterId,
        long students,
        MarksStatistics statistics,
        List<GradeCount> distribution) {
}
