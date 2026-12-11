package com.sis.analytics.calculation.model;

import java.util.List;

/**
 * Every figure Member 04 derives for one student from their PUBLISHED results.
 *
 * @param creditsEarned credits of subjects passed (non-GPA subjects included, MC excluded);
 *                      used as the optional ranking tie-breaker
 */
public record StudentPerformance(
        Long studentId,
        List<ResolvedSubject> subjects,
        List<SemesterGpa> semesters,
        List<YearGpa> years,
        StreamGpa computerScience,
        StreamGpa electronics,
        GpaFigure overall,
        DegreeClass degreeClass,
        int creditsEarned,
        List<GradeCount> gradeDistribution) {

    public StreamGpa stream(SubjectStream stream) {
        return switch (stream) {
            case COMPUTER_SCIENCE -> computerScience;
            case ELECTRONICS -> electronics;
            case COMMON -> throw new IllegalArgumentException("There is no stream GPA for COMMON subjects");
        };
    }

    public boolean hasResults() {
        return !subjects.isEmpty();
    }
}
