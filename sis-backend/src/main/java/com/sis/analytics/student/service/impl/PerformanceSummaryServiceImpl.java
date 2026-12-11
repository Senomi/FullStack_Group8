package com.sis.analytics.student.service.impl;

import com.sis.analytics.calculation.StudentPerformanceCalculator;
import com.sis.analytics.calculation.model.GpaFigure;
import com.sis.analytics.calculation.model.ResultAttempt;
import com.sis.analytics.calculation.model.SemesterGpa;
import com.sis.analytics.calculation.model.StudentPerformance;
import com.sis.analytics.student.entity.PerformanceSummary;
import com.sis.analytics.student.repository.PerformanceSummaryRepository;
import com.sis.analytics.student.service.PerformanceSummaryService;
import com.sis.analytics.student.service.ResultAttemptLoader;
import com.sis.analytics.support.config.AnalyticsCalculators;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Cache writes run in their own transaction (REQUIRES_NEW), so they work from read-only
 * requests and a cache failure never rolls back the caller (for example Member 03's publish).
 */
@Service
public class PerformanceSummaryServiceImpl implements PerformanceSummaryService {

    private static final Logger log = LoggerFactory.getLogger(PerformanceSummaryServiceImpl.class);

    private final PerformanceSummaryRepository repository;
    private final ResultAttemptLoader loader;
    private final AnalyticsCalculators calculators;
    private final TransactionTemplate ownTransaction;
    private final AtomicBoolean cacheWarned = new AtomicBoolean(false);

    public PerformanceSummaryServiceImpl(PerformanceSummaryRepository repository, ResultAttemptLoader loader,
                                         AnalyticsCalculators calculators, PlatformTransactionManager transactionManager) {
        this.repository = repository;
        this.loader = loader;
        this.calculators = calculators;
        this.ownTransaction = new TransactionTemplate(transactionManager);
        this.ownTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    @Override
    public void refreshIfStale(Long studentId, StudentPerformance performance) {
        try {
            ownTransaction.executeWithoutResult(status -> {
                List<PerformanceSummary> existing =
                        repository.findByStudentIdOrderByAcademicLevelAscSemesterNoAsc(studentId);
                if (isFresh(existing, performance.semesters())) {
                    return;
                }
                repository.deleteAllForStudent(studentId);
                repository.saveAll(toRows(studentId, performance.semesters()));
            });
        } catch (RuntimeException ex) {
            warnCache("could not refresh performance summaries", ex);
        }
    }

    @Override
    public void markStale(Collection<Long> studentIds) {
        if (studentIds == null || studentIds.isEmpty()) {
            return;
        }
        try {
            ownTransaction.executeWithoutResult(status -> repository.markStale(studentIds));
        } catch (RuntimeException ex) {
            warnCache("could not mark performance summaries stale", ex);
        }
    }

    @Override
    public Map<Long, GpaFigure> currentCgpas(Collection<Long> studentIds) {
        Map<Long, GpaFigure> result = new HashMap<>();
        if (studentIds.isEmpty()) {
            return result;
        }
        Map<Long, List<PerformanceSummary>> cached = new HashMap<>();
        try {
            List<PerformanceSummary> rows = ownTransaction.execute(status -> repository.findByStudentIdIn(studentIds));
            if (rows != null) {
                for (PerformanceSummary row : rows) {
                    cached.computeIfAbsent(row.getStudentId(), id -> new ArrayList<>()).add(row);
                }
            }
        } catch (RuntimeException ex) {
            warnCache("could not read performance summaries", ex);
        }

        Set<Long> toCalculate = new HashSet<>();
        for (Long studentId : studentIds) {
            List<PerformanceSummary> rows = cached.get(studentId);
            if (rows == null || rows.isEmpty() || rows.stream().anyMatch(PerformanceSummary::isStale)) {
                toCalculate.add(studentId);
                continue;
            }
            PerformanceSummary last = rows.stream()
                    .max((a, b) -> Integer.compare(a.getAcademicLevel() * 10 + a.getSemesterNo(),
                            b.getAcademicLevel() * 10 + b.getSemesterNo()))
                    .orElseThrow();
            result.put(studentId, new GpaFigure(last.getCumulativeGpa(), last.getCumulativeCredits(),
                    last.getCumulativeGradePoints()));
        }

        if (!toCalculate.isEmpty()) {
            StudentPerformanceCalculator calculator = calculators.performanceCalculator();
            Map<Long, List<ResultAttempt>> attempts = loader.forStudents(toCalculate, null);
            for (Long studentId : toCalculate) {
                StudentPerformance performance =
                        calculator.calculate(studentId, attempts.getOrDefault(studentId, List.of()));
                result.put(studentId, performance.overall());
                if (performance.hasResults()) {
                    refreshIfStale(studentId, performance);
                }
            }
        }
        return result;
    }

    private static boolean isFresh(List<PerformanceSummary> existing, List<SemesterGpa> semesters) {
        if (existing.size() != semesters.size() || existing.stream().anyMatch(PerformanceSummary::isStale)) {
            return false;
        }
        for (int i = 0; i < semesters.size(); i++) {
            PerformanceSummary row = existing.get(i);
            SemesterGpa semester = semesters.get(i);
            if (row.getAcademicLevel() != semester.level()
                    || row.getSemesterNo() != semester.semesterNo()
                    || row.getSemesterCredits() != semester.semester().credits()
                    || row.getSemesterGradePoints().compareTo(semester.semester().gradePoints()) != 0) {
                return false;
            }
        }
        return true;
    }

    private static List<PerformanceSummary> toRows(Long studentId, List<SemesterGpa> semesters) {
        LocalDateTime now = LocalDateTime.now();
        List<PerformanceSummary> rows = new ArrayList<>(semesters.size());
        for (SemesterGpa semester : semesters) {
            rows.add(new PerformanceSummary(studentId, semester.level(), semester.semesterNo(),
                    semester.semester().gpa(), semester.semester().credits(), semester.semester().gradePoints(),
                    semester.cumulative().gpa(), semester.cumulative().credits(), semester.cumulative().gradePoints(),
                    now));
        }
        return rows;
    }

    private void warnCache(String what, RuntimeException ex) {
        if (cacheWarned.compareAndSet(false, true)) {
            log.warn("M4 analytics: {} ({}). Figures are still calculated live; "
                    + "check that the performance_summaries table exists.", what, ex.getClass().getSimpleName());
        } else {
            log.debug("M4 analytics: {}", what, ex);
        }
    }
}
