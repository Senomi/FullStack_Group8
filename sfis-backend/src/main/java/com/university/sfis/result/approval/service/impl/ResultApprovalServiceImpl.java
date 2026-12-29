package com.university.sfis.result.approval.service.impl;

import com.university.sfis.common.dto.PageResponse;
import com.university.sfis.exception.BusinessRuleException;
import com.university.sfis.exception.ResourceNotFoundException;
import com.university.sfis.result.approval.dto.ApprovalResponse;
import com.university.sfis.result.approval.dto.AdminDashboardResponse;
import com.university.sfis.result.approval.entity.ApprovalDecision;
import com.university.sfis.result.approval.entity.ResultApproval;
import com.university.sfis.result.approval.repository.ResultApprovalRepository;
import com.university.sfis.result.approval.service.ResultApprovalService;
import com.university.sfis.result.event.ResultWorkflowEvent;
import com.university.sfis.result.event.ResultAuditEvent;
import com.university.sfis.result.student.repository.ExaminationResultRepository;
import com.university.sfis.result.publication.entity.PublicationStatus;
import com.university.sfis.result.publication.repository.PublicationScheduleRepository;
import com.university.sfis.result.submission.dto.SubmissionDetailResponse;
import com.university.sfis.result.submission.dto.SubmissionResponse;
import com.university.sfis.result.submission.entity.ResultSubmission;
import com.university.sfis.result.submission.entity.ResultSubmissionHistory;
import com.university.sfis.result.submission.enums.SubmissionStatus;
import com.university.sfis.result.submission.repository.ResultSubmissionHistoryRepository;
import com.university.sfis.result.submission.repository.ResultSubmissionRepository;
import com.university.sfis.security.CurrentUser;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ResultApprovalServiceImpl implements ResultApprovalService {

    private final ResultSubmissionRepository submissionRepository;
    private final ResultSubmissionHistoryRepository historyRepository;
    private final ResultApprovalRepository approvalRepository;
    private final ExaminationResultRepository resultRepository;
    private final PublicationScheduleRepository publicationRepository;
    private final com.university.sfis.result.submission.service.ResultSubmissionService submissionService;
    private final ApplicationEventPublisher eventPublisher;

    public ResultApprovalServiceImpl(
            ResultSubmissionRepository submissionRepository,
            ResultSubmissionHistoryRepository historyRepository,
            ResultApprovalRepository approvalRepository,
            ExaminationResultRepository resultRepository,
            PublicationScheduleRepository publicationRepository,
            com.university.sfis.result.submission.service.ResultSubmissionService submissionService,
            ApplicationEventPublisher eventPublisher) {
        this.submissionRepository = submissionRepository;
        this.historyRepository = historyRepository;
        this.approvalRepository = approvalRepository;
        this.resultRepository = resultRepository;
        this.publicationRepository = publicationRepository;
        this.submissionService = submissionService;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional(readOnly = true)
    public AdminDashboardResponse dashboard() {
        return new AdminDashboardResponse(
                submissionRepository.count(),
                submissionRepository.countByStatus(SubmissionStatus.PENDING),
                submissionRepository.countByStatus(SubmissionStatus.APPROVED),
                submissionRepository.countByStatus(SubmissionStatus.REJECTED),
                publicationRepository.countByStatus(PublicationStatus.SCHEDULED),
                submissionRepository.countByStatus(SubmissionStatus.PUBLISHED),
                submissionRepository.findTop20ByOrderBySubmittedAtDesc().stream()
                        .map(this::toResponse).toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<SubmissionResponse> pending(org.springframework.data.domain.Pageable pageable) {
        return PageResponse.from(submissionRepository.findAllByStatus(
                SubmissionStatus.PENDING, pageable).map(this::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubmissionResponse> approved() {
        return submissionRepository.findAllByStatusOrderBySubmittedAtAsc(SubmissionStatus.APPROVED)
                .stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SubmissionDetailResponse getForReview(Long submissionId) {
        return submissionService.getSubmissionForReview(submissionId);
    }

    @Override
    @Transactional(readOnly = true)
    public Resource getSubmissionFile(Long submissionId) {
        return submissionService.getSubmissionFile(submissionId);
    }

    @Override
    @Transactional
    public ApprovalResponse approve(Long submissionId, String comment) {
        return decide(submissionId, ApprovalDecision.APPROVED, comment);
    }

    @Override
    @Transactional
    public ApprovalResponse reject(Long submissionId, String reason) {
        if (reason == null || reason.isBlank()) {
            throw new BusinessRuleException("A meaningful rejection reason is required");
        }
        return decide(submissionId, ApprovalDecision.REJECTED, reason.trim());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApprovalResponse> history() {
        return approvalRepository.findTop50ByOrderByDecisionAtDesc().stream()
                .map(this::toResponse).toList();
    }

    private ApprovalResponse decide(Long submissionId, ApprovalDecision decision, String comment) {
        ResultSubmission submission = submissionRepository.findLockedById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Result submission not found"));
        if (submission.getStatus() != SubmissionStatus.PENDING) {
            throw new BusinessRuleException("Only pending submissions can be approved or rejected");
        }
        long resultCount = resultRepository.countBySubmissionId(submissionId);
        if (resultCount <= 0 || resultCount != submission.getTotalRecords()) {
            throw new BusinessRuleException("Submission does not contain a complete set of result records");
        }

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        ResultApproval approval = new ResultApproval();
        approval.setSubmission(submission);
        approval.setAdministratorUserId(CurrentUser.id());
        approval.setDecision(decision);
        approval.setComment(comment);
        approval.setDecisionAt(now);
        approvalRepository.save(approval);

        SubmissionStatus previous = submission.getStatus();
        SubmissionStatus next = decision == ApprovalDecision.APPROVED
                ? SubmissionStatus.APPROVED : SubmissionStatus.REJECTED;
        submission.setStatus(next);
        submissionRepository.save(submission);
        ResultSubmissionHistory history = new ResultSubmissionHistory();
        history.setSubmission(submission);
        history.setPreviousStatus(previous);
        history.setNewStatus(next);
        history.setChangedBy(CurrentUser.id());
        history.setComment(comment);
        history.setChangedAt(now);
        historyRepository.save(history);
        eventPublisher.publishEvent(new ResultAuditEvent(CurrentUser.id(),
                decision.name(), "RESULT_SUBMISSION", submission.getId(),
                previous.name(), next.name(), comment));

        eventPublisher.publishEvent(new ResultWorkflowEvent(
                decision == ApprovalDecision.APPROVED
                        ? ResultWorkflowEvent.Type.APPROVED : ResultWorkflowEvent.Type.REJECTED,
                submission.getId(), submission.getLecturerUserId(),
                decision == ApprovalDecision.APPROVED
                        ? "Examination results approved" : "Examination results rejected: " + comment));
        return toResponse(approval);
    }

    private SubmissionResponse toResponse(ResultSubmission submission) {
        return new SubmissionResponse(submission.getId(), submission.getSubmissionReference(),
                submission.getLecturerUserId(), submission.getCourseId(), submission.getSemesterId(),
                submission.getAcademicYear(), submission.getExaminationType(),
                submission.getTotalRecords(), submission.getStatus(), submission.getSubmittedAt());
    }

    private ApprovalResponse toResponse(ResultApproval approval) {
        return new ApprovalResponse(approval.getId(), approval.getSubmission().getId(),
                approval.getAdministratorUserId(), approval.getDecision(), approval.getComment(),
                approval.getDecisionAt());
    }
}
