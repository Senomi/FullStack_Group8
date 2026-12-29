package com.university.sfis.result.submission.service.impl;

import com.university.sfis.common.dto.PageResponse;
import com.university.sfis.common.service.FileStorageService;
import com.university.sfis.exception.BusinessRuleException;
import com.university.sfis.exception.ResourceNotFoundException;
import com.university.sfis.result.approval.dto.ApprovalResponse;
import com.university.sfis.result.approval.repository.ResultApprovalRepository;
import com.university.sfis.result.event.ResultWorkflowEvent;
import com.university.sfis.result.event.ResultAuditEvent;
import com.university.sfis.result.publication.repository.PublicationScheduleRepository;
import com.university.sfis.result.student.entity.ExaminationResult;
import com.university.sfis.result.student.repository.ExaminationResultRepository;
import com.university.sfis.result.submission.dto.SubmissionDetailResponse;
import com.university.sfis.result.submission.dto.LecturerDashboardResponse;
import com.university.sfis.result.submission.dto.SubmissionResponse;
import com.university.sfis.result.submission.dto.SubmissionHistoryResponse;
import com.university.sfis.result.submission.entity.ResultSubmission;
import com.university.sfis.result.submission.entity.ResultSubmissionHistory;
import com.university.sfis.result.submission.enums.SubmissionStatus;
import com.university.sfis.result.submission.repository.ResultSubmissionHistoryRepository;
import com.university.sfis.result.submission.repository.ResultSubmissionRepository;
import com.university.sfis.result.submission.service.ResultSubmissionService;
import com.university.sfis.result.upload.dto.PreviewRow;
import com.university.sfis.result.upload.entity.ResultUpload;
import com.university.sfis.result.upload.entity.ResultUploadRow;
import com.university.sfis.result.upload.entity.UploadStatus;
import com.university.sfis.result.upload.entity.ValidationStatus;
import com.university.sfis.result.upload.repository.ResultUploadRepository;
import com.university.sfis.result.upload.repository.ResultUploadRowRepository;
import com.university.sfis.security.CurrentUser;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.Year;
import java.util.List;
import java.util.Locale;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ResultSubmissionServiceImpl implements ResultSubmissionService {

    private final ResultSubmissionRepository submissionRepository;
    private final ResultSubmissionHistoryRepository historyRepository;
    private final ResultUploadRepository uploadRepository;
    private final ResultUploadRowRepository uploadRowRepository;
    private final ExaminationResultRepository resultRepository;
    private final ResultApprovalRepository approvalRepository;
    private final PublicationScheduleRepository publicationRepository;
    private final FileStorageService fileStorageService;
    private final ApplicationEventPublisher eventPublisher;

    public ResultSubmissionServiceImpl(
            ResultSubmissionRepository submissionRepository,
            ResultSubmissionHistoryRepository historyRepository,
            ResultUploadRepository uploadRepository,
            ResultUploadRowRepository uploadRowRepository,
            ExaminationResultRepository resultRepository,
            ResultApprovalRepository approvalRepository,
            PublicationScheduleRepository publicationRepository,
            FileStorageService fileStorageService,
            ApplicationEventPublisher eventPublisher) {
        this.submissionRepository = submissionRepository;
        this.historyRepository = historyRepository;
        this.uploadRepository = uploadRepository;
        this.uploadRowRepository = uploadRowRepository;
        this.resultRepository = resultRepository;
        this.approvalRepository = approvalRepository;
        this.publicationRepository = publicationRepository;
        this.fileStorageService = fileStorageService;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public SubmissionResponse submit(Long uploadId) {
        return createSubmission(uploadId, null);
    }

    @Override
    @Transactional
    public SubmissionResponse resubmit(Long rejectedSubmissionId, Long uploadId) {
        ResultSubmission original = lecturerSubmission(rejectedSubmissionId);
        if (original.getStatus() != SubmissionStatus.REJECTED) {
            throw new BusinessRuleException("Only rejected submissions can be resubmitted");
        }
        ResultUpload correctedUpload = uploadRepository
                .findByIdAndLecturerUserId(uploadId, CurrentUser.id())
                .orElseThrow(() -> new ResourceNotFoundException("Result upload not found"));
        if (!original.getCourseId().equals(correctedUpload.getCourseId())
                || !original.getSemesterId().equals(correctedUpload.getSemesterId())
                || !original.getAcademicYear().equals(correctedUpload.getAcademicYear())
                || !original.getExaminationType().equals(correctedUpload.getExaminationType())) {
            throw new BusinessRuleException(
                    "Corrected results must use the original examination context");
        }
        return createSubmission(uploadId, original.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<SubmissionResponse> mySubmissions(Pageable pageable) {
        return mySubmissions(null, null, null, null, null, null, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<SubmissionResponse> mySubmissions(
            Long courseId, Long semesterId, String academicYear, String examinationType,
            SubmissionStatus status, String search, Pageable pageable) {
        return PageResponse.from(submissionRepository.searchLecturerSubmissions(
                CurrentUser.id(), courseId, semesterId, blankToNull(academicYear),
                blankToNull(examinationType), status, blankToNull(search), pageable)
                .map(this::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public LecturerDashboardResponse lecturerDashboard(String academicYear, Long semesterId) {
        Long lecturerId = CurrentUser.id();
        String year = blankToNull(academicYear);
        var recentPage = submissionRepository.searchLecturerSubmissions(
                lecturerId, null, semesterId, year, null, null, null,
                PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "submittedAt")));
        return new LecturerDashboardResponse(
                uploadRepository.countLecturerUploads(lecturerId, null, year, semesterId),
                uploadRepository.countLecturerUploadsByStatuses(
                        lecturerId, java.util.Set.of(UploadStatus.DRAFT, UploadStatus.VALIDATED),
                        year, semesterId),
                submissionRepository.countLecturerStatus(
                        lecturerId, SubmissionStatus.PENDING, year, semesterId),
                submissionRepository.countLecturerStatus(
                        lecturerId, SubmissionStatus.APPROVED, year, semesterId),
                submissionRepository.countLecturerStatus(
                        lecturerId, SubmissionStatus.REJECTED, year, semesterId),
                submissionRepository.countLecturerStatus(
                        lecturerId, SubmissionStatus.PUBLISHED, year, semesterId),
                recentPage.getContent().stream().map(this::toResponse).toList());
    }

    @Override
    @Transactional(readOnly = true)
    public SubmissionDetailResponse getMySubmission(Long submissionId) {
        return detail(lecturerSubmission(submissionId));
    }

    @Override
    @Transactional(readOnly = true)
    public SubmissionDetailResponse getSubmissionForReview(Long submissionId) {
        return detail(findSubmission(submissionId));
    }

    @Override
    @Transactional(readOnly = true)
    public Resource getSubmissionFile(Long submissionId) {
        ResultSubmission submission = findSubmission(submissionId);
        return fileStorageService.load(submission.getUpload().getStoragePath());
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubmissionHistoryResponse> getHistory(Long submissionId) {
        ResultSubmission submission = lecturerSubmission(submissionId);
        return historyRepository.findAllBySubmissionIdOrderByChangedAtAsc(submission.getId())
                .stream().map(history -> new SubmissionHistoryResponse(
                        history.getId(), history.getPreviousStatus(), history.getNewStatus(),
                        history.getChangedBy(), history.getComment(), history.getChangedAt()))
                .toList();
    }

    private SubmissionResponse createSubmission(Long uploadId, Long supersedesId) {
        ResultUpload upload = uploadRepository.findByIdAndLecturerUserId(uploadId, CurrentUser.id())
                .orElseThrow(() -> new ResourceNotFoundException("Result upload not found"));
        if (upload.getStatus() != UploadStatus.VALIDATED
                || upload.getValidRows() <= 0 || upload.getInvalidRows() != 0) {
            throw new BusinessRuleException("Only fully validated uploads with valid records can be submitted");
        }
        List<ResultUploadRow> rows = uploadRowRepository.findAllByUploadIdOrderByExcelRowNumber(uploadId);
        if (rows.isEmpty() || rows.stream().anyMatch(row ->
                row.getValidationStatus() != ValidationStatus.VALID
                        || row.getStudentId() == null || row.getGrade() == null)) {
            throw new BusinessRuleException("Upload rows are incomplete or have not passed validation");
        }

        ResultSubmission submission = new ResultSubmission();
        submission.setSubmissionReference("TMP-" + java.util.UUID.randomUUID());
        submission.setLecturerUserId(CurrentUser.id());
        submission.setCourseId(upload.getCourseId());
        submission.setSemesterId(upload.getSemesterId());
        submission.setAcademicYear(upload.getAcademicYear());
        submission.setExaminationType(upload.getExaminationType());
        submission.setUpload(upload);
        submission.setSupersedesSubmissionId(supersedesId);
        submission.setTotalRecords(rows.size());
        submission.setStatus(SubmissionStatus.PENDING);
        submission.setSubmittedAt(LocalDateTime.now(ZoneOffset.UTC));
        submission = submissionRepository.save(submission);
        submission.setSubmissionReference(String.format(
                Locale.ROOT, "SUB-%d-%06d", Year.now().getValue(), submission.getId()));
        submissionRepository.save(submission);

        ResultSubmission finalSubmission = submission;
        List<ExaminationResult> results = rows.stream().map(row -> {
            ExaminationResult result = new ExaminationResult();
            result.setSubmission(finalSubmission);
            result.setStudentId(row.getStudentId());
            result.setRegistrationNumber(row.getRegistrationNumber());
            result.setStudentName(row.getStudentName());
            result.setExcelRowNumber(row.getExcelRowNumber());
            result.setCourseId(upload.getCourseId());
            result.setSemesterId(upload.getSemesterId());
            result.setAcademicYear(upload.getAcademicYear());
            result.setExaminationType(upload.getExaminationType());
            result.setMarks(row.getMarks());
            result.setGrade(row.getGrade());
            result.setGradePoint(row.getGradePoint());
            result.setGradeScaleId(row.getGradeScaleId());
            return result;
        }).toList();
        resultRepository.saveAll(results);
        upload.setStatus(UploadStatus.SUBMITTED);
        uploadRepository.save(upload);
        recordStatus(submission, null, SubmissionStatus.PENDING, CurrentUser.id(),
                supersedesId == null ? "Result submission created" : "Corrected resubmission created");
        eventPublisher.publishEvent(new ResultWorkflowEvent(
                ResultWorkflowEvent.Type.SUBMITTED, submission.getId(), submission.getLecturerUserId(),
                "Examination results submitted for review"));
        eventPublisher.publishEvent(new ResultAuditEvent(CurrentUser.id(), "SUBMIT",
                "RESULT_SUBMISSION", submission.getId(), null, SubmissionStatus.PENDING.name(),
                "Examination results submitted for review"));
        return toResponse(submission);
    }

    private SubmissionDetailResponse detail(ResultSubmission submission) {
        List<PreviewRow> rows = resultRepository.findAllBySubmissionIdOrderByRegistrationNumber(
                        submission.getId()).stream()
                .map(result -> new PreviewRow(
                        result.getExcelRowNumber(), result.getRegistrationNumber(),
                        result.getStudentName(), result.getMarks(),
                        result.getGrade(), result.getGradePoint(), ValidationStatus.VALID, List.of()))
                .toList();
        List<ApprovalResponse> decisions = approvalRepository
                .findAllBySubmissionIdOrderByDecisionAtDesc(submission.getId()).stream()
                .map(approval -> new ApprovalResponse(
                        approval.getId(), submission.getId(), approval.getAdministratorUserId(),
                        approval.getDecision(), approval.getComment(), approval.getDecisionAt()))
                .toList();
        var publication = publicationRepository.findBySubmissionId(submission.getId())
                .map(schedule -> new SubmissionDetailResponse.LocalDateTimePublication(
                        schedule.getId(), schedule.getScheduledAt(), schedule.getPublishedAt(),
                        schedule.getStatus().name(), schedule.getAdministrativeNote()))
                .orElse(null);
        return new SubmissionDetailResponse(toResponse(submission),
                submission.getUpload().getOriginalFilename(), rows, decisions, publication);
    }

    private ResultSubmission lecturerSubmission(Long id) {
        return submissionRepository.findByIdAndLecturerUserId(id, CurrentUser.id())
                .orElseThrow(() -> new ResourceNotFoundException("Result submission not found"));
    }

    private ResultSubmission findSubmission(Long id) {
        return submissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Result submission not found"));
    }

    private void recordStatus(ResultSubmission submission, SubmissionStatus previous,
                              SubmissionStatus next, Long changedBy, String comment) {
        ResultSubmissionHistory history = new ResultSubmissionHistory();
        history.setSubmission(submission);
        history.setPreviousStatus(previous);
        history.setNewStatus(next);
        history.setChangedBy(changedBy);
        history.setComment(comment);
        history.setChangedAt(LocalDateTime.now(ZoneOffset.UTC));
        historyRepository.save(history);
    }

    private SubmissionResponse toResponse(ResultSubmission submission) {
        return new SubmissionResponse(submission.getId(), submission.getSubmissionReference(),
                submission.getLecturerUserId(), submission.getCourseId(), submission.getSemesterId(),
                submission.getAcademicYear(), submission.getExaminationType(),
                submission.getTotalRecords(), submission.getStatus(), submission.getSubmittedAt());
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
