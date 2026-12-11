package com.sis.analytics.deanslist.service.impl;

import com.sis.analytics.calculation.AttemptResolver;
import com.sis.analytics.calculation.GradePointCalculator;
import com.sis.analytics.calculation.model.GradingScheme;
import com.sis.analytics.calculation.model.ResultAttempt;
import com.sis.analytics.deanslist.dto.DeansListEntryResponse;
import com.sis.analytics.deanslist.dto.DeansListGenerationResponse;
import com.sis.analytics.deanslist.dto.DeansListResponse;
import com.sis.analytics.deanslist.dto.ExcludedListResponse;
import com.sis.analytics.deanslist.dto.ExcludedStudentResponse;
import com.sis.analytics.deanslist.dto.MyDeansListResponse;
import com.sis.analytics.deanslist.entity.DeansListRecord;
import com.sis.analytics.deanslist.entity.DeansListStatus;
import com.sis.analytics.deanslist.repository.DeansListRecordRepository;
import com.sis.analytics.deanslist.service.DeansListRuleEvaluator;
import com.sis.analytics.deanslist.service.DeansListService;
import com.sis.analytics.integration.port.AcademicCatalogPort;
import com.sis.analytics.integration.port.DisciplinaryRecordPort;
import com.sis.analytics.integration.port.NotificationPort;
import com.sis.analytics.integration.port.RegistrationPort;
import com.sis.analytics.integration.port.RepeatApplicationPort;
import com.sis.analytics.integration.port.StudentDirectoryPort;
import com.sis.analytics.integration.port.dto.AcademicYearInfo;
import com.sis.analytics.integration.port.dto.DisciplinaryRecordInfo;
import com.sis.analytics.integration.port.dto.RegisteredSubjectInfo;
import com.sis.analytics.integration.port.dto.RepeatApplicationInfo;
import com.sis.analytics.integration.port.dto.SemesterInfo;
import com.sis.analytics.integration.port.dto.StudentInfo;
import com.sis.analytics.integration.port.dto.StudentStatus;
import com.sis.analytics.integration.port.dto.SubjectInfo;
import com.sis.analytics.report.entity.ReportType;
import com.sis.analytics.report.service.ReportHistoryService;
import com.sis.analytics.student.service.ResultAttemptLoader;
import com.sis.analytics.support.config.AnalyticsCalculators;
import com.sis.analytics.support.config.AnalyticsProperties;
import com.sis.analytics.support.exception.AnalyticsBusinessRuleException;
import com.sis.analytics.support.exception.AnalyticsNotFoundException;
import com.sis.analytics.support.security.AnalyticsAccessGuard;
import com.sis.analytics.support.security.CurrentUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class DeansListServiceImpl implements DeansListService {

    private static final Logger log = LoggerFactory.getLogger(DeansListServiceImpl.class);

    private final DeansListRecordRepository repository;
    private final AcademicCatalogPort catalog;
    private final StudentDirectoryPort students;
    private final RegistrationPort registrations;
    private final DisciplinaryRecordPort disciplinary;
    private final RepeatApplicationPort repeats;
    private final NotificationPort notifications;
    private final ResultAttemptLoader loader;
    private final AnalyticsCalculators calculators;
    private final ReportHistoryService reportHistory;
    private final AnalyticsAccessGuard guard;

    public DeansListServiceImpl(DeansListRecordRepository repository, AcademicCatalogPort catalog,
                                StudentDirectoryPort students, RegistrationPort registrations,
                                DisciplinaryRecordPort disciplinary, RepeatApplicationPort repeats,
                                NotificationPort notifications, ResultAttemptLoader loader,
                                AnalyticsCalculators calculators, ReportHistoryService reportHistory,
                                AnalyticsAccessGuard guard) {
        this.repository = repository;
        this.catalog = catalog;
        this.students = students;
        this.registrations = registrations;
        this.disciplinary = disciplinary;
        this.repeats = repeats;
        this.notifications = notifications;
        this.loader = loader;
        this.calculators = calculators;
        this.reportHistory = reportHistory;
        this.guard = guard;
    }

    @Override
    @Transactional
    public DeansListGenerationResponse generate(Long academicYearId) {
        CurrentUser user = guard.requireUser();
        AcademicYearInfo year = catalog.findAcademicYear(academicYearId)
                .orElseThrow(() -> new AnalyticsNotFoundException("Academic year " + academicYearId + " not found"));
        Set<Long> semesterIds = catalog.findSemestersOfYear(academicYearId).stream()
                .map(SemesterInfo::id).collect(Collectors.toSet());
        if (semesterIds.isEmpty()) {
            throw new AnalyticsBusinessRuleException("Academic year " + year.name() + " has no semesters");
        }

        // Candidates: everyone registered in, or with a published result in, the year.
        List<RegisteredSubjectInfo> yearRegistrations = registrations.findConfirmedRegistrations(semesterIds);
        List<ResultAttempt> allAttempts = loader.all();
        Set<Long> candidateIds = new LinkedHashSet<>();
        yearRegistrations.forEach(r -> candidateIds.add(r.studentId()));
        allAttempts.stream().filter(a -> semesterIds.contains(a.semesterId())).forEach(a -> candidateIds.add(a.studentId()));
        if (candidateIds.isEmpty()) {
            throw new AnalyticsBusinessRuleException(
                    "Nobody is registered or has published results in " + year.name());
        }

        Map<Long, StudentInfo> studentsById = students.findByIds(candidateIds).stream()
                .collect(Collectors.toMap(StudentInfo::id, Function.identity(), (a, b) -> a));
        Map<Long, List<ResultAttempt>> history = new HashMap<>();
        for (ResultAttempt attempt : allAttempts) {
            if (candidateIds.contains(attempt.studentId())) {
                history.computeIfAbsent(attempt.studentId(), id -> new ArrayList<>()).add(attempt);
            }
        }
        Map<Long, Set<Long>> registeredSubjects = new HashMap<>();
        for (RegisteredSubjectInfo registration : yearRegistrations) {
            registeredSubjects.computeIfAbsent(registration.studentId(), id -> new HashSet<>()).add(registration.subjectId());
        }
        Map<Long, Integer> subjectLevels = catalog.findSubjects().stream()
                .collect(Collectors.toMap(SubjectInfo::id, SubjectInfo::level, (a, b) -> a));
        Set<Long> withDisciplinaryRecord = disciplinary.findByStudentIds(candidateIds).stream()
                .filter(record -> record.severity() != null && record.severity().blocksDeansList())
                .filter(record -> year.contains(record.incidentDate()))
                .map(DisciplinaryRecordInfo::studentId)
                .collect(Collectors.toSet());
        Set<Long> withRepeatApplication = repeats.findApprovedByStudentIds(candidateIds).stream()
                .filter(application -> semesterIds.contains(application.targetSemesterId()))
                .map(RepeatApplicationInfo::studentId)
                .collect(Collectors.toSet());

        GradingScheme scheme = calculators.scheme();
        GradePointCalculator points = calculators.gradePointCalculator(scheme);
        AttemptResolver resolver = new AttemptResolver(points);
        AnalyticsProperties.DeansList settings = calculators.properties().getDeansList();
        DeansListRuleEvaluator evaluator = new DeansListRuleEvaluator(points,
                new DeansListRuleEvaluator.Settings(settings.getMinGpa(), settings.getMinGrade()));

        List<DeansListRuleEvaluator.Evaluation> evaluations = new ArrayList<>();
        for (Long studentId : candidateIds) {
            StudentInfo student = studentsById.get(studentId);
            if (student == null) {
                log.warn("M4 analytics: Dean's List skipped unknown student id {}", studentId);
                continue;
            }
            List<ResultAttempt> studentHistory = history.getOrDefault(studentId, List.of());
            Set<Long> registered = registeredSubjects.getOrDefault(studentId, Set.of());
            int studyYear = studyYear(studentHistory, semesterIds, registered, subjectLevels, resolver);
            evaluations.add(evaluator.evaluate(new DeansListRuleEvaluator.Candidate(
                    studentId, studentHistory, semesterIds, registered,
                    student.status() != StudentStatus.SUSPENDED && student.status() != StudentStatus.WITHDRAWN,
                    withDisciplinaryRecord.contains(studentId),
                    withRepeatApplication.contains(studentId),
                    studyYear)));
        }

        // Listed students ordered by year GPA; equal GPAs share a position (1, 2, 2, 4).
        List<DeansListRuleEvaluator.Evaluation> listed = evaluations.stream()
                .filter(DeansListRuleEvaluator.Evaluation::listed)
                .sorted(Comparator.comparing((DeansListRuleEvaluator.Evaluation e) -> e.yearGpa().gpa()).reversed()
                        .thenComparing(e -> registrationNo(studentsById.get(e.studentId()))))
                .toList();
        Map<Long, Integer> positions = new HashMap<>();
        for (int i = 0; i < listed.size(); i++) {
            BigDecimal gpa = listed.get(i).yearGpa().gpa();
            boolean tie = i > 0 && gpa.compareTo(listed.get(i - 1).yearGpa().gpa()) == 0;
            positions.put(listed.get(i).studentId(), tie ? positions.get(listed.get(i - 1).studentId()) : i + 1);
        }

        int version = repository.findFirstByAcademicYearIdOrderByVersionDesc(academicYearId)
                .map(record -> record.getVersion() + 1).orElse(1);
        repository.retireCurrentVersion(academicYearId);
        LocalDateTime now = LocalDateTime.now();
        List<DeansListRecord> records = new ArrayList<>();
        for (DeansListRuleEvaluator.Evaluation evaluation : evaluations) {
            StudentInfo student = studentsById.get(evaluation.studentId());
            records.add(new DeansListRecord(academicYearId, version, evaluation.studentId(), student.intakeYear(),
                    evaluation.studyYear(), evaluation.yearGpa().gpa(), evaluation.yearGpa().credits(),
                    evaluation.listed() ? DeansListStatus.LISTED : DeansListStatus.EXCLUDED, evaluation.reasons(),
                    positions.get(evaluation.studentId()), now, user.userId(), user.username()));
        }
        repository.saveAll(records);

        reportHistory.record(ReportType.DEANS_LIST, year.name(),
                "Version " + version + ": " + listed.size() + " listed, "
                        + (evaluations.size() - listed.size()) + " excluded",
                records.size(), user);

        List<Long> listedIds = listed.stream().map(DeansListRuleEvaluator.Evaluation::studentId).toList();
        notifyAfterCommit(listedIds, year);

        return new DeansListGenerationResponse(academicYearId, year.name(), version, now, evaluations.size(),
                listed.size(), evaluations.size() - listed.size());
    }

    @Override
    @Transactional(readOnly = true)
    public DeansListResponse getList(Long academicYearId, Integer studyYear) {
        Long yearId = academicYearId != null ? academicYearId
                : repository.findFirstByCurrentVersionTrueOrderByGeneratedAtDescIdDesc()
                .map(DeansListRecord::getAcademicYearId)
                .orElseThrow(() -> new AnalyticsNotFoundException("No Dean's List has been generated yet"));
        DeansListRecord latest = latestOrThrow(yearId);
        List<DeansListRecord> rows = repository
                .findByAcademicYearIdAndCurrentVersionTrueAndStatusOrderByListPositionAscIdAsc(yearId, DeansListStatus.LISTED)
                .stream()
                .filter(row -> studyYear == null || row.getStudyYear() == studyYear)
                .toList();
        Map<Long, StudentInfo> byId = studentsOf(rows);
        List<DeansListEntryResponse> entries = rows.stream()
                .map(row -> new DeansListEntryResponse(
                        row.getListPosition() == null ? 0 : row.getListPosition(), row.getStudentId(),
                        registrationNo(byId.get(row.getStudentId())), fullName(byId.get(row.getStudentId())),
                        row.getIntakeYear(), row.getStudyYear(), row.getYearGpa(), row.getCredits()))
                .toList();
        return new DeansListResponse(yearId, yearName(yearId), latest.getVersion(), latest.getGeneratedAt(),
                latest.getGeneratedBy(), latest.isStale(), studyYear, entries);
    }

    @Override
    @Transactional(readOnly = true)
    public ExcludedListResponse getExcluded(Long academicYearId) {
        DeansListRecord latest = latestOrThrow(academicYearId);
        List<DeansListRecord> rows = repository
                .findByAcademicYearIdAndCurrentVersionTrueAndStatusOrderByYearGpaDescIdAsc(academicYearId,
                        DeansListStatus.EXCLUDED);
        Map<Long, StudentInfo> byId = studentsOf(rows);
        List<ExcludedStudentResponse> entries = rows.stream()
                .map(row -> new ExcludedStudentResponse(row.getStudentId(),
                        registrationNo(byId.get(row.getStudentId())), fullName(byId.get(row.getStudentId())),
                        row.getIntakeYear(), row.getStudyYear(), row.getYearGpa(), row.getCredits(), row.getReasons()))
                .toList();
        return new ExcludedListResponse(academicYearId, yearName(academicYearId), latest.getVersion(),
                latest.getGeneratedAt(), latest.isStale(), entries);
    }

    @Override
    @Transactional(readOnly = true)
    public MyDeansListResponse getMine(Long studentId) {
        Map<Long, String> yearNames = catalog.findAcademicYears().stream()
                .collect(Collectors.toMap(AcademicYearInfo::id, AcademicYearInfo::name, (a, b) -> a));
        List<MyDeansListResponse.Entry> entries = repository.findByStudentIdAndCurrentVersionTrue(studentId).stream()
                .filter(row -> row.getStatus() == DeansListStatus.LISTED)
                .sorted(Comparator.comparing(DeansListRecord::getAcademicYearId))
                .map(row -> new MyDeansListResponse.Entry(row.getAcademicYearId(), yearNames.get(row.getAcademicYearId()),
                        row.getListPosition() == null ? 0 : row.getListPosition(), row.getStudyYear(),
                        row.getYearGpa(), row.getGeneratedAt()))
                .toList();
        return new MyDeansListResponse(studentId, !entries.isEmpty(), entries);
    }

    @Override
    @Transactional
    public void markStaleForStudent(Long studentId) {
        Set<Long> yearIds = repository.findByStudentIdAndCurrentVersionTrue(studentId).stream()
                .map(DeansListRecord::getAcademicYearId)
                .collect(Collectors.toSet());
        if (!yearIds.isEmpty()) {
            repository.markStale(yearIds);
        }
    }

    // ------------------------------------------------------------------ helpers

    /**
     * Year of study in the academic year: the highest level among the year's registered subjects
     * and first attempts (repeats of lower-level subjects do not count). 0 when unknown.
     */
    private static int studyYear(List<ResultAttempt> history, Set<Long> semesterIds, Set<Long> registered,
                                 Map<Long, Integer> subjectLevels, AttemptResolver resolver) {
        int level = 0;
        for (ResultAttempt attempt : history) {
            if (semesterIds.contains(attempt.semesterId()) && !resolver.isNormalRepeat(attempt, history)) {
                level = Math.max(level, attempt.level());
            }
        }
        for (Long subjectId : registered) {
            Integer subjectLevel = subjectLevels.get(subjectId);
            if (subjectLevel != null && !isRepeatRegistration(subjectId, history, semesterIds)) {
                level = Math.max(level, subjectLevel);
            }
        }
        return level;
    }

    /** A registration for a subject the student already sat before this year is a repeat. */
    private static boolean isRepeatRegistration(Long subjectId, List<ResultAttempt> history, Set<Long> semesterIds) {
        return history.stream().anyMatch(a -> a.subjectId().equals(subjectId) && !semesterIds.contains(a.semesterId()));
    }

    private void notifyAfterCommit(List<Long> studentIds, AcademicYearInfo year) {
        if (studentIds.isEmpty()) {
            return;
        }
        Runnable send = () -> {
            try {
                notifications.notifyStudents(studentIds, "DEANS_LIST", "Dean's List " + year.name(),
                        "Congratulations! You are on the Dean's List for " + year.name() + ".",
                        "/analytics/deans-list/my");
            } catch (RuntimeException ex) {
                log.warn("M4 analytics: Dean's List notifications could not be sent", ex);
            }
        };
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    send.run();
                }
            });
        } else {
            send.run();
        }
    }

    private DeansListRecord latestOrThrow(Long academicYearId) {
        return repository.findFirstByAcademicYearIdOrderByVersionDesc(academicYearId)
                .orElseThrow(() -> new AnalyticsNotFoundException(
                        "No Dean's List has been generated for academic year " + academicYearId + " yet"));
    }

    private Map<Long, StudentInfo> studentsOf(List<DeansListRecord> rows) {
        return students.findByIds(rows.stream().map(DeansListRecord::getStudentId).toList()).stream()
                .collect(Collectors.toMap(StudentInfo::id, Function.identity(), (a, b) -> a));
    }

    private String yearName(Long academicYearId) {
        return catalog.findAcademicYear(academicYearId).map(AcademicYearInfo::name).orElse(null);
    }

    private static String registrationNo(StudentInfo student) {
        return student == null ? "" : Objects.requireNonNullElse(student.registrationNo(), "");
    }

    private static String fullName(StudentInfo student) {
        return student == null ? null : student.fullName();
    }
}
