package com.sis.analytics.admin.service.impl;

import com.sis.analytics.admin.dto.AdminGradeDistributionResponse;
import com.sis.analytics.admin.dto.BatchSummary;
import com.sis.analytics.admin.dto.ClassCount;
import com.sis.analytics.admin.dto.OverviewResponse;
import com.sis.analytics.admin.dto.SubjectPerformanceResponse;
import com.sis.analytics.admin.service.AdminAnalyticsService;
import com.sis.analytics.calculation.GpaMath;
import com.sis.analytics.calculation.GradeDistributionCalculator;
import com.sis.analytics.calculation.model.DegreeClass;
import com.sis.analytics.calculation.model.DegreeClassBands;
import com.sis.analytics.calculation.model.GpaFigure;
import com.sis.analytics.calculation.model.GradingScheme;
import com.sis.analytics.calculation.model.ResultAttempt;
import com.sis.analytics.calculation.model.SubjectStream;
import com.sis.analytics.integration.port.AcademicCatalogPort;
import com.sis.analytics.integration.port.StudentDirectoryPort;
import com.sis.analytics.integration.port.dto.StudentInfo;
import com.sis.analytics.integration.port.dto.SubjectInfo;
import com.sis.analytics.student.service.PerformanceSummaryService;
import com.sis.analytics.student.service.ResultAttemptLoader;
import com.sis.analytics.support.config.AnalyticsCalculators;
import com.sis.analytics.support.exception.AnalyticsNotFoundException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

/** No class-level transaction: reads go through ports, cache writes manage their own transaction. */
@Service
public class AdminAnalyticsServiceImpl implements AdminAnalyticsService {

    private final StudentDirectoryPort students;
    private final AcademicCatalogPort catalog;
    private final ResultAttemptLoader loader;
    private final AnalyticsCalculators calculators;
    private final PerformanceSummaryService summaries;

    public AdminAnalyticsServiceImpl(StudentDirectoryPort students, AcademicCatalogPort catalog,
                                     ResultAttemptLoader loader, AnalyticsCalculators calculators,
                                     PerformanceSummaryService summaries) {
        this.students = students;
        this.catalog = catalog;
        this.loader = loader;
        this.calculators = calculators;
        this.summaries = summaries;
    }

    @Override
    public OverviewResponse getOverview() {
        List<StudentInfo> all = students.findAll();
        List<ResultAttempt> attempts = loader.all();
        Set<Long> withResults = attempts.stream().map(ResultAttempt::studentId).collect(Collectors.toSet());
        Map<Long, GpaFigure> cgpas = summaries.currentCgpas(withResults);
        GradingScheme scheme = calculators.scheme();
        DegreeClassBands bands = calculators.degreeClassBands();

        Map<DegreeClass, Long> classCounts = new EnumMap<>(DegreeClass.class);
        for (DegreeClass degreeClass : DegreeClass.values()) {
            classCounts.put(degreeClass, 0L);
        }
        for (GpaFigure figure : cgpas.values()) {
            if (figure != null && figure.hasCredits()) {
                classCounts.merge(bands.classify(figure.gpa()), 1L, Long::sum);
            }
        }
        List<ClassCount> classDistribution = classCounts.entrySet().stream()
                .map(e -> new ClassCount(e.getKey(), e.getKey().label(), e.getValue()))
                .toList();

        Map<Integer, List<StudentInfo>> byBatch = new TreeMap<>();
        for (StudentInfo student : all) {
            byBatch.computeIfAbsent(student.intakeYear() == null ? 0 : student.intakeYear(), y -> new ArrayList<>())
                    .add(student);
        }
        List<BatchSummary> batches = new ArrayList<>();
        byBatch.forEach((intakeYear, members) -> {
            List<GpaFigure> figures = members.stream().map(s -> cgpas.get(s.id())).filter(Objects::nonNull).toList();
            batches.add(new BatchSummary(intakeYear == 0 ? null : intakeYear, members.size(),
                    members.stream().filter(StudentInfo::isActive).count(),
                    members.stream().filter(s -> withResults.contains(s.id())).count(),
                    averageGpa(figures)));
        });

        return new OverviewResponse(
                all.size(),
                all.stream().filter(StudentInfo::isActive).count(),
                withResults.size(),
                averageGpa(cgpas.values()),
                calculators.marksStatistics(scheme).calculate(attempts).passRate(),
                attempts.size(),
                attempts.stream().map(ResultAttempt::subjectId).distinct().count(),
                classDistribution,
                batches,
                LocalDateTime.now());
    }

    @Override
    public AdminGradeDistributionResponse getGradeDistribution(Integer intakeYear, Long academicYearId, Integer year,
                                                               SubjectStream stream, String subjectCode) {
        Set<Long> batchIds = intakeYear == null ? null
                : students.findByIntakeYear(intakeYear).stream().map(StudentInfo::id).collect(Collectors.toSet());
        List<ResultAttempt> filtered = loader.all().stream()
                .filter(a -> batchIds == null || batchIds.contains(a.studentId()))
                .filter(a -> academicYearId == null || academicYearId.equals(a.academicYearId()))
                .filter(a -> year == null || a.level() == year)
                .filter(a -> stream == null || a.stream() == stream)
                .filter(a -> subjectCode == null || subjectCode.isBlank() || subjectCode.trim().equalsIgnoreCase(a.subjectCode()))
                .toList();
        GradingScheme scheme = calculators.scheme();
        return new AdminGradeDistributionResponse(intakeYear, academicYearId, year, stream,
                subjectCode == null || subjectCode.isBlank() ? null : subjectCode.trim(),
                calculators.marksStatistics(scheme).calculate(filtered),
                new GradeDistributionCalculator(scheme).forGrades(filtered.stream().map(ResultAttempt::grade).toList()));
    }

    @Override
    public SubjectPerformanceResponse getSubjectPerformance(String subjectCode, Long academicYearId, Long semesterId) {
        SubjectInfo subject = catalog.findSubjectByCode(subjectCode)
                .orElseThrow(() -> new AnalyticsNotFoundException("Subject " + subjectCode + " not found"));
        List<ResultAttempt> attempts = loader.forSubject(subject.id()).stream()
                .filter(a -> academicYearId == null || academicYearId.equals(a.academicYearId()))
                .filter(a -> semesterId == null || semesterId.equals(a.semesterId()))
                .toList();
        GradingScheme scheme = calculators.scheme();
        return new SubjectPerformanceResponse(subject.code(), subject.name(), subject.credits(), subject.level(),
                subject.semesterNo(), subject.stream(), subject.gpaSubject(), academicYearId, semesterId,
                attempts.stream().map(ResultAttempt::studentId).distinct().count(),
                calculators.marksStatistics(scheme).calculate(attempts),
                new GradeDistributionCalculator(scheme).forGrades(attempts.stream().map(ResultAttempt::grade).toList()));
    }

    /** Mean of the GPAs that exist, rounded to 2 decimals; {@code null} when there are none. */
    private static BigDecimal averageGpa(Collection<GpaFigure> figures) {
        BigDecimal sum = BigDecimal.ZERO;
        int count = 0;
        for (GpaFigure figure : figures) {
            if (figure != null && figure.hasCredits()) {
                sum = sum.add(figure.gpa());
                count++;
            }
        }
        return count == 0 ? null : GpaMath.round(sum.divide(BigDecimal.valueOf(count), 10, RoundingMode.HALF_UP));
    }
}
