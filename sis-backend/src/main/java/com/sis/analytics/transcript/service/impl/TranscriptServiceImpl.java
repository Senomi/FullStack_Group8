package com.sis.analytics.transcript.service.impl;

import com.sis.analytics.calculation.model.StudentPerformance;
import com.sis.analytics.integration.port.AcademicCatalogPort;
import com.sis.analytics.integration.port.StudentDirectoryPort;
import com.sis.analytics.integration.port.dto.CourseInfo;
import com.sis.analytics.integration.port.dto.StudentInfo;
import com.sis.analytics.report.entity.ReportType;
import com.sis.analytics.report.service.ReportHistoryService;
import com.sis.analytics.student.service.ResultAttemptLoader;
import com.sis.analytics.support.config.AnalyticsCalculators;
import com.sis.analytics.support.config.AnalyticsProperties;
import com.sis.analytics.support.exception.AnalyticsBusinessRuleException;
import com.sis.analytics.support.exception.AnalyticsNotFoundException;
import com.sis.analytics.support.security.AnalyticsAccessGuard;
import com.sis.analytics.support.security.CurrentUser;
import com.sis.analytics.transcript.dto.IssuedTranscriptInfo;
import com.sis.analytics.transcript.dto.TranscriptIssueResponse;
import com.sis.analytics.transcript.dto.TranscriptPdf;
import com.sis.analytics.transcript.dto.TranscriptResponse;
import com.sis.analytics.transcript.dto.TranscriptVerifyResponse;
import com.sis.analytics.transcript.entity.TranscriptRecord;
import com.sis.analytics.transcript.entity.TranscriptStatus;
import com.sis.analytics.transcript.model.TranscriptData;
import com.sis.analytics.transcript.pdf.TranscriptPdfGenerator;
import com.sis.analytics.transcript.repository.TranscriptRecordRepository;
import com.sis.analytics.transcript.service.TranscriptAssembler;
import com.sis.analytics.transcript.service.TranscriptFileStore;
import com.sis.analytics.transcript.service.TranscriptService;
import com.sis.analytics.transcript.service.TranscriptSnapshotCodec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class TranscriptServiceImpl implements TranscriptService {

    private static final Logger log = LoggerFactory.getLogger(TranscriptServiceImpl.class);

    private final TranscriptRecordRepository repository;
    private final StudentDirectoryPort students;
    private final AcademicCatalogPort catalog;
    private final ResultAttemptLoader loader;
    private final AnalyticsCalculators calculators;
    private final TranscriptPdfGenerator pdfGenerator;
    private final TranscriptFileStore fileStore;
    private final ReportHistoryService reportHistory;
    private final AnalyticsAccessGuard guard;

    public TranscriptServiceImpl(TranscriptRecordRepository repository, StudentDirectoryPort students,
                                 AcademicCatalogPort catalog, ResultAttemptLoader loader,
                                 AnalyticsCalculators calculators, TranscriptPdfGenerator pdfGenerator,
                                 TranscriptFileStore fileStore, ReportHistoryService reportHistory,
                                 AnalyticsAccessGuard guard) {
        this.repository = repository;
        this.students = students;
        this.catalog = catalog;
        this.loader = loader;
        this.calculators = calculators;
        this.pdfGenerator = pdfGenerator;
        this.fileStore = fileStore;
        this.reportHistory = reportHistory;
        this.guard = guard;
    }

    @Override
    @Transactional(readOnly = true)
    public TranscriptResponse preview(Long studentId) {
        TranscriptData data = buildData(requireStudent(studentId));
        IssuedTranscriptInfo latest = repository.findFirstByStudentIdOrderByIssuedAtDescIdDesc(studentId)
                .map(IssuedTranscriptInfo::from).orElse(null);
        return new TranscriptResponse(data, latest);
    }

    @Override
    @Transactional(readOnly = true)
    public TranscriptPdf downloadPdf(Long studentId) {
        StudentInfo student = requireStudent(studentId);
        Optional<TranscriptRecord> issued =
                repository.findFirstByStudentIdAndStatusOrderByIssuedAtDescIdDesc(studentId, TranscriptStatus.ISSUED);
        if (issued.isPresent()) {
            TranscriptRecord record = issued.get();
            byte[] pdf = fileStore.read(record.getPdfPath())
                    .orElseGet(() -> pdfGenerator.render(TranscriptSnapshotCodec.decode(record.getSnapshot()), mark(record)));
            return new TranscriptPdf(fileName(student, record.getTranscriptNo()), pdf, true);
        }
        byte[] pdf = pdfGenerator.render(buildData(student), null);
        return new TranscriptPdf(fileName(student, "provisional"), pdf, false);
    }

    @Override
    @Transactional
    public TranscriptIssueResponse issue(Long studentId) {
        CurrentUser user = guard.requireUser();
        StudentInfo student = requireStudent(studentId);
        TranscriptData data = buildData(student);
        if (data.semesters().isEmpty()) {
            throw new AnalyticsBusinessRuleException(
                    "Student " + student.registrationNo() + " has no published results, so no transcript can be issued");
        }
        String snapshot = TranscriptSnapshotCodec.encode(data);
        String hash = TranscriptSnapshotCodec.sha256(snapshot);
        LocalDateTime issuedAt = LocalDateTime.now();

        // Save first with a temporary number to get the id, then assign TR-<year>-<id>.
        TranscriptRecord record = repository.save(new TranscriptRecord("PENDING-" + UUID.randomUUID(), studentId,
                student.registrationNo(), student.fullName(), data.programme(), data.cgpa(), data.degreeClass(),
                snapshot, hash, issuedAt, user.userId(), user.username()));
        AnalyticsProperties.Transcript settings = calculators.properties().getTranscript();
        String transcriptNo = String.format("%s-%d-%06d", settings.getNumberPrefix(), issuedAt.getYear(), record.getId());
        record.assignTranscriptNo(transcriptNo);

        boolean pdfStored = false;
        try {
            byte[] pdf = pdfGenerator.render(data, mark(record));
            record.setPdfPath(fileStore.save(transcriptNo, pdf));
            pdfStored = true;
        } catch (Exception ex) {
            // The snapshot is the source of truth; the PDF is re-rendered on download.
            log.warn("M4 analytics: transcript {} issued but its PDF could not be stored", transcriptNo, ex);
        }
        repository.save(record);

        reportHistory.record(ReportType.TRANSCRIPT, transcriptNo,
                "Issued for " + student.registrationNo() + " (CGPA " + data.cgpa() + ")", 1, user);

        return new TranscriptIssueResponse(transcriptNo, studentId, student.registrationNo(), issuedAt, data.cgpa(),
                data.degreeClass(), hash, verifyUrl(transcriptNo), pdfStored);
    }

    @Override
    @Transactional(readOnly = true)
    public TranscriptVerifyResponse verify(String transcriptNo) {
        String number = transcriptNo == null ? "" : transcriptNo.trim();
        Optional<TranscriptRecord> found = repository.findByTranscriptNo(number);
        if (found.isEmpty()) {
            return new TranscriptVerifyResponse(number, false, null, null, null, null, null,
                    "No transcript with this number was issued");
        }
        TranscriptRecord record = found.get();
        boolean untouched = TranscriptSnapshotCodec.sha256(record.getSnapshot()).equals(record.getSnapshotHash());
        if (!untouched) {
            return new TranscriptVerifyResponse(number, false, record.getStatus(), null, null, null, null,
                    "The stored data does not match the issued fingerprint");
        }
        LocalDate issueDate = record.getIssuedAt().toLocalDate();
        if (record.getStatus() == TranscriptStatus.SUPERSEDED) {
            return new TranscriptVerifyResponse(number, false, record.getStatus(), record.getStudentName(),
                    record.getProgramme(), record.getCgpa(), issueDate,
                    "This transcript was genuine but was superseded on "
                            + record.getSupersededAt().toLocalDate() + " after a result was corrected");
        }
        return new TranscriptVerifyResponse(number, true, record.getStatus(), record.getStudentName(),
                record.getProgramme(), record.getCgpa(), issueDate, "Authentic transcript");
    }

    @Override
    @Transactional
    public void supersedeForStudent(Long studentId) {
        LocalDateTime now = LocalDateTime.now();
        for (TranscriptRecord record : repository.findByStudentIdAndStatus(studentId, TranscriptStatus.ISSUED)) {
            record.supersede(now);
            repository.save(record);
        }
    }

    // ------------------------------------------------------------------ helpers

    private TranscriptData buildData(StudentInfo student) {
        StudentPerformance performance =
                calculators.performanceCalculator().calculate(student.id(), loader.forStudent(student.id()));
        String programme = catalog.findCourse(student.courseId()).map(CourseInfo::name).orElse(null);
        AnalyticsProperties.Transcript settings = calculators.properties().getTranscript();
        return TranscriptAssembler.assemble(settings.getUniversityName(), settings.getFacultyName(),
                new TranscriptAssembler.StudentDetails(student.id(), student.registrationNo(), student.fullName(),
                        programme, student.intakeYear()),
                performance, LocalDate.now());
    }

    private TranscriptPdfGenerator.OfficialMark mark(TranscriptRecord record) {
        return new TranscriptPdfGenerator.OfficialMark(record.getTranscriptNo(), record.getIssuedAt(),
                verifyUrl(record.getTranscriptNo()), record.getSnapshotHash());
    }

    private String verifyUrl(String transcriptNo) {
        String base = calculators.properties().getTranscript().getVerifyUrlBase();
        String trimmed = base.endsWith("/") ? base.substring(0, base.length() - 1) : base;
        return trimmed + "/" + transcriptNo + "/verify";
    }

    private StudentInfo requireStudent(Long studentId) {
        return students.findById(studentId)
                .orElseThrow(() -> new AnalyticsNotFoundException("Student " + studentId + " not found"));
    }

    private static String fileName(StudentInfo student, String suffix) {
        String registration = student.registrationNo() == null ? String.valueOf(student.id())
                : student.registrationNo().replaceAll("[^A-Za-z0-9]", "_");
        return "transcript-" + registration + "-" + suffix + ".pdf";
    }
}
