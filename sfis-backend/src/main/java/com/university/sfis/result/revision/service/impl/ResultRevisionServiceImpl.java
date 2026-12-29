package com.university.sfis.result.revision.service.impl;

import com.university.sfis.exception.BadRequestException;
import com.university.sfis.exception.BusinessRuleException;
import com.university.sfis.exception.ResourceNotFoundException;
import com.university.sfis.result.event.ResultWorkflowEvent;
import com.university.sfis.result.event.ResultAuditEvent;
import com.university.sfis.result.grading.GradeCalculator;
import com.university.sfis.result.integration.GradeResult;
import com.university.sfis.result.revision.dto.ReviseRequest;
import com.university.sfis.result.revision.dto.RevisionResponse;
import com.university.sfis.result.revision.entity.ResultRevision;
import com.university.sfis.result.revision.repository.ResultRevisionRepository;
import com.university.sfis.result.revision.service.ResultRevisionService;
import com.university.sfis.result.student.entity.ExaminationResult;
import com.university.sfis.result.student.repository.ExaminationResultRepository;
import com.university.sfis.result.submission.enums.SubmissionStatus;
import com.university.sfis.result.upload.validation.MarksValidator;
import com.university.sfis.security.CurrentUser;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ResultRevisionServiceImpl implements ResultRevisionService {

    private final ResultRevisionRepository revisionRepository;
    private final ExaminationResultRepository resultRepository;
    private final GradeCalculator gradeCalculator;
    private final MarksValidator marksValidator;
    private final ApplicationEventPublisher eventPublisher;

    public ResultRevisionServiceImpl(ResultRevisionRepository revisionRepository,
                                     ExaminationResultRepository resultRepository,
                                     GradeCalculator gradeCalculator,
                                     MarksValidator marksValidator,
                                     ApplicationEventPublisher eventPublisher) {
        this.revisionRepository = revisionRepository;
        this.resultRepository = resultRepository;
        this.gradeCalculator = gradeCalculator;
        this.marksValidator = marksValidator;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RevisionResponse> historyForSubmission(Long submissionId) {
        return revisionRepository
                .findAllByExaminationResult_Submission_IdOrderByRevisedAtAsc(submissionId)
                .stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public RevisionResponse revise(Long resultId, ReviseRequest request) {
        if (request.marks() == null) {
            throw new BadRequestException("Revised marks are required");
        }
        String validation = marksValidator.validate(request.marks());
        if (validation != null) {
            throw new BadRequestException(validation);
        }
        ExaminationResult result = resultRepository.findLockedById(resultId)
                .orElseThrow(() -> new ResourceNotFoundException("Examination result not found"));
        if (result.getSubmission().getStatus() != SubmissionStatus.PUBLISHED) {
            throw new BusinessRuleException("Only published results can be revised");
        }
        GradeResult grade = gradeCalculator.calculate(
                result.getCourseId(), result.getAcademicYear(), request.marks());

        ResultRevision revision = new ResultRevision();
        revision.setExaminationResult(result);
        revision.setAdministratorUserId(CurrentUser.id());
        revision.setPreviousMarks(result.getMarks());
        revision.setNewMarks(request.marks());
        revision.setPreviousGrade(result.getGrade());
        revision.setNewGrade(grade.grade());
        revision.setPreviousGradePoint(result.getGradePoint());
        revision.setNewGradePoint(grade.gradePoint());
        revision.setPreviousGradeScaleId(result.getGradeScaleId());
        revision.setNewGradeScaleId(grade.scaleId());
        revision.setReason(request.reason().trim());
        revision.setRevisedAt(LocalDateTime.now(ZoneOffset.UTC));
        revisionRepository.save(revision);

        result.setMarks(request.marks());
        result.setGrade(grade.grade());
        result.setGradePoint(grade.gradePoint());
        result.setGradeScaleId(grade.scaleId());
        resultRepository.save(result);
        eventPublisher.publishEvent(new ResultWorkflowEvent(
                ResultWorkflowEvent.Type.REVISED, result.getSubmission().getId(),
                result.getSubmission().getLecturerUserId(), "A published result was revised"));
        eventPublisher.publishEvent(new ResultAuditEvent(CurrentUser.id(), "REVISE",
                "EXAMINATION_RESULT", result.getId(), revision.getPreviousMarks().toPlainString(),
                revision.getNewMarks().toPlainString(), request.reason().trim()));
        return toResponse(revision);
    }

    private RevisionResponse toResponse(ResultRevision revision) {
        return new RevisionResponse(revision.getId(), revision.getExaminationResult().getId(),
                revision.getAdministratorUserId(), revision.getPreviousMarks(), revision.getNewMarks(),
                revision.getPreviousGrade(), revision.getNewGrade(),
                revision.getPreviousGradePoint(), revision.getNewGradePoint(),
                revision.getPreviousGradeScaleId(), revision.getNewGradeScaleId(),
                revision.getReason(), revision.getRevisedAt());
    }
}
