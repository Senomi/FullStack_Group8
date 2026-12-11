package com.sis.analytics.ranking.service.impl;

import com.sis.analytics.calculation.StudentPerformanceCalculator;
import com.sis.analytics.calculation.model.GpaFigure;
import com.sis.analytics.calculation.model.ResultAttempt;
import com.sis.analytics.calculation.model.StudentPerformance;
import com.sis.analytics.calculation.model.SubjectStream;
import com.sis.analytics.integration.port.StudentDirectoryPort;
import com.sis.analytics.integration.port.dto.StudentInfo;
import com.sis.analytics.ranking.dto.MyRankResponse;
import com.sis.analytics.ranking.dto.RankPosition;
import com.sis.analytics.ranking.dto.RankingEntryResponse;
import com.sis.analytics.ranking.dto.RankingGenerationResponse;
import com.sis.analytics.ranking.dto.RankingResponse;
import com.sis.analytics.ranking.dto.TopPerformerResponse;
import com.sis.analytics.ranking.entity.RankingRecord;
import com.sis.analytics.ranking.entity.RankingType;
import com.sis.analytics.ranking.repository.RankingRecordRepository;
import com.sis.analytics.ranking.service.CompetitionRanking;
import com.sis.analytics.ranking.service.RankingService;
import com.sis.analytics.report.entity.ReportType;
import com.sis.analytics.report.service.ReportHistoryService;
import com.sis.analytics.student.service.ResultAttemptLoader;
import com.sis.analytics.support.config.AnalyticsCalculators;
import com.sis.analytics.support.config.AnalyticsProperties;
import com.sis.analytics.support.exception.AnalyticsBusinessRuleException;
import com.sis.analytics.support.exception.AnalyticsNotFoundException;
import com.sis.analytics.support.security.AnalyticsAccessGuard;
import com.sis.analytics.support.security.CurrentUser;
import com.sis.analytics.support.web.AnalyticsPage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class RankingServiceImpl implements RankingService {

    private final RankingRecordRepository repository;
    private final StudentDirectoryPort students;
    private final ResultAttemptLoader loader;
    private final AnalyticsCalculators calculators;
    private final ReportHistoryService reportHistory;
    private final AnalyticsAccessGuard guard;

    public RankingServiceImpl(RankingRecordRepository repository, StudentDirectoryPort students,
                              ResultAttemptLoader loader, AnalyticsCalculators calculators,
                              ReportHistoryService reportHistory, AnalyticsAccessGuard guard) {
        this.repository = repository;
        this.students = students;
        this.loader = loader;
        this.calculators = calculators;
        this.reportHistory = reportHistory;
        this.guard = guard;
    }

    @Override
    @Transactional
    public RankingGenerationResponse generate(int intakeYear, LocalDateTime asOf) {
        CurrentUser user = guard.requireUser();
        AnalyticsProperties.Ranking settings = calculators.properties().getRanking();

        List<StudentInfo> batch = students.findByIntakeYear(intakeYear).stream().filter(StudentInfo::isActive).toList();
        if (batch.isEmpty()) {
            throw new AnalyticsNotFoundException("Batch " + intakeYear + " has no ACTIVE students");
        }
        Map<Long, List<ResultAttempt>> attempts =
                loader.forStudents(batch.stream().map(StudentInfo::id).toList(), asOf);
        StudentPerformanceCalculator calculator = calculators.performanceCalculator();

        Map<RankingType, List<CompetitionRanking.Candidate>> candidates = new EnumMap<>(RankingType.class);
        for (RankingType type : RankingType.values()) {
            candidates.put(type, new ArrayList<>());
        }
        for (StudentInfo student : batch) {
            StudentPerformance performance =
                    calculator.calculate(student.id(), attempts.getOrDefault(student.id(), List.of()));
            if (!performance.overall().hasCredits()) {
                continue; // nothing published yet: not ranked
            }
            candidates.get(RankingType.OVERALL).add(candidate(student, performance.overall(), performance));
            addStreamCandidate(candidates, RankingType.COMPUTER_SCIENCE, student,
                    performance.computerScience().figure(), performance, settings.getStreamMinCredits());
            addStreamCandidate(candidates, RankingType.ELECTRONICS, student,
                    performance.electronics().figure(), performance, settings.getStreamMinCredits());
        }
        if (candidates.get(RankingType.OVERALL).isEmpty()) {
            throw new AnalyticsBusinessRuleException("Batch " + intakeYear + " has no published results to rank yet");
        }

        String generationId = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now();
        List<RankingRecord> records = new ArrayList<>();
        Map<RankingType, Integer> counts = new EnumMap<>(RankingType.class);
        List<CompetitionRanking.Ranked> overall = List.of();
        for (Map.Entry<RankingType, List<CompetitionRanking.Candidate>> entry : candidates.entrySet()) {
            List<CompetitionRanking.Ranked> ranked =
                    CompetitionRanking.rank(entry.getValue(), settings.isTieBreakerEnabled());
            counts.put(entry.getKey(), ranked.size());
            if (entry.getKey() == RankingType.OVERALL) {
                overall = ranked;
            }
            for (CompetitionRanking.Ranked row : ranked) {
                CompetitionRanking.Candidate c = row.candidate();
                records.add(new RankingRecord(generationId, intakeYear, entry.getKey(), c.studentId(), row.rank(),
                        c.gpa(), c.credits(), c.creditsEarned(), asOf, now, user.userId(), user.username()));
            }
        }
        repository.saveAll(records);

        reportHistory.record(ReportType.RANKING, "Batch " + intakeYear,
                "Overall " + counts.get(RankingType.OVERALL) + ", Computer Science "
                        + counts.get(RankingType.COMPUTER_SCIENCE) + ", Electronics "
                        + counts.get(RankingType.ELECTRONICS) + (asOf == null ? "" : ", as of " + asOf),
                records.size(), user);

        Map<Long, StudentInfo> byId = batch.stream().collect(Collectors.toMap(StudentInfo::id, Function.identity()));
        List<RankingEntryResponse> topThree = overall.stream()
                .filter(row -> row.rank() <= 3)
                .map(row -> new RankingEntryResponse(row.rank(), row.candidate().studentId(),
                        row.candidate().registrationNo(), nameOf(byId.get(row.candidate().studentId())),
                        row.candidate().gpa(), row.candidate().credits(), row.candidate().creditsEarned()))
                .toList();

        return new RankingGenerationResponse(generationId, intakeYear, now, asOf, settings.isTieBreakerEnabled(),
                counts.get(RankingType.OVERALL), counts.get(RankingType.COMPUTER_SCIENCE),
                counts.get(RankingType.ELECTRONICS), topThree);
    }

    @Override
    @Transactional(readOnly = true)
    public RankingResponse getBatchRanking(int intakeYear, int page, int size) {
        RankingRecord latest = latestOrThrow(intakeYear);
        Page<RankingRecord> rows = repository.findByGenerationIdAndRankingTypeOrderByRankPositionAscIdAsc(
                latest.getGenerationId(), RankingType.OVERALL,
                PageRequest.of(Math.max(0, page), Math.max(1, Math.min(size, 200))));
        List<RankingEntryResponse> entries = toEntries(rows.getContent());
        return new RankingResponse(intakeYear, RankingType.OVERALL, latest.getGenerationId(), latest.getGeneratedAt(),
                latest.getGeneratedBy(), latest.getAsOf(), latest.isStale(),
                AnalyticsPage.of(entries, rows.getNumber(), rows.getSize(), rows.getTotalElements()));
    }

    @Override
    @Transactional(readOnly = true)
    public TopPerformerResponse getTop(int intakeYear, Integer limit) {
        return top(intakeYear, RankingType.OVERALL, limit);
    }

    @Override
    @Transactional(readOnly = true)
    public TopPerformerResponse getStreamTop(int intakeYear, SubjectStream stream, Integer limit) {
        return top(intakeYear, RankingType.of(stream), limit);
    }

    @Override
    @Transactional(readOnly = true)
    public MyRankResponse getMyRank(Long studentId) {
        StudentInfo student = students.findById(studentId)
                .orElseThrow(() -> new AnalyticsNotFoundException("Student " + studentId + " not found"));
        if (student.intakeYear() == null) {
            throw new AnalyticsNotFoundException("Student " + studentId + " has no batch (intake year)");
        }
        RankingRecord latest = latestOrThrow(student.intakeYear());
        Map<RankingType, RankPosition> positions = positionsOf(latest, studentId);
        return new MyRankResponse(studentId, student.intakeYear(), latest.getGenerationId(), latest.getGeneratedAt(),
                latest.isStale(), positions.get(RankingType.OVERALL), positions.get(RankingType.COMPUTER_SCIENCE),
                positions.get(RankingType.ELECTRONICS));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<RankPosition> findCurrentOverallRank(Long studentId, Integer intakeYear) {
        if (intakeYear == null) {
            return Optional.empty();
        }
        return repository.findFirstByIntakeYearOrderByGeneratedAtDescIdDesc(intakeYear)
                .map(latest -> positionsOf(latest, studentId).get(RankingType.OVERALL));
    }

    @Override
    @Transactional
    public void markBatchStale(int intakeYear) {
        repository.findFirstByIntakeYearOrderByGeneratedAtDescIdDesc(intakeYear)
                .ifPresent(latest -> repository.markGenerationStale(latest.getGenerationId()));
    }

    // ------------------------------------------------------------------ helpers

    private TopPerformerResponse top(int intakeYear, RankingType type, Integer limit) {
        int topN = limit == null || limit < 1 ? calculators.properties().getRanking().getTopN() : limit;
        RankingRecord latest = latestOrThrow(intakeYear);
        List<RankingRecord> rows = repository
                .findByGenerationIdAndRankingTypeAndRankPositionLessThanEqualOrderByRankPositionAscIdAsc(
                        latest.getGenerationId(), type, topN);
        return new TopPerformerResponse(intakeYear, type, topN, latest.getGenerationId(), latest.getGeneratedAt(),
                latest.isStale(), toEntries(rows));
    }

    private Map<RankingType, RankPosition> positionsOf(RankingRecord latest, Long studentId) {
        Map<RankingType, RankPosition> positions = new EnumMap<>(RankingType.class);
        for (RankingRecord row : repository.findByGenerationIdAndStudentId(latest.getGenerationId(), studentId)) {
            long ranked = repository.countByGenerationIdAndRankingType(latest.getGenerationId(), row.getRankingType());
            positions.put(row.getRankingType(), new RankPosition(row.getRankingType(), row.getRankPosition(), ranked,
                    row.getGpa(), row.getGeneratedAt(), row.isStale()));
        }
        return positions;
    }

    private RankingRecord latestOrThrow(int intakeYear) {
        return repository.findFirstByIntakeYearOrderByGeneratedAtDescIdDesc(intakeYear)
                .orElseThrow(() -> new AnalyticsNotFoundException(
                        "No ranking has been generated for batch " + intakeYear + " yet"));
    }

    private List<RankingEntryResponse> toEntries(Collection<RankingRecord> rows) {
        Map<Long, StudentInfo> byId = students.findByIds(rows.stream().map(RankingRecord::getStudentId).toList())
                .stream().collect(Collectors.toMap(StudentInfo::id, Function.identity(), (a, b) -> a));
        List<RankingEntryResponse> entries = new ArrayList<>(rows.size());
        for (RankingRecord row : rows) {
            StudentInfo student = byId.get(row.getStudentId());
            entries.add(new RankingEntryResponse(row.getRankPosition(), row.getStudentId(),
                    student == null ? null : student.registrationNo(), nameOf(student),
                    row.getGpa(), row.getCredits(), row.getCreditsEarned()));
        }
        return entries;
    }

    private static CompetitionRanking.Candidate candidate(StudentInfo student, GpaFigure figure,
                                                          StudentPerformance performance) {
        return new CompetitionRanking.Candidate(student.id(), student.registrationNo(), figure.gpa(),
                figure.credits(), performance.creditsEarned());
    }

    private static void addStreamCandidate(Map<RankingType, List<CompetitionRanking.Candidate>> candidates,
                                           RankingType type, StudentInfo student, GpaFigure figure,
                                           StudentPerformance performance, int minCredits) {
        if (figure.hasCredits() && figure.credits() >= minCredits) {
            candidates.get(type).add(candidate(student, figure, performance));
        }
    }

    private static String nameOf(StudentInfo student) {
        return student == null ? null : student.fullName();
    }
}
