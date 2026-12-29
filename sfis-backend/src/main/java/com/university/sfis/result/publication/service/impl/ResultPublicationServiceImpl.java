package com.university.sfis.result.publication.service.impl;

import com.university.sfis.exception.BusinessRuleException;
import com.university.sfis.exception.ResourceNotFoundException;
import com.university.sfis.result.event.ResultWorkflowEvent;
import com.university.sfis.result.event.ResultAuditEvent;
import com.university.sfis.result.publication.dto.ScheduleRequest;
import com.university.sfis.result.publication.dto.ScheduleResponse;
import com.university.sfis.result.publication.entity.PublicationSchedule;
import com.university.sfis.result.publication.entity.PublicationStatus;
import com.university.sfis.result.publication.repository.PublicationScheduleRepository;
import com.university.sfis.result.publication.service.ResultPublicationService;
import com.university.sfis.result.student.repository.ExaminationResultRepository;
import com.university.sfis.result.submission.entity.ResultSubmission;
import com.university.sfis.result.submission.entity.ResultSubmissionHistory;
import com.university.sfis.result.submission.enums.SubmissionStatus;
import com.university.sfis.result.submission.repository.ResultSubmissionHistoryRepository;
import com.university.sfis.result.submission.repository.ResultSubmissionRepository;
import com.university.sfis.security.CurrentUser;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class ResultPublicationServiceImpl implements ResultPublicationService {

    private final ResultSubmissionRepository submissionRepository;
    private final ResultSubmissionHistoryRepository historyRepository;
    private final PublicationScheduleRepository publicationRepository;
    private final ExaminationResultRepository resultRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final ObjectProvider<ResultPublicationService> publicationServiceProvider;

    public ResultPublicationServiceImpl(
            ResultSubmissionRepository submissionRepository,
            ResultSubmissionHistoryRepository historyRepository,
            PublicationScheduleRepository publicationRepository,
            ExaminationResultRepository resultRepository,
            ApplicationEventPublisher eventPublisher,
            ObjectProvider<ResultPublicationService> publicationServiceProvider) {
        this.submissionRepository = submissionRepository;
        this.historyRepository = historyRepository;
        this.publicationRepository = publicationRepository;
        this.resultRepository = resultRepository;
        this.eventPublisher = eventPublisher;
        this.publicationServiceProvider = publicationServiceProvider;
    }

    @Override
    @Transactional
    public ScheduleResponse schedule(Long submissionId, ScheduleRequest request) {
        ResultSubmission submission = approvedSubmission(submissionId);
        validateFuture(request.scheduledAt());
        PublicationSchedule schedule = publicationRepository.findBySubmissionId(submissionId)
                .orElse(null);
        if (schedule != null && schedule.getStatus() != PublicationStatus.CANCELLED) {
            throw new BusinessRuleException("A publication record already exists for this submission");
        }
        if (schedule == null) {
            schedule = new PublicationSchedule();
            schedule.setSubmission(submission);
        }
        schedule.setScheduledAt(toUtc(request.scheduledAt()));
        schedule.setAdministrativeNote(request.administrativeNote());
        schedule.setStatus(PublicationStatus.SCHEDULED);
        publicationRepository.save(schedule);
        transition(submission, SubmissionStatus.SCHEDULED, CurrentUser.id(),
                "Publication scheduled for " + request.scheduledAt());
        eventPublisher.publishEvent(new ResultAuditEvent(CurrentUser.id(), "SCHEDULE",
                "PUBLICATION", schedule.getId(), SubmissionStatus.APPROVED.name(),
                SubmissionStatus.SCHEDULED.name(), "Publication schedule created"));
        eventPublisher.publishEvent(new ResultWorkflowEvent(
                ResultWorkflowEvent.Type.PUBLICATION_SCHEDULED, submissionId, CurrentUser.id(),
                "Publication schedule created"));
        return toResponse(schedule);
    }

    @Override
    @Transactional
    public ScheduleResponse reschedule(Long submissionId, ScheduleRequest request) {
        PublicationSchedule schedule = scheduleBySubmission(submissionId);
        if (schedule.getStatus() != PublicationStatus.SCHEDULED
                || schedule.getSubmission().getStatus() != SubmissionStatus.SCHEDULED) {
            throw new BusinessRuleException("Only scheduled publications can be rescheduled");
        }
        if (schedule.getScheduledAt() == null
                || !schedule.getScheduledAt().isAfter(LocalDateTime.now(ZoneOffset.UTC))) {
            throw new BusinessRuleException("Only future publications can be rescheduled");
        }
        validateFuture(request.scheduledAt());
        String previousScheduledAt = schedule.getScheduledAt().toString();
        schedule.setScheduledAt(toUtc(request.scheduledAt()));
        schedule.setAdministrativeNote(request.administrativeNote());
        publicationRepository.save(schedule);
        recordHistory(schedule.getSubmission(), SubmissionStatus.SCHEDULED,
                SubmissionStatus.SCHEDULED, CurrentUser.id(), "Publication rescheduled");
        eventPublisher.publishEvent(new ResultAuditEvent(CurrentUser.id(), "RESCHEDULE",
                "PUBLICATION", schedule.getId(), previousScheduledAt,
                toUtc(request.scheduledAt()).toString(), "Publication schedule changed"));
        eventPublisher.publishEvent(new ResultWorkflowEvent(
                ResultWorkflowEvent.Type.PUBLICATION_SCHEDULED, submissionId, CurrentUser.id(),
                "Publication schedule changed"));
        return toResponse(schedule);
    }

    @Override
    @Transactional
    public void cancel(Long submissionId) {
        PublicationSchedule schedule = scheduleBySubmission(submissionId);
        if (schedule.getStatus() != PublicationStatus.SCHEDULED
                || schedule.getSubmission().getStatus() != SubmissionStatus.SCHEDULED
                || schedule.getScheduledAt() == null
                || !schedule.getScheduledAt().isAfter(LocalDateTime.now(ZoneOffset.UTC))) {
            throw new BusinessRuleException("Only future scheduled publications can be cancelled");
        }
        schedule.setStatus(PublicationStatus.CANCELLED);
        publicationRepository.save(schedule);
        transition(schedule.getSubmission(), SubmissionStatus.APPROVED,
                CurrentUser.id(), "Publication schedule cancelled");
        eventPublisher.publishEvent(new ResultAuditEvent(CurrentUser.id(), "CANCEL_SCHEDULE",
                "PUBLICATION", schedule.getId(), PublicationStatus.SCHEDULED.name(),
                PublicationStatus.CANCELLED.name(), "Publication schedule cancelled"));
    }

    @Override
    @Transactional
    public ScheduleResponse publishNow(Long submissionId) {
        ResultSubmission submission = approvedSubmission(submissionId);
        return publish(submission, null, CurrentUser.id());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ScheduleResponse> schedules() {
        return publicationRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toResponse).toList();
    }

    @Override
    public void publishDueSchedules() {
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        List<Long> dueIds = publicationRepository.findAllByStatusAndScheduledAtLessThanEqual(
                        PublicationStatus.SCHEDULED, now).stream()
                .map(PublicationSchedule::getId).toList();
        ResultPublicationService serviceProxy = publicationServiceProvider.getObject();
        for (Long dueId : dueIds) {
            try {
                serviceProxy.publishScheduled(dueId);
            } catch (RuntimeException ex) {
                log.error("Could not publish due examination result schedule {}", dueId, ex);
                publicationRepository.findById(dueId).ifPresent(schedule ->
                        eventPublisher.publishEvent(new ResultWorkflowEvent(
                                ResultWorkflowEvent.Type.PUBLICATION_FAILED,
                                schedule.getSubmission().getId(), null,
                                "Scheduled publication failed and requires administrator attention")));
            }
        }
    }

    @Override
    @Transactional
    public void publishScheduled(Long scheduleId) {
        PublicationSchedule schedule = publicationRepository.findLockedById(scheduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Publication schedule not found"));
        if (schedule.getStatus() != PublicationStatus.SCHEDULED
                || schedule.getScheduledAt() == null
                || schedule.getScheduledAt().isAfter(LocalDateTime.now(ZoneOffset.UTC))) {
            return;
        }
        ResultSubmission submission = schedule.getSubmission();
        if (submission.getStatus() != SubmissionStatus.SCHEDULED) {
            throw new BusinessRuleException("Scheduled submission is no longer eligible for publication");
        }
        publish(submission, schedule, null);
    }

    private ScheduleResponse publish(ResultSubmission submission, PublicationSchedule schedule,
                                     Long publisherId) {
        if (submission.getStatus() != SubmissionStatus.APPROVED
                && submission.getStatus() != SubmissionStatus.SCHEDULED) {
            throw new BusinessRuleException("Only approved submissions can be published");
        }
        long resultCount = resultRepository.countBySubmissionId(submission.getId());
        if (resultCount <= 0 || resultCount != submission.getTotalRecords()) {
            throw new BusinessRuleException("Submission has no complete set of approved results");
        }
        PublicationSchedule publication = schedule;
        if (publication == null) {
            publication = publicationRepository.findBySubmissionId(submission.getId())
                    .orElseGet(() -> {
                        PublicationSchedule created = new PublicationSchedule();
                        created.setSubmission(submission);
                        return created;
                    });
        }
        if (publication.getStatus() == PublicationStatus.PUBLISHED) {
            return toResponse(publication);
        }
        publication.setStatus(PublicationStatus.PUBLISHED);
        publication.setPublishedAt(LocalDateTime.now(ZoneOffset.UTC));
        publication.setPublishedBy(publisherId);
        publicationRepository.save(publication);
        SubmissionStatus previous = submission.getStatus();
        submission.setStatus(SubmissionStatus.PUBLISHED);
        submissionRepository.save(submission);
        recordHistory(submission, previous, SubmissionStatus.PUBLISHED, publisherId,
                "Examination results published");
        eventPublisher.publishEvent(new ResultAuditEvent(publisherId, "PUBLISH",
                "PUBLICATION", publication.getId(), previous.name(),
                SubmissionStatus.PUBLISHED.name(), "Examination results published"));
        eventPublisher.publishEvent(new ResultWorkflowEvent(
                ResultWorkflowEvent.Type.PUBLISHED, submission.getId(), null,
                "Published results are available"));
        return toResponse(publication);
    }

    private ResultSubmission approvedSubmission(Long submissionId) {
        ResultSubmission submission = submissionRepository.findLockedById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Result submission not found"));
        if (submission.getStatus() != SubmissionStatus.APPROVED) {
            throw new BusinessRuleException("Only approved submissions can be scheduled or published");
        }
        return submission;
    }

    private PublicationSchedule scheduleBySubmission(Long submissionId) {
        return publicationRepository.findBySubmissionId(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Publication schedule not found"));
    }

    private void validateFuture(OffsetDateTime scheduledAt) {
        if (scheduledAt == null || !scheduledAt.isAfter(OffsetDateTime.now(ZoneOffset.UTC))) {
            throw new BusinessRuleException("Publication time must be in the future");
        }
    }

    private LocalDateTime toUtc(OffsetDateTime value) {
        return value.toInstant().atOffset(ZoneOffset.UTC).toLocalDateTime();
    }

    private void transition(ResultSubmission submission, SubmissionStatus next, Long actor, String comment) {
        SubmissionStatus previous = submission.getStatus();
        submission.setStatus(next);
        submissionRepository.save(submission);
        recordHistory(submission, previous, next, actor, comment);
    }

    private void recordHistory(ResultSubmission submission, SubmissionStatus previous,
                               SubmissionStatus next, Long actor, String comment) {
        ResultSubmissionHistory history = new ResultSubmissionHistory();
        history.setSubmission(submission);
        history.setPreviousStatus(previous);
        history.setNewStatus(next);
        history.setChangedBy(actor);
        history.setComment(comment);
        history.setChangedAt(LocalDateTime.now(ZoneOffset.UTC));
        historyRepository.save(history);
    }

    private ScheduleResponse toResponse(PublicationSchedule schedule) {
        return new ScheduleResponse(schedule.getId(), schedule.getSubmission().getId(),
                toOffset(schedule.getScheduledAt()), toOffset(schedule.getPublishedAt()),
                schedule.getPublishedBy(), schedule.getStatus(), schedule.getAdministrativeNote());
    }

    private OffsetDateTime toOffset(LocalDateTime value) {
        return value == null ? null : value.atOffset(ZoneOffset.UTC);
    }
}
