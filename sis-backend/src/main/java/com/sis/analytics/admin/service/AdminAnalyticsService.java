package com.sis.analytics.admin.service;

import com.sis.analytics.admin.dto.AdminGradeDistributionResponse;
import com.sis.analytics.admin.dto.OverviewResponse;
import com.sis.analytics.admin.dto.SubjectPerformanceResponse;
import com.sis.analytics.calculation.model.SubjectStream;

/** University-level analytics over PUBLISHED results (section 8.3). */
public interface AdminAnalyticsService {

    OverviewResponse getOverview();

    AdminGradeDistributionResponse getGradeDistribution(Integer intakeYear, Long academicYearId, Integer year,
                                                        SubjectStream stream, String subjectCode);

    SubjectPerformanceResponse getSubjectPerformance(String subjectCode, Long academicYearId, Long semesterId);
}
