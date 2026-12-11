package com.sis.analytics.api;

import java.util.Collection;

/**
 * What Member 04 offers Member 03 (team rule b: modules talk through service interfaces).
 * <p>
 * Member 03 calls these from the result module after publishing or revising results
 * (section 7.6 / 7.7). Both methods are safe to call inside Member 03's transaction: Member 04's
 * own writes run separately and a failure here never rolls back the publication.
 */
public interface AnalyticsRefreshService {

    /**
     * Results were published for these students (scheduled job or "publish now"): their cached
     * GPA summaries are marked stale and recalculated on next read. Rankings and the Dean's List
     * are not regenerated automatically (section 8.7).
     */
    void onResultsPublished(Collection<Long> studentIds);

    /**
     * A published mark of this student was revised: GPA summaries are marked stale, issued
     * transcripts become SUPERSEDED, and the student's latest ranking and current Dean's Lists
     * are flagged stale so an admin can regenerate them.
     */
    void onResultRevised(Long studentId);
}
