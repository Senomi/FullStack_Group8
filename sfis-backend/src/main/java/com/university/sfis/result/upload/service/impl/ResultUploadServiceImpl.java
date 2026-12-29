package com.university.sfis.result.upload.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.university.sfis.common.service.FileStorageService;
import com.university.sfis.exception.BadRequestException;
import com.university.sfis.exception.BusinessRuleException;
import com.university.sfis.exception.ResourceNotFoundException;
import com.university.sfis.result.event.ResultAuditEvent;
import com.university.sfis.result.grading.GradeCalculator;
import com.university.sfis.result.integration.GradeResult;
import com.university.sfis.result.integration.ResultReferenceData;
import com.university.sfis.result.integration.ResultStudentReference;
import com.university.sfis.result.student.repository.ExaminationResultRepository;
import com.university.sfis.result.submission.enums.SubmissionStatus;
import com.university.sfis.result.upload.dto.PreviewRow;
import com.university.sfis.result.upload.dto.RowError;
import com.university.sfis.result.upload.dto.UploadResponse;
import com.university.sfis.result.upload.dto.ValidationResult;
import com.university.sfis.result.upload.entity.ResultUpload;
import com.university.sfis.result.upload.entity.ResultUploadRow;
import com.university.sfis.result.upload.entity.UploadStatus;
import com.university.sfis.result.upload.entity.ValidationStatus;
import com.university.sfis.result.upload.excel.ExcelResultReader;
import com.university.sfis.result.upload.excel.ExcelRowMapper;
import com.university.sfis.result.upload.repository.ResultUploadRepository;
import com.university.sfis.result.upload.repository.ResultUploadRowRepository;
import com.university.sfis.result.upload.service.ResultUploadService;
import com.university.sfis.result.upload.validation.DuplicateEntryValidator;
import com.university.sfis.result.upload.validation.MarksValidator;
import com.university.sfis.result.upload.validation.RegistrationNumberValidator;
import com.university.sfis.security.CurrentUser;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@RequiredArgsConstructor
@Service
public class ResultUploadServiceImpl implements ResultUploadService {

    private static final Set<SubmissionStatus> ACTIVE_SUBMISSION_STATUSES = Set.of(
            SubmissionStatus.PENDING, SubmissionStatus.APPROVED,
            SubmissionStatus.SCHEDULED, SubmissionStatus.PUBLISHED);

    private final ResultUploadRepository uploadRepository;
    private final ResultUploadRowRepository rowRepository;
    private final ExaminationResultRepository examinationResultRepository;
    private final ExcelResultReader excelResultReader;
    private final FileStorageService fileStorageService;
    private final DuplicateEntryValidator duplicateEntryValidator;
    private final RegistrationNumberValidator registrationNumberValidator;
    private final MarksValidator marksValidator;
    private final GradeCalculator gradeCalculator;
    private final ObjectProvider<ResultReferenceData> referenceDataProvider;
    private final ApplicationEventPublisher eventPublisher;

