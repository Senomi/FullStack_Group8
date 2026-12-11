package com.sis.analytics.calculation;

import com.sis.analytics.calculation.model.DegreeClassBands;
import com.sis.analytics.calculation.model.GpaFigure;
import com.sis.analytics.calculation.model.GradingScheme;
import com.sis.analytics.calculation.model.ResolvedSubject;
import com.sis.analytics.calculation.model.ResultAttempt;
import com.sis.analytics.calculation.model.StudentPerformance;
import com.sis.analytics.calculation.model.SubjectStream;

import java.util.Collection;
import java.util.List;

/**
 * Runs all calculators for one student. Pure logic: no database, no HTTP, no Spring,
 * so it can be unit-tested with plain objects (see the worked example in section 9).
 */
public class StudentPerformanceCalculator {

    private final GradingScheme scheme;
    private final AttemptResolver resolver;
    private final SemesterGpaCalculator semesterCalculator = new SemesterGpaCalculator();
    private final YearGpaCalculator yearCalculator = new YearGpaCalculator();
    private final StreamGpaCalculator streamCalculator = new StreamGpaCalculator();
    private final CgpaCalculator cgpaCalculator;
    private final GradeDistributionCalculator distributionCalculator;

    public StudentPerformanceCalculator(GradingScheme scheme, String repeatCapGrade, DegreeClassBands bands) {
        this.scheme = scheme;
        this.resolver = new AttemptResolver(new GradePointCalculator(scheme, repeatCapGrade));
        this.cgpaCalculator = new CgpaCalculator(bands);
        this.distributionCalculator = new GradeDistributionCalculator(scheme);
    }

    public StudentPerformance calculate(Long studentId, Collection<ResultAttempt> attempts) {
        List<ResolvedSubject> subjects = resolver.resolve(attempts);
        GpaFigure overall = cgpaCalculator.calculate(subjects);
        int creditsEarned = subjects.stream()
                .filter(ResolvedSubject::passed)
                .mapToInt(ResolvedSubject::credits)
                .sum();
        return new StudentPerformance(
                studentId,
                subjects,
                semesterCalculator.calculate(subjects),
                yearCalculator.calculate(subjects),
                streamCalculator.calculate(subjects, SubjectStream.COMPUTER_SCIENCE),
                streamCalculator.calculate(subjects, SubjectStream.ELECTRONICS),
                overall,
                cgpaCalculator.degreeClass(overall),
                creditsEarned,
                distributionCalculator.forStudent(subjects));
    }

    public AttemptResolver resolver() {
        return resolver;
    }

    public GradingScheme scheme() {
        return scheme;
    }

    public GradeDistributionCalculator distributionCalculator() {
        return distributionCalculator;
    }
}
