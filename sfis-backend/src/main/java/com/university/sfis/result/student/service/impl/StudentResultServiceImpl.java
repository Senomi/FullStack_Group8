package com.university.sfis.result.student.service.impl;

import com.university.sfis.common.dto.PageResponse;
import com.university.sfis.exception.BusinessRuleException;
import com.university.sfis.exception.ResourceNotFoundException;
import com.university.sfis.result.integration.ResultReferenceData;
import com.university.sfis.result.publication.repository.PublicationScheduleRepository;
import com.university.sfis.result.student.dto.StudentResultResponse;
import com.university.sfis.result.student.entity.ExaminationResult;
import com.university.sfis.result.student.repository.ExaminationResultRepository;
import com.university.sfis.result.student.service.StudentResultService;
import com.university.sfis.result.submission.enums.SubmissionStatus;
import com.university.sfis.security.CurrentUser;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudentResultServiceImpl implements StudentResultService {

    private final ExaminationResultRepository resultRepository;
    private final PublicationScheduleRepository publicationRepository;
    private final ObjectProvider<ResultReferenceData> referenceDataProvider;

    public StudentResultServiceImpl(ExaminationResultRepository resultRepository,
                                    PublicationScheduleRepository publicationRepository,
                                    ObjectProvider<ResultReferenceData> referenceDataProvider) {
        this.resultRepository = resultRepository;
        this.publicationRepository = publicationRepository;
        this.referenceDataProvider = referenceDataProvider;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<StudentResultResponse> myResults(
            Long semesterId, Long courseId, String academicYear,
            String examinationType, Pageable pageable) {
        Long studentId = currentStudentId();
        return PageResponse.from(resultRepository.searchPublished(
                        studentId, SubmissionStatus.PUBLISHED, semesterId, courseId,
                        blankToNull(academicYear), blankToNull(examinationType), pageable)
                .map(this::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<StudentResultResponse> semesterResults(Long semesterId, Pageable pageable) {
        if (semesterId == null || semesterId <= 0) {
            throw new BusinessRuleException("A valid semester ID is required");
        }
        Long studentId = currentStudentId();
        return PageResponse.from(resultRepository.searchPublished(
                        studentId, SubmissionStatus.PUBLISHED, semesterId, null, null, null, pageable)
                .map(this::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResultResponse result(Long resultId) {
        Long studentId = currentStudentId();
        ExaminationResult result = resultRepository
                .findByIdAndStudentIdAndSubmission_Status(
                        resultId, studentId, SubmissionStatus.PUBLISHED)
                .orElseThrow(() -> new ResourceNotFoundException("Published result not found"));
        return toResponse(result);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> academicYears() {
        return resultRepository.findPublishedAcademicYears(
                currentStudentId(), SubmissionStatus.PUBLISHED);
    }

    private Long currentStudentId() {
        ResultReferenceData referenceData = referenceDataProvider.getIfAvailable();
        if (referenceData == null) {
            throw new BusinessRuleException("Student identity integration is not configured");
        }
        Long id = referenceData.findStudentIdForUser(CurrentUser.id());
        if (id == null) {
            throw new ResourceNotFoundException("Student profile not found");
        }
        return id;
    }

    private StudentResultResponse toResponse(ExaminationResult result) {
        LocalDateTime publicationTime = publicationRepository.findBySubmissionId(
                        result.getSubmission().getId())
                .map(schedule -> schedule.getPublishedAt()).orElse(null);
        return new StudentResultResponse(result.getId(), result.getCourseId(), result.getSemesterId(),
                result.getAcademicYear(), result.getExaminationType(), result.getMarks(),
                result.getGrade(), result.getGradePoint(), toOffset(publicationTime));
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private OffsetDateTime toOffset(LocalDateTime value) {
        return value == null ? null : value.atOffset(ZoneOffset.UTC);
    }
}