    @Value("${spring.servlet.multipart.max-file-size:10MB}")
    private org.springframework.util.unit.DataSize maximumFileSize;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    @Transactional
    public UploadResponse upload(MultipartFile file, Long courseId, Long semesterId,
                                 String academicYear, String examinationType) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Uploaded file is empty");
        }
        if (file.getSize() > maximumFileSize.toBytes()) {
            throw new BadRequestException("Uploaded file exceeds the configured size limit");
        }
        if (courseId == null || courseId <= 0 || semesterId == null || semesterId <= 0
                || academicYear == null || academicYear.isBlank()
                || examinationType == null || examinationType.isBlank()) {
            throw new BadRequestException("Course, semester, academic year and examination type are required");
        }

        ResultReferenceData referenceData = requireReferenceData();
        referenceData.verifyLecturerCanSubmit(
                CurrentUser.id(), courseId, semesterId, academicYear.trim(), examinationType.trim());
        List<ExcelResultReader.ParsedResultRow> parsedRows = excelResultReader.read(file);
        String storagePath = fileStorageService.store(file, "results");
        ResultUpload upload = new ResultUpload();
        upload.setLecturerUserId(CurrentUser.id());
        upload.setCourseId(courseId);
        upload.setSemesterId(semesterId);
        upload.setAcademicYear(academicYear.trim());
        upload.setExaminationType(examinationType.trim());
        upload.setOriginalFilename(file.getOriginalFilename() == null
                ? "result-upload" : file.getOriginalFilename());
        upload.setStoragePath(storagePath);
        upload.setTotalRows(parsedRows.size());
        upload.setStatus(UploadStatus.DRAFT);
        uploadRepository.save(upload);

        List<ResultUploadRow> rows = parsedRows.stream()
                .map(parsed -> ExcelRowMapper.toEntity(parsed, upload))
                .toList();
        rowRepository.saveAll(rows);
        eventPublisher.publishEvent(new ResultAuditEvent(CurrentUser.id(), "UPLOAD",
                "RESULT_UPLOAD", upload.getId(), null, UploadStatus.DRAFT.name(),
                "Result workbook uploaded"));
        return response(upload);
    }

    @Override
    @Transactional
    public ValidationResult validate(Long uploadId) {
        ResultUpload upload = ownedUpload(uploadId);
        if (upload.getStatus() == UploadStatus.SUBMITTED || upload.getStatus() == UploadStatus.CANCELLED) {
            throw new BusinessRuleException("This upload can no longer be validated");
        }
        UploadStatus previousStatus = upload.getStatus();

        ResultReferenceData referenceData = requireReferenceData();
        List<ResultUploadRow> rows = rowRepository.findAllByUploadIdOrderByExcelRowNumber(uploadId);
        Set<String> duplicates = duplicateEntryValidator.findDuplicates(
                rows.stream().map(ResultUploadRow::getRegistrationNumber).toList());
        List<RowError> errors = new ArrayList<>();
        int validCount = 0;
        int invalidCount = 0;

        for (ResultUploadRow row : rows) {
            List<String> messages = new ArrayList<>();
            String registrationNumber = row.getRegistrationNumber() == null
                    ? "" : row.getRegistrationNumber().trim();
            row.setRegistrationNumber(registrationNumber);

            if (!registrationNumberValidator.isValid(registrationNumber)) {
                messages.add("Registration number is missing or malformed");
                errors.add(rowError(row, "Registration number is missing or malformed"));
            }
            String marksError = row.getMarksError() == null
                    ? marksValidator.validate(row.getMarks()) : row.getMarksError();
            if (marksError != null) {
                messages.add(marksError);
                errors.add(rowError(row, marksError));
            }
            if (duplicates.contains(registrationNumber.toUpperCase(java.util.Locale.ROOT))) {
                String duplicateMessage = "Registration number appears more than once in this upload";
                messages.add(duplicateMessage);
                errors.add(rowError(row, duplicateMessage));
            }
            if (messages.isEmpty()
                    && examinationResultRepository
                    .existsByRegistrationNumberAndCourseIdAndSemesterIdAndAcademicYearAndExaminationTypeAndSubmission_StatusIn(
                            registrationNumber, upload.getCourseId(), upload.getSemesterId(),
                            upload.getAcademicYear(), upload.getExaminationType(),
                            ACTIVE_SUBMISSION_STATUSES)) {
                String duplicateMessage = "A result already exists for this examination context";
                messages.add(duplicateMessage);
                errors.add(rowError(row, duplicateMessage));
            }

            if (messages.isEmpty()) {
                var student = referenceData.findEligibleStudent(
                        upload.getCourseId(), upload.getSemesterId(), upload.getAcademicYear(),
                        upload.getExaminationType(), registrationNumber);
                if (student.isEmpty()) {
                    String studentMessage = "Student is not active or registered for this course and examination";
                    messages.add(studentMessage);
                    errors.add(rowError(row, studentMessage));
                } else {
                    ResultStudentReference studentReference = student.get();
                    if (studentReference.studentId() == null
                            || !registrationNumber.equalsIgnoreCase(
                                    studentReference.registrationNumber())) {
                        throw new BusinessRuleException(
                                "Student validation returned inconsistent identity data");
                    }
                    GradeResult grade = gradeCalculator.calculate(
                            upload.getCourseId(), upload.getAcademicYear(), row.getMarks());
                    row.setStudentId(studentReference.studentId());
                    row.setStudentName(studentReference.fullName());
                    row.setGrade(grade.grade());
                    row.setGradePoint(grade.gradePoint());
                    row.setGradeScaleId(grade.scaleId());
                    row.setValidationStatus(ValidationStatus.VALID);
                    row.setValidationMessages(null);
                    validCount++;
                }
            }

            if (!messages.isEmpty()) {
                row.setStudentId(null);
                row.setStudentName(null);
                row.setGrade(null);
                row.setGradePoint(null);
                row.setValidationStatus(ValidationStatus.INVALID);
                row.setValidationMessages(serialize(messages));
                invalidCount++;
            }
        }

        upload.setStatus(UploadStatus.VALIDATED);
        upload.setValidRows(validCount);
        upload.setInvalidRows(invalidCount);
        uploadRepository.save(upload);
        rowRepository.saveAll(rows);
        eventPublisher.publishEvent(new ResultAuditEvent(CurrentUser.id(), "VALIDATE",
                "RESULT_UPLOAD", upload.getId(), previousStatus.name(), upload.getStatus().name(),
                "Result workbook validation completed"));
        return result(upload, rows);
    }

    @Override
    @Transactional(readOnly = true)
    public ValidationResult getPreview(Long uploadId) {
        ResultUpload upload = ownedUpload(uploadId);
        return result(upload, rowRepository.findAllByUploadIdOrderByExcelRowNumber(uploadId));
    }

    @Override
    @Transactional(readOnly = true)
    public ValidationResult getErrors(Long uploadId) {
        ValidationResult result = getPreview(uploadId);
        return new ValidationResult(
                result.uploadId(), result.totalRows(), result.validRows(), result.invalidRows(),
                result.duplicateRows(), result.submissionAllowed(), result.rows(), result.errors());
    }

    @Override
    @Transactional
    public void cancel(Long uploadId) {
        ResultUpload upload = ownedUpload(uploadId);
        if (upload.getStatus() == UploadStatus.SUBMITTED
                || upload.getStatus() == UploadStatus.CANCELLED) {
            throw new BusinessRuleException("Submitted or cancelled uploads cannot be cancelled");
        }
        UploadStatus previousStatus = upload.getStatus();
        rowRepository.deleteAllByUploadId(uploadId);
        upload.setStatus(UploadStatus.CANCELLED);
        upload.setTotalRows(0);
        upload.setValidRows(0);
        upload.setInvalidRows(0);
        fileStorageService.delete(upload.getStoragePath());
        uploadRepository.save(upload);
        eventPublisher.publishEvent(new ResultAuditEvent(CurrentUser.id(), "CANCEL_UPLOAD",
                "RESULT_UPLOAD", upload.getId(), previousStatus.name(), UploadStatus.CANCELLED.name(),
                "Unsubmitted result upload cancelled"));
    }

    private ResultUpload ownedUpload(Long uploadId) {
        return uploadRepository.findByIdAndLecturerUserId(uploadId, CurrentUser.id())
                .orElseThrow(() -> new ResourceNotFoundException("Result upload not found"));
    }

    private ResultReferenceData requireReferenceData() {
        ResultReferenceData referenceData = referenceDataProvider.getIfAvailable();
        if (referenceData == null) {
            throw new BusinessRuleException(
                    "Student and course validation integration is not configured");
        }
        return referenceData;
    }

    private RowError rowError(ResultUploadRow row, String message) {
        return new RowError(row.getExcelRowNumber(), row.getRegistrationNumber(),
                RowError.Severity.ERROR, message);
    }

    private String serialize(List<String> messages) {
        try {
            return objectMapper.writeValueAsString(messages);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not serialize result validation messages", ex);
        }
    }

    private List<String> deserialize(String messages) {
        if (messages == null || messages.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(messages, new TypeReference<>() { });
        } catch (IOException ex) {
            throw new IllegalStateException("Could not read stored result validation messages", ex);
        }
    }

    private ValidationResult result(ResultUpload upload, List<ResultUploadRow> rows) {
        List<RowError> errors = new ArrayList<>();
        List<PreviewRow> previews = new ArrayList<>();
        int duplicateCount = 0;
        for (ResultUploadRow row : rows) {
            List<String> messages = deserialize(row.getValidationMessages());
            previews.add(new PreviewRow(row.getExcelRowNumber(), row.getRegistrationNumber(),
                    row.getStudentName(), row.getMarks(), row.getGrade(), row.getGradePoint(),
                    row.getValidationStatus(), messages));
            if (messages.stream().anyMatch(message -> message.toLowerCase().contains("duplicate"))) {
                duplicateCount++;
            }
            messages.forEach(message -> errors.add(rowError(row, message)));
        }
        boolean allowed = upload.getStatus() == UploadStatus.VALIDATED
                && upload.getValidRows() > 0 && upload.getInvalidRows() == 0;
        return new ValidationResult(upload.getId(), upload.getTotalRows(), upload.getValidRows(),
                upload.getInvalidRows(), duplicateCount, allowed, previews, errors);
    }

    private UploadResponse response(ResultUpload upload) {
        return new UploadResponse(upload.getId(), upload.getStatus(), upload.getTotalRows(),
                upload.getValidRows(), upload.getInvalidRows());
    }
}
