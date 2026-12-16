package com.sis.result.service;

import com.sis.result.approval.repository.ResultApprovalRepository;
import com.sis.result.dto.ValidationResponse;
import com.sis.result.publication.repository.PublicationScheduleRepository;
import com.sis.result.revision.repository.ResultRevisionRepository;
import com.sis.result.student.repository.ExaminationResultRepository;
import com.sis.result.submission.entity.ResultSubmission;
import com.sis.result.submission.enums.SubmissionStatus;
import com.sis.result.submission.repository.ResultSubmissionRepository;
import com.sis.result.upload.entity.ResultUpload;
import com.sis.result.upload.entity.ResultUploadRow;
import com.sis.result.upload.repository.ResultUploadRepository;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ResultManagementServiceTest {

    private ResultUploadRepository uploads;
    private ResultSubmissionRepository submissions;
    private ResultManagementService service;

    @BeforeEach
    void setUp() {
        uploads = mock(ResultUploadRepository.class);
        submissions = mock(ResultSubmissionRepository.class);
        service = new ResultManagementService(uploads, submissions, mock(ResultApprovalRepository.class),
                mock(PublicationScheduleRepository.class), mock(ExaminationResultRepository.class),
                mock(ResultRevisionRepository.class));
        when(uploads.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(submissions.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(submissions.findBySubjectIdAndSemesterIdAndStatusIn(any(), any(), anyList())).thenReturn(List.of());
    }

    @Test
    void templateDataCellsAreEditableWhileHeaderStaysLocked() throws Exception {
        try (Workbook wb = new XSSFWorkbook(new ByteArrayInputStream(service.template(10L, 1L)))) {
            Sheet sheet = wb.getSheetAt(0);
            assertThat(sheet.getProtect()).isTrue();
            assertThat(sheet.getRow(0).getCell(0).getCellStyle().getLocked()).isTrue();
            assertThat(sheet.getRow(1).getZeroHeight()).isTrue();
            assertThat(sheet.getRow(2).getCell(0).getCellStyle().getLocked()).isFalse();
            assertThat(sheet.getRow(2).getCell(4).getCellStyle().getLocked()).isFalse();
        }
    }

    @Test
    void filledTemplateUploadsAndSkipsBlankRows() throws Exception {
        byte[] filled;
        try (Workbook wb = new XSSFWorkbook(new ByteArrayInputStream(service.template(10L, 1L)));
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Row row = wb.getSheetAt(0).getRow(2);
            row.getCell(0).setCellValue("EG/2021/001");
            row.getCell(2).setCellValue("PRESENT");
            row.getCell(3).setCellValue(20);
            row.getCell(4).setCellValue(50);
            row.getCell(5).setCellValue(7);
            wb.write(out);
            filled = out.toByteArray();
        }
        ResultUpload upload = service.upload(10L, 1L, 1L, xlsx(filled));
        assertThat(upload.getRows()).hasSize(1);
        assertThat(upload.getRows().get(0).getStudentId()).isEqualTo(7L);
    }

    @Test
    void templateForAnotherSubjectIsRejected() {
        byte[] template = service.template(99L, 1L);
        assertThatThrownBy(() -> service.upload(10L, 1L, 1L, xlsx(template)))
                .hasMessageContaining("different subject or semester");
    }

    @Test
    void gradesFollowUniversityScheme() {
        assertThat(gradeOf(72)).isEqualTo("A-");
        assertThat(gradeOf(57)).isEqualTo("B-");
        assertThat(gradeOf(42)).isEqualTo("C-");
        assertThat(gradeOf(85)).isEqualTo("A+");
        assertThat(gradeOf(29)).isEqualTo("E");
    }

    @Test
    void missingStudentIdFailsValidation() {
        ResultUploadRow row = presentRow(20, 50);
        row.setStudentId(null);
        ResultUpload upload = uploadWith(row);
        ValidationResponse response = service.validate(upload.getId());
        assertThat(response.valid()).isFalse();
        assertThat(response.errors()).anyMatch(e -> e.errorCode().equals("STUDENT_ID_REQUIRED"));
    }

    @Test
    void cannotApproveOrRejectAnAlreadyProcessedSubmission() {
        ResultSubmission published = submission("s1", SubmissionStatus.PUBLISHED, 1);
        when(submissions.findById("s1")).thenReturn(Optional.of(published));
        assertThatThrownBy(() -> service.approve("s1", 2L, null)).hasMessageContaining("awaiting approval");
        assertThatThrownBy(() -> service.reject("s1", 2L, "wrong")).hasMessageContaining("awaiting approval");
    }

    @Test
    void onlyLatestRejectedVersionCanBeResubmitted() {
        ResultSubmission v1 = submission("v1", SubmissionStatus.REJECTED, 1);
        ResultSubmission v2 = submission("v2", SubmissionStatus.SUBMITTED, 2);
        when(submissions.findById("v1")).thenReturn(Optional.of(v1));
        when(submissions.findBySubjectIdAndSemesterIdAndStatusIn(eq(10L), eq(1L), anyList()))
                .thenReturn(List.of(v1, v2));
        assertThatThrownBy(() -> service.resubmit("v1", 1L)).hasMessageContaining("newer version");
    }

    @Test
    void cannotSubmitWhileAnotherSubmissionIsPending() {
        ResultUpload upload = uploadWith(presentRow(20, 50));
        upload.setStatus(SubmissionStatus.VALIDATED);
        when(submissions.findBySubjectIdAndSemesterIdAndStatusIn(10L, 1L, List.of(SubmissionStatus.SUBMITTED)))
                .thenReturn(List.of(submission("p", SubmissionStatus.SUBMITTED, 1)));
        assertThatThrownBy(() -> service.submit(upload.getId(), 1L)).hasMessageContaining("awaiting approval");
    }

    private String gradeOf(int total) {
        ResultUploadRow row = presentRow(0, total);
        row.setContinuousAssessment(BigDecimal.valueOf(Math.min(total, 30)));
        row.setFinalExam(BigDecimal.valueOf(total - Math.min(total, 30)));
        service.validate(uploadWith(row).getId());
        return row.getGrade();
    }

    private ResultUploadRow presentRow(int ca, int exam) {
        ResultUploadRow row = new ResultUploadRow();
        row.setRowNumber(3);
        row.setRegistrationNo("EG/2021/001");
        row.setStudentId(1L);
        row.setAttendanceStatus("PRESENT");
        row.setContinuousAssessment(BigDecimal.valueOf(ca));
        row.setFinalExam(BigDecimal.valueOf(exam));
        return row;
    }

    private ResultUpload uploadWith(ResultUploadRow row) {
        ResultUpload upload = new ResultUpload(10L, 1L, 1L, "marks.xlsx");
        upload.setId("u-" + System.nanoTime());
        upload.setRows(new java.util.ArrayList<>(List.of(row)));
        when(uploads.findById(upload.getId())).thenReturn(Optional.of(upload));
        return upload;
    }

    private ResultSubmission submission(String id, SubmissionStatus status, int version) {
        ResultSubmission s = new ResultSubmission();
        s.setId(id);
        s.setSubjectId(10L);
        s.setSemesterId(1L);
        s.setLecturerId(1L);
        s.setStatus(status);
        s.setVersion(version);
        return s;
    }

    private static MockMultipartFile xlsx(byte[] content) {
        return new MockMultipartFile("file", "marks.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", content);
    }
}
