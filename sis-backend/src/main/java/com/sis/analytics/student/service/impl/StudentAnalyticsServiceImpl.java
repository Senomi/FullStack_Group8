package com.sis.analytics.student.service.impl;

import com.sis.analytics.calculation.model.DegreeClass;
import com.sis.analytics.calculation.model.GradeCount;
import com.sis.analytics.calculation.model.StudentPerformance;
import com.sis.analytics.calculation.model.SubjectStream;
import com.sis.analytics.integration.port.AcademicCatalogPort;
import com.sis.analytics.integration.port.StudentDirectoryPort;
import com.sis.analytics.integration.port.dto.CourseInfo;
import com.sis.analytics.integration.port.dto.StudentInfo;
import com.sis.analytics.ranking.dto.RankPosition;
import com.sis.analytics.ranking.service.RankingService;
import com.sis.analytics.student.dto.GradeDistributionResponse;
import com.sis.analytics.student.dto.OverallGpaResponse;
import com.sis.analytics.student.dto.SemesterGpaResponse;
import com.sis.analytics.student.dto.StreamGpaResponse;
import com.sis.analytics.student.dto.StudentSummaryResponse;
import com.sis.analytics.student.dto.YearGpaResponse;
import com.sis.analytics.student.service.PerformanceSummaryService;
import com.sis.analytics.student.service.ResultAttemptLoader;
import com.sis.analytics.student.service.StudentAnalyticsService;
import com.sis.analytics.support.config.AnalyticsCalculators;
import com.sis.analytics.support.exception.AnalyticsNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * No class-level transaction on purpose: every port and repository call runs on its own, so an
 * optional lookup (current rank, cache refresh) can fail without spoiling the response.
 */
@Service
public class StudentAnalyticsServiceImpl implements StudentAnalyticsService {

    private static final Logger log = LoggerFactory.getLogger(StudentAnalyticsServiceImpl.class);

    private final StudentDirectoryPort students;
    private final AcademicCatalogPort catalog;
    private final ResultAttemptLoader loader;
    private final AnalyticsCalculators calculators;
    private final PerformanceSummaryService summaries;
    private final RankingService rankings;

    public StudentAnalyticsServiceImpl(StudentDirectoryPort students, AcademicCatalogPort catalog,
                                       ResultAttemptLoader loader, AnalyticsCalculators calculators,
                                       PerformanceSummaryService summaries, RankingService rankings) {
        this.students = students;
        this.catalog = catalog;
        this.loader = loader;
        this.calculators = calculators;
        this.summaries = summaries;
        this.rankings = rankings;
    }

    @Override
    public StudentSummaryResponse getSummary(Long studentId) {
        StudentInfo student = requireStudent(studentId);
        StudentPerformance performance = calculate(studentId);
        RankPosition rank = null;
        try {
            rank = rankings.findCurrentOverallRank(studentId, student.intakeYear()).orElse(null);
        } catch (RuntimeException ex) {
            log.debug("Current rank unavailable for student {}", studentId, ex);
        }
        DegreeClass degreeClass = performance.degreeClass();
        return new StudentSummaryResponse(
                student.id(),
                student.registrationNo(),
                student.fullName(),
                catalog.findCourse(student.courseId()).map(CourseInfo::name).orElse(null),
                student.intakeYear(),
                student.status(),
                performance.overall().gpa(),
                performance.overall().credits(),
                performance.creditsEarned(),
                degreeClass,
                degreeClass == null ? null : degreeClass.label(),
                performance.computerScience().figure().gpa(),
                performance.electronics().figure().gpa(),
                performance.semesters().size(),
                (int) performance.subjects().stream().filter(s -> s.countedInGpa()).count(),
                rank);
    }

    @Override
    public List<SemesterGpaResponse> getSemesterGpas(Long studentId) {
        requireStudent(studentId);
        return calculate(studentId).semesters().stream().map(SemesterGpaResponse::from).toList();
    }

    @Override
    public List<YearGpaResponse> getYearGpas(Long studentId) {
        requireStudent(studentId);
        return calculate(studentId).years().stream().map(YearGpaResponse::from).toList();
    }

    @Override
    public StreamGpaResponse getStreamGpa(Long studentId, SubjectStream stream) {
        requireStudent(studentId);
        return StreamGpaResponse.from(calculate(studentId).stream(stream));
    }

    @Override
    public OverallGpaResponse getOverallGpa(Long studentId) {
        requireStudent(studentId);
        StudentPerformance performance = calculate(studentId);
        DegreeClass degreeClass = performance.degreeClass();
        return new OverallGpaResponse(performance.overall().gpa(), performance.overall().credits(),
                performance.overall().gradePoints(), performance.creditsEarned(), degreeClass,
                degreeClass == null ? null : degreeClass.label());
    }

    @Override
    public GradeDistributionResponse getGradeDistribution(Long studentId) {
        requireStudent(studentId);
        List<GradeCount> distribution = calculate(studentId).gradeDistribution();
        long total = distribution.stream().mapToLong(GradeCount::count).sum();
        return new GradeDistributionResponse(studentId, total, distribution);
    }

    private StudentInfo requireStudent(Long studentId) {
        return students.findById(studentId)
                .orElseThrow(() -> new AnalyticsNotFoundException("Student " + studentId + " not found"));
    }

    /** Live calculation from published results; the cache is refreshed on the side. */
    private StudentPerformance calculate(Long studentId) {
        StudentPerformance performance =
                calculators.performanceCalculator().calculate(studentId, loader.forStudent(studentId));
        if (performance.hasResults()) {
            summaries.refreshIfStale(studentId, performance);
        }
        return performance;
    }
}
