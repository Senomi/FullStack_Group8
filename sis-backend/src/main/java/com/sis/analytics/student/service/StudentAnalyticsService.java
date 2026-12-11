package com.sis.analytics.student.service;

import com.sis.analytics.calculation.model.SubjectStream;
import com.sis.analytics.student.dto.GradeDistributionResponse;
import com.sis.analytics.student.dto.OverallGpaResponse;
import com.sis.analytics.student.dto.SemesterGpaResponse;
import com.sis.analytics.student.dto.StreamGpaResponse;
import com.sis.analytics.student.dto.StudentSummaryResponse;
import com.sis.analytics.student.dto.YearGpaResponse;

import java.util.List;

/** One student's analytics, calculated from PUBLISHED results only (sections 8.1 to 8.3). */
public interface StudentAnalyticsService {

    StudentSummaryResponse getSummary(Long studentId);

    List<SemesterGpaResponse> getSemesterGpas(Long studentId);

    List<YearGpaResponse> getYearGpas(Long studentId);

    StreamGpaResponse getStreamGpa(Long studentId, SubjectStream stream);

    OverallGpaResponse getOverallGpa(Long studentId);

    GradeDistributionResponse getGradeDistribution(Long studentId);
}
