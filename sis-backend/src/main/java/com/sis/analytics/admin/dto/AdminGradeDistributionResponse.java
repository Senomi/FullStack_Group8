package com.sis.analytics.admin.dto;

import com.sis.analytics.calculation.model.GradeCount;
import com.sis.analytics.calculation.model.MarksStatistics;
import com.sis.analytics.calculation.model.SubjectStream;

import java.util.List;

/**
 * Grade counts of published results matching the filters (any filter may be {@code null}),
 * with pass rate, mean, median, highest and lowest marks (section 8.3).
 *
 * @param year year of study filter (subject level 1 to 4)
 */
public record AdminGradeDistributionResponse(
        Integer intakeYear,
        Long academicYearId,
        Integer year,
        SubjectStream stream,
        String subjectCode,
        MarksStatistics statistics,
        List<GradeCount> distribution) {
}
