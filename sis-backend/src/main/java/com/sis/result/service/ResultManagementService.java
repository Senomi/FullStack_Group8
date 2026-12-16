package com.sis.result.service;

import com.sis.result.approval.entity.ResultApproval;
import com.sis.result.approval.repository.ResultApprovalRepository;
import com.sis.result.dto.SubmissionSummary;
import com.sis.result.dto.ValidationIssue;
import com.sis.result.dto.ValidationResponse;
import com.sis.result.publication.entity.PublicationSchedule;
import com.sis.result.publication.repository.PublicationScheduleRepository;
import com.sis.result.revision.entity.ResultRevision;
import com.sis.result.revision.repository.ResultRevisionRepository;
import com.sis.result.student.entity.ExaminationResult;
import com.sis.result.student.repository.ExaminationResultRepository;
import com.sis.result.submission.entity.ResultSubmission;
import com.sis.result.submission.enums.SubmissionStatus;
import com.sis.result.submission.repository.ResultSubmissionRepository;
import com.sis.result.upload.entity.ResultUpload;
import com.sis.result.upload.entity.ResultUploadRow;
import com.sis.result.upload.repository.ResultUploadRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class ResultManagementService {
    private static final String METADATA_PREFIX = "SUBJECT_ID=";
    private static final int TEMPLATE_DATA_ROWS = 500;

    private final ResultUploadRepository uploads;
    private final ResultSubmissionRepository submissions;
    private final ResultApprovalRepository approvals;
    private final PublicationScheduleRepository schedules;
    private final ExaminationResultRepository examinationResults;
    private final ResultRevisionRepository revisions;

    public ResultManagementService(ResultUploadRepository uploads,
                                   ResultSubmissionRepository submissions,
                                   ResultApprovalRepository approvals,
                                   PublicationScheduleRepository schedules,
                                   ExaminationResultRepository examinationResults,
                                   ResultRevisionRepository revisions) {
        this.uploads = uploads;
        this.submissions = submissions;
        this.approvals = approvals;
        this.schedules = schedules;
        this.examinationResults = examinationResults;
        this.revisions = revisions;
    }

    public byte[] template(Long subjectId, Long semesterId) {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Marks");
            String[] headers = {"Registration No", "Student Name", "Attendance Status",
                    "Continuous Assessment", "Final Exam", "Student ID"};

            CellStyle headerStyle = workbook.createCellStyle();
            Font bold = workbook.createFont();
            bold.setBold(true);
            headerStyle.setFont(bold);
            headerStyle.setLocked(true);

            Row header = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 22 * 256);
            }

            // Hidden, locked metadata row so the upload can be matched to its subject/semester.
            Row meta = sheet.createRow(1);
            meta.createCell(0).setCellValue(METADATA_PREFIX + subjectId + ";SEMESTER_ID=" + semesterId);
            meta.setZeroHeight(true);

            // Sheet protection locks every cell by default, so the data entry area must be
            // explicitly unlocked or lecturers cannot type marks into the template.
            CellStyle editable = workbook.createCellStyle();
            editable.setLocked(false);
            for (int r = 2; r < 2 + TEMPLATE_DATA_ROWS; r++) {
                Row row = sheet.createRow(r);
                for (int c = 0; c < headers.length; c++) row.createCell(c).setCellStyle(editable);
            }

            DataValidationHelper helper = sheet.getDataValidationHelper();
            DataValidation attendance = helper.createValidation(
                    helper.createExplicitListConstraint(new String[]{"PRESENT", "ABSENT", "MEDICAL"}),
                    new org.apache.poi.ss.util.CellRangeAddressList(2, 1 + TEMPLATE_DATA_ROWS, 2, 2));
            attendance.setShowErrorBox(true);
            sheet.addValidationData(attendance);

            sheet.createFreezePane(0, 1);
            sheet.protectSheet("sfis");
            workbook.write(out);
            return out.toByteArray();
        } catch (Exception ex) {
            throw new IllegalArgumentException("Could not generate Excel template", ex);
        }
    }

    public ResultUpload upload(Long subjectId, Long semesterId, Long lecturerId, MultipartFile file) {
        if (file == null || file.isEmpty()) throw new IllegalArgumentException("Excel file is required");
        String name = file.getOriginalFilename();
        if (name == null || !name.toLowerCase(Locale.ROOT).endsWith(".xlsx"))
            throw new IllegalArgumentException("Only .xlsx files are supported");
        if (file.getSize() > 10 * 1024 * 1024) throw new IllegalArgumentException("Excel file exceeds 10 MB");
        if (approvedOrPublishedExists(subjectId, semesterId))
            throw new IllegalArgumentException("Approved or published results cannot be uploaded again; use a revision");
        if (pendingExists(subjectId, semesterId))
            throw new IllegalArgumentException("Results for this subject and semester are already awaiting approval");

        ResultUpload upload = new ResultUpload(subjectId, semesterId, lecturerId, name);
        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            List<ResultUploadRow> rows = new ArrayList<>();
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                String hiddenMetadata = i == 1 ? readString(row, 0) : null;
                if (hiddenMetadata != null && hiddenMetadata.startsWith(METADATA_PREFIX)) {
                    String expected = METADATA_PREFIX + subjectId + ";SEMESTER_ID=" + semesterId;
                    if (!expected.equals(hiddenMetadata))
                        throw new IllegalArgumentException("This template was generated for a different subject or "
                                + "semester (" + hiddenMetadata + "); download the correct template");
                    continue;
                }
                if (isBlankRow(row)) continue;
                ResultUploadRow mapped = new ResultUploadRow();
                mapped.setRowNumber(i + 1);
                mapped.setRegistrationNo(readString(row, 0));
                mapped.setStudentName(readString(row, 1));
                mapped.setAttendanceStatus(readString(row, 2));
                mapped.setContinuousAssessment(readDecimal(row, 3));
                mapped.setFinalExam(readDecimal(row, 4));
                mapped.setStudentId(readLong(row, 5));
                mapped.setTotalMarks(null);
                rows.add(mapped);
            }
            upload.setRows(rows);
            return uploads.save(upload);
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalArgumentException("Could not read Excel file", ex);
        }
    }

    public ValidationResponse validate(String uploadId) {
        ResultUpload upload = uploads.findById(uploadId)
                .orElseThrow(() -> new IllegalArgumentException("Upload not found"));
        List<ValidationIssue> errors = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (ResultUploadRow row : upload.getRows()) {
            String registrationNo = row.getRegistrationNo();
            if (registrationNo == null || registrationNo.isBlank())
                errors.add(issue(row, "REGISTRATION_NO", "REGISTRATION_REQUIRED", "Registration number is required"));
            else if (!seen.add(registrationNo.trim().toUpperCase(Locale.ROOT)))
                errors.add(issue(row, "REGISTRATION_NO", "DUPLICATE_REGISTRATION", "Duplicate registration number"));

            // Published results are matched to students by ID, so a missing ID would hide the result.
            if (row.getStudentId() == null || row.getStudentId() <= 0)
                errors.add(issue(row, "STUDENT_ID", "STUDENT_ID_REQUIRED", "A valid numeric student ID is required"));

            String attendance = row.getAttendanceStatus() == null ? "" : row.getAttendanceStatus().trim().toUpperCase(Locale.ROOT);
            if (!List.of("PRESENT", "ABSENT", "MEDICAL").contains(attendance))
                errors.add(issue(row, "ATTENDANCE_STATUS", "INVALID_ATTENDANCE", "Attendance must be PRESENT, ABSENT or MEDICAL"));
            if ("PRESENT".equals(attendance)) {
                if (row.getContinuousAssessment() == null)
                    errors.add(issue(row, "CONTINUOUS_ASSESSMENT", "MARK_REQUIRED", "Continuous assessment is required"));
                else validateMark(errors, row, "CONTINUOUS_ASSESSMENT", row.getContinuousAssessment(), BigDecimal.valueOf(30));
                if (row.getFinalExam() == null)
                    errors.add(issue(row, "FINAL_EXAM", "MARK_REQUIRED", "Final exam mark is required"));
                else validateMark(errors, row, "FINAL_EXAM", row.getFinalExam(), BigDecimal.valueOf(70));
            } else if (row.getContinuousAssessment() != null || row.getFinalExam() != null)
                errors.add(issue(row, "MARKS", "MARKS_NOT_ALLOWED", "ABSENT and MEDICAL rows must have empty marks"));
        }

        if (errors.isEmpty()) {
            for (ResultUploadRow row : upload.getRows()) calculateRow(row);
            upload.setStatus(SubmissionStatus.VALIDATED);
        } else {
            upload.setStatus(SubmissionStatus.VALIDATION_FAILED);
        }
        uploads.save(upload);
        List<String> warnings = warningMessages(upload.getRows());
        return new ValidationResponse(errors.isEmpty(), errors, warnings, upload.getRows());
    }

    public ResultSubmission submit(String uploadId, Long lecturerId) {
        ResultUpload upload = uploads.findById(uploadId)
                .orElseThrow(() -> new IllegalArgumentException("Upload not found"));
        if (!Objects.equals(upload.getLecturerId(), lecturerId))
            throw new IllegalArgumentException("Only the assigned lecturer can submit this upload");
        if (upload.getStatus() != SubmissionStatus.VALIDATED)
            throw new IllegalArgumentException("Only a validated upload can be submitted");
        if (pendingExists(upload.getSubjectId(), upload.getSemesterId()))
            throw new IllegalArgumentException("Results for this subject and semester are already awaiting approval");
        if (approvedOrPublishedExists(upload.getSubjectId(), upload.getSemesterId()))
            throw new IllegalArgumentException("Results for this subject and semester are already approved or published");

        int version = (int) submissions.findBySubjectIdAndSemesterIdAndStatusIn(
                upload.getSubjectId(), upload.getSemesterId(),
                List.of(SubmissionStatus.REJECTED, SubmissionStatus.SUBMITTED, SubmissionStatus.APPROVED,
                        SubmissionStatus.SCHEDULED, SubmissionStatus.PUBLISHED)).size() + 1;
        ResultSubmission submission = new ResultSubmission();
        submission.setUploadId(uploadId);
        submission.setSubjectId(upload.getSubjectId());
        submission.setSemesterId(upload.getSemesterId());
        submission.setLecturerId(lecturerId);
        submission.setVersion(version);
        submission.setStatus(SubmissionStatus.SUBMITTED);
        submission.setRows(new ArrayList<>(upload.getRows()));
        upload.setStatus(SubmissionStatus.SUBMITTED);
        uploads.save(upload);
        return submissions.save(submission);
    }

    public ResultSubmission resubmit(String submissionId, Long lecturerId) {
        ResultSubmission old = submissions.findById(submissionId)
                .orElseThrow(() -> new IllegalArgumentException("Submission not found"));
        if (!Objects.equals(old.getLecturerId(), lecturerId))
            throw new IllegalArgumentException("Only the lecturer who owns the submission can resubmit");
        if (old.getStatus() != SubmissionStatus.REJECTED)
            throw new IllegalArgumentException("Only rejected submissions can be resubmitted");
        int latestVersion = submissions.findBySubjectIdAndSemesterIdAndStatusIn(old.getSubjectId(), old.getSemesterId(),
                        List.of(SubmissionStatus.values())).stream()
                .mapToInt(ResultSubmission::getVersion).max().orElse(old.getVersion());
        if (latestVersion > old.getVersion())
            throw new IllegalArgumentException("A newer version (v" + latestVersion + ") already exists; "
                    + "only the latest rejected submission can be resubmitted");
        ResultSubmission resubmission = new ResultSubmission();
        resubmission.setUploadId(old.getUploadId());
        resubmission.setSubjectId(old.getSubjectId());
        resubmission.setSemesterId(old.getSemesterId());
        resubmission.setLecturerId(old.getLecturerId());
        resubmission.setVersion(old.getVersion() + 1);
        resubmission.setStatus(SubmissionStatus.SUBMITTED);
        resubmission.setRows(new ArrayList<>(old.getRows()));
        return submissions.save(resubmission);
    }

    public ResultSubmission approve(String submissionId, Long adminId, String note) {
        ResultSubmission submission = requireSubmission(submissionId);
        if (submission.getStatus() != SubmissionStatus.SUBMITTED)
            throw new IllegalArgumentException("Only submissions awaiting approval can be approved (current status: "
                    + submission.getStatus() + ")");
        if (Objects.equals(submission.getLecturerId(), adminId))
            throw new IllegalArgumentException("A lecturer cannot approve their own submission");
        submission.setStatus(SubmissionStatus.APPROVED);
        ResultApproval approval = new ResultApproval();
        approval.setSubmissionId(submissionId);
        approval.setAdminId(adminId);
        approval.setDecision("APPROVED");
        approval.setNote(note);
        approvals.save(approval);
        return submissions.save(submission);
    }

    public ResultSubmission reject(String submissionId, Long adminId, String reason) {
        if (reason == null || reason.isBlank()) throw new IllegalArgumentException("A rejection reason is required");
        ResultSubmission submission = requireSubmission(submissionId);
        if (submission.getStatus() != SubmissionStatus.SUBMITTED)
            throw new IllegalArgumentException("Only submissions awaiting approval can be rejected (current status: "
                    + submission.getStatus() + ")");
        submission.setStatus(SubmissionStatus.REJECTED);
        submission.setRejectionReason(reason);
        ResultApproval approval = new ResultApproval();
        approval.setSubmissionId(submissionId);
        approval.setAdminId(adminId);
        approval.setDecision("REJECTED");
        approval.setNote(reason);
        approvals.save(approval);
        return submissions.save(submission);
    }

    public PublicationSchedule schedule(String submissionId, LocalDateTime publishAt) {
        if (publishAt == null || !publishAt.isAfter(LocalDateTime.now()))
            throw new IllegalArgumentException("Publication time must be in the future");
        ResultSubmission submission = requireSubmission(submissionId);
        if (submission.getStatus() != SubmissionStatus.APPROVED)
            throw new IllegalArgumentException("Only approved submissions can be scheduled");
        submission.setStatus(SubmissionStatus.SCHEDULED);
        submissions.save(submission);
        PublicationSchedule schedule = new PublicationSchedule();
        schedule.setSubmissionId(submissionId);
        schedule.setPublishAt(publishAt);
        return schedules.save(schedule);
    }

    public PublicationSchedule reschedule(String submissionId, LocalDateTime publishAt) {
        if (publishAt == null || !publishAt.isAfter(LocalDateTime.now()))
            throw new IllegalArgumentException("Publication time must be in the future");
        PublicationSchedule schedule = schedules.findBySubmissionId(submissionId).stream()
                .filter(s -> "SCHEDULED".equals(s.getStatus())).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Scheduled publication not found"));
        schedule.setPublishAt(publishAt);
        return schedules.save(schedule);
    }

    public void cancelSchedule(String submissionId) {
        PublicationSchedule schedule = schedules.findBySubmissionId(submissionId).stream()
                .filter(s -> "SCHEDULED".equals(s.getStatus())).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Scheduled publication not found"));
        schedule.setStatus("CANCELLED");
        schedules.save(schedule);
        ResultSubmission submission = requireSubmission(submissionId);
        submission.setStatus(SubmissionStatus.APPROVED);
        submissions.save(submission);
    }

    public ResultSubmission publish(String submissionId) {
        ResultSubmission submission = requireSubmission(submissionId);
        if (submission.getStatus() != SubmissionStatus.APPROVED &&
                submission.getStatus() != SubmissionStatus.SCHEDULED)
            throw new IllegalArgumentException("Only approved or scheduled submissions can be published");
        publishSubmission(submission, LocalDateTime.now());
        schedules.findBySubmissionId(submissionId).forEach(schedule -> {
            if ("SCHEDULED".equals(schedule.getStatus())) {
                schedule.setStatus("DONE");
                schedules.save(schedule);
            }
        });
        return submissions.save(submission);
    }

    public void publishDueSchedules() {
        for (PublicationSchedule schedule : schedules.findByStatusAndPublishAtLessThanEqual("SCHEDULED", LocalDateTime.now())) {
            submissions.findById(schedule.getSubmissionId()).ifPresent(submission -> {
                publishSubmission(submission, LocalDateTime.now());
                submissions.save(submission);
                schedule.setStatus("DONE");
                schedules.save(schedule);
            });
        }
    }

    public ResultRevision revise(String submissionId, String resultId, BigDecimal newMarks, String reason, Long revisedBy) {
        if (reason == null || reason.isBlank()) throw new IllegalArgumentException("Revision reason is required");
        ExaminationResult result = examinationResults.findById(resultId)
                .orElseThrow(() -> new IllegalArgumentException("Published result not found"));
        if (!Objects.equals(submissionId, result.getSubmissionId()))
            throw new IllegalArgumentException("Result does not belong to this submission");
        if (newMarks == null || newMarks.compareTo(BigDecimal.ZERO) < 0 || newMarks.compareTo(BigDecimal.valueOf(100)) > 0)
            throw new IllegalArgumentException("Revised mark must be between 0 and 100");

        ResultRevision revision = new ResultRevision();
        revision.setResultId(resultId);
        revision.setRegistrationNo(result.getRegistrationNo());
        revision.setOldMarks(result.getTotalMarks());
        revision.setOldGrade(result.getGrade());
        revision.setNewMarks(newMarks.setScale(0, RoundingMode.HALF_UP));
        revision.setNewGrade(gradeFor(revision.getNewMarks()).grade());
        revision.setReason(reason);
        revision.setRevisedBy(revisedBy);
        result.setTotalMarks(revision.getNewMarks());
        result.setGrade(revision.getNewGrade());
        GradePoint gp = gradeFor(revision.getNewMarks());
        result.setGradePoint(gp.point());
        examinationResults.save(result);
        return revisions.save(revision);
    }

    public List<ResultSubmission> mySubmissions(Long lecturerId) { return submissions.findByLecturerId(lecturerId); }
    public List<ResultSubmission> pending() { return submissions.findByStatus(SubmissionStatus.SUBMITTED); }
    public List<ResultSubmission> approved() { return submissions.findByStatus(SubmissionStatus.APPROVED); }
    public List<PublicationSchedule> schedules() { return schedules.findByStatus("SCHEDULED"); }
    public List<ResultRevision> revisions(String submissionId) {
        List<String> resultIds = examinationResults.findBySubmissionId(submissionId).stream()
                .map(ExaminationResult::getId).toList();
        return resultIds.stream().flatMap(id -> revisions.findByResultId(id).stream()).toList();
    }
    public List<ExaminationResult> studentResults(Long studentId, Long semesterId) {
        return semesterId == null ? examinationResults.findByStudentId(studentId)
                : examinationResults.findByStudentIdAndSemesterId(studentId, semesterId);
    }
    public ResultUpload upload(String uploadId) {
        return uploads.findById(uploadId).orElseThrow(() -> new IllegalArgumentException("Upload not found"));
    }
    public void discard(String uploadId) {
        ResultUpload upload = upload(uploadId);
        if (upload.getStatus() == SubmissionStatus.SUBMITTED ||
                upload.getStatus() == SubmissionStatus.APPROVED ||
                upload.getStatus() == SubmissionStatus.SCHEDULED ||
                upload.getStatus() == SubmissionStatus.PUBLISHED)
            throw new IllegalArgumentException("Submitted uploads cannot be discarded");
        uploads.delete(upload);
    }
    public ResultSubmission submission(String submissionId) {
        return requireSubmission(submissionId);
    }

    public SubmissionSummary summary(String submissionId) {
        ResultSubmission submission = requireSubmission(submissionId);
        List<ResultUploadRow> rows = submission.getRows();
        long students = rows.size();
        long passed = rows.stream().filter(r -> r.getGrade() != null && !"E".equals(r.getGrade())
                && !"AB".equals(r.getGrade()) && !"MC".equals(r.getGrade())).count();
        double mean = rows.stream().filter(r -> r.getTotalMarks() != null)
                .mapToDouble(r -> r.getTotalMarks().doubleValue()).average().orElse(0);
        Map<String, Long> spread = new LinkedHashMap<>();
        rows.forEach(r -> spread.merge(r.getGrade() == null ? "UNKNOWN" : r.getGrade(), 1L, Long::sum));
        BigDecimal passRate = students == 0 ? BigDecimal.ZERO
                : BigDecimal.valueOf(passed * 100.0 / students).setScale(2, RoundingMode.HALF_UP);
        return new SubmissionSummary(students, passRate, BigDecimal.valueOf(mean).setScale(2, RoundingMode.HALF_UP), spread);
    }

    private void publishSubmission(ResultSubmission submission, LocalDateTime publishedAt) {
        if (examinationResults.findBySubmissionId(submission.getId()).isEmpty()) {
            for (ResultUploadRow row : submission.getRows()) {
                ExaminationResult result = new ExaminationResult();
                result.setSubmissionId(submission.getId());
                result.setRegistrationNo(row.getRegistrationNo());
                result.setStudentId(row.getStudentId());
                result.setSubjectId(submission.getSubjectId());
                result.setSemesterId(submission.getSemesterId());
                result.setAttendanceStatus(row.getAttendanceStatus());
                result.setContinuousAssessment(row.getContinuousAssessment());
                result.setFinalExam(row.getFinalExam());
                result.setTotalMarks(row.getTotalMarks());
                result.setGrade(row.getGrade());
                result.setGradePoint(row.getGradePoint());
                result.setPublishedAt(publishedAt);
                examinationResults.save(result);
            }
        } else {
            for (ExaminationResult result : examinationResults.findBySubmissionId(submission.getId()))
                result.setPublishedAt(publishedAt);
            examinationResults.saveAll(examinationResults.findBySubmissionId(submission.getId()));
        }
        submission.setStatus(SubmissionStatus.PUBLISHED);
    }

    private boolean approvedOrPublishedExists(Long subjectId, Long semesterId) {
        return !submissions.findBySubjectIdAndSemesterIdAndStatusIn(subjectId, semesterId,
                List.of(SubmissionStatus.APPROVED, SubmissionStatus.SCHEDULED, SubmissionStatus.PUBLISHED)).isEmpty();
    }

    private boolean pendingExists(Long subjectId, Long semesterId) {
        return !submissions.findBySubjectIdAndSemesterIdAndStatusIn(subjectId, semesterId,
                List.of(SubmissionStatus.SUBMITTED)).isEmpty();
    }

    private ResultSubmission requireSubmission(String id) {
        return submissions.findById(id).orElseThrow(() -> new IllegalArgumentException("Submission not found"));
    }

    private ValidationIssue issue(ResultUploadRow row, String column, String code, String message) {
        return new ValidationIssue(row.getRowNumber(), column, code, message);
    }

    private void validateMark(List<ValidationIssue> errors, ResultUploadRow row, String column,
                              BigDecimal mark, BigDecimal max) {
        if (mark.scale() > 2)
            errors.add(issue(row, column, "TOO_MANY_DECIMALS", "Marks may have at most two decimal places"));
        if (mark.compareTo(BigDecimal.ZERO) < 0)
            errors.add(issue(row, column, "NEGATIVE_MARK", "Mark cannot be negative"));
        if (mark.compareTo(max) > 0)
            errors.add(issue(row, column, "MARK_OUT_OF_RANGE", "Mark exceeds " + max));
    }

    private void calculateRow(ResultUploadRow row) {
        String attendance = row.getAttendanceStatus().trim().toUpperCase(Locale.ROOT);
        switch (attendance) {
            case "ABSENT" -> row.setGrade("AB");
            case "MEDICAL" -> row.setGrade("MC");
            default -> {
                BigDecimal total = row.getContinuousAssessment().add(row.getFinalExam())
                        .setScale(0, RoundingMode.HALF_UP);
                row.setTotalMarks(total);
                GradePoint gp = gradeFor(total);
                row.setGrade(gp.grade());
                row.setGradePoint(gp.point());
            }
        }
    }

    private List<String> warningMessages(List<ResultUploadRow> rows) {
        List<String> warnings = new ArrayList<>();
        long counted = rows.stream().filter(r -> r.getTotalMarks() != null).count();
        long passed = rows.stream().filter(r -> r.getTotalMarks() != null
                && r.getTotalMarks().compareTo(BigDecimal.valueOf(30)) >= 0).count();
        if (counted > 0 && passed * 100.0 / counted > 95)
            warnings.add("Unusually high pass rate");
        return warnings;
    }

    private static GradePoint gradeFor(BigDecimal marks) {
        int m = marks.setScale(0, RoundingMode.HALF_UP).intValue();
        if (m >= 85) return new GradePoint("A+", BigDecimal.valueOf(4.0));
        // Must match the university scheme in analytics DefaultGradingScheme.
        if (m >= 75) return new GradePoint("A", BigDecimal.valueOf(4.0));
        if (m >= 70) return new GradePoint("A-", BigDecimal.valueOf(3.7));
        if (m >= 65) return new GradePoint("B+", BigDecimal.valueOf(3.3));
        if (m >= 60) return new GradePoint("B", BigDecimal.valueOf(3.0));
        if (m >= 55) return new GradePoint("B-", BigDecimal.valueOf(2.7));
        if (m >= 50) return new GradePoint("C+", BigDecimal.valueOf(2.3));
        if (m >= 45) return new GradePoint("C", BigDecimal.valueOf(2.0));
        if (m >= 40) return new GradePoint("C-", BigDecimal.valueOf(1.7));
        if (m >= 35) return new GradePoint("D+", BigDecimal.valueOf(1.3));
        if (m >= 30) return new GradePoint("D", BigDecimal.valueOf(1.0));
        return new GradePoint("E", BigDecimal.ZERO);
    }

    private record GradePoint(String grade, BigDecimal point) {}

    private static String readString(Row row, int index) {
        Cell cell = row.getCell(index);
        if (cell == null) return null;
        if (cell.getCellType() == CellType.STRING) return cell.getStringCellValue().trim();
        if (cell.getCellType() == CellType.NUMERIC) return String.valueOf((long) cell.getNumericCellValue());
        return null;
    }

    private static BigDecimal readDecimal(Row row, int index) {
        Cell cell = row.getCell(index);
        if (cell == null) return null;
        if (cell.getCellType() == CellType.NUMERIC)
            return BigDecimal.valueOf(cell.getNumericCellValue()).stripTrailingZeros();
        if (cell.getCellType() == CellType.STRING && !cell.getStringCellValue().isBlank())
            try { return new BigDecimal(cell.getStringCellValue().trim()).stripTrailingZeros(); }
            catch (NumberFormatException ex) { return null; }
        return null;
    }

    private static Long readLong(Row row, int index) {
        Cell cell = row.getCell(index);
        if (cell == null) return null;
        if (cell.getCellType() == CellType.NUMERIC)
            return (long) cell.getNumericCellValue();
        if (cell.getCellType() == CellType.STRING) {
            try {
                return Long.valueOf(cell.getStringCellValue().trim());
            } catch (NumberFormatException ex) {
                return null;
            }
        }
        return null;
    }

    private static boolean isBlankRow(Row row) {
        for (int i = 0; i <= 5; i++) {
            Cell cell = row.getCell(i);
            if (cell != null && cell.getCellType() != CellType.BLANK) return false;
        }
        return true;
    }

}
