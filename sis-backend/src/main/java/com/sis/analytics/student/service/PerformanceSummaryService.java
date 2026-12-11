package com.sis.analytics.student.service;

import com.sis.analytics.calculation.model.GpaFigure;
import com.sis.analytics.calculation.model.StudentPerformance;

import java.util.Collection;
import java.util.Map;

/**
 * The performance summary cache (section 8.7). Cache problems are logged and never break a
 * request: the figures can always be recalculated from published results.
 */
public interface PerformanceSummaryService {

    /** Rewrites a student's cached rows when they are missing, stale or different. */
    void refreshIfStale(Long studentId, StudentPerformance performance);

    /** Marks cached rows stale, for example after results are published or revised. */
    void markStale(Collection<Long> studentIds);

    /** Current CGPA per student: fresh cached rows are used, the rest is recalculated and cached. */
    Map<Long, GpaFigure> currentCgpas(Collection<Long> studentIds);
}
