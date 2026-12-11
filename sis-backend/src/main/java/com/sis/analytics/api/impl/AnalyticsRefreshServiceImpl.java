package com.sis.analytics.api.impl;

import com.sis.analytics.api.AnalyticsRefreshService;
import com.sis.analytics.deanslist.service.DeansListService;
import com.sis.analytics.integration.port.StudentDirectoryPort;
import com.sis.analytics.integration.port.dto.StudentInfo;
import com.sis.analytics.ranking.service.RankingService;
import com.sis.analytics.student.service.PerformanceSummaryService;
import com.sis.analytics.transcript.service.TranscriptService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Collection;
import java.util.List;

@Service
public class AnalyticsRefreshServiceImpl implements AnalyticsRefreshService {

    private static final Logger log = LoggerFactory.getLogger(AnalyticsRefreshServiceImpl.class);

    private final PerformanceSummaryService summaries;
    private final TranscriptService transcripts;
    private final RankingService rankings;
    private final DeansListService deansLists;
    private final StudentDirectoryPort students;
    private final TransactionTemplate ownTransaction;

    public AnalyticsRefreshServiceImpl(PerformanceSummaryService summaries, TranscriptService transcripts,
                                       RankingService rankings, DeansListService deansLists,
                                       StudentDirectoryPort students, PlatformTransactionManager transactionManager) {
        this.summaries = summaries;
        this.transcripts = transcripts;
        this.rankings = rankings;
        this.deansLists = deansLists;
        this.students = students;
        this.ownTransaction = new TransactionTemplate(transactionManager);
        this.ownTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    @Override
    public void onResultsPublished(Collection<Long> studentIds) {
        summaries.markStale(studentIds);
    }

    @Override
    public void onResultRevised(Long studentId) {
        summaries.markStale(List.of(studentId));
        try {
            ownTransaction.executeWithoutResult(status -> {
                transcripts.supersedeForStudent(studentId);
                deansLists.markStaleForStudent(studentId);
                students.findById(studentId)
                        .map(StudentInfo::intakeYear)
                        .ifPresent(rankings::markBatchStale);
            });
        } catch (RuntimeException ex) {
            log.warn("M4 analytics: could not flag transcripts/rankings/Dean's Lists after a revision for student {}",
                    studentId, ex);
        }
    }
}
