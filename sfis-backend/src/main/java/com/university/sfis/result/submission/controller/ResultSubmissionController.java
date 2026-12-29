package com.university.sfis.result.submission.controller;

import com.university.sfis.common.dto.ApiResponse;
import com.university.sfis.common.dto.PageResponse;
import com.university.sfis.result.approval.dto.ApprovalResponse;
import com.university.sfis.result.submission.dto.SubmitRequest;
import com.university.sfis.result.submission.dto.SubmissionDetailResponse;
import com.university.sfis.result.submission.dto.SubmissionHistoryResponse;
import com.university.sfis.result.submission.dto.LecturerDashboardResponse;
import com.university.sfis.result.submission.dto.SubmissionResponse;
import com.university.sfis.result.submission.enums.SubmissionStatus;
import com.university.sfis.result.submission.service.ResultSubmissionService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/results")
public class ResultSubmissionController {

    private final ResultSubmissionService submissionService;

    public ResultSubmissionController(ResultSubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    @PostMapping("/submit")
    @PreAuthorize("hasRole('LECTURER')")
    public ResponseEntity<ApiResponse<SubmissionResponse>> submit(
            @Valid @RequestBody SubmitRequest request) {
        return ResponseEntity.status(201)
                .body(ApiResponse.ok("Examination results submitted",
                        submissionService.submit(request.uploadId())));
    }

    @GetMapping("/submissions")
    @PreAuthorize("hasRole('LECTURER')")
    public ResponseEntity<ApiResponse<PageResponse<SubmissionResponse>>> mine(Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(submissionService.mySubmissions(pageable)));
    }

    @GetMapping("/lecturer/dashboard")
    @PreAuthorize("hasRole('LECTURER')")
    public ResponseEntity<ApiResponse<LecturerDashboardResponse>> dashboard(
            @RequestParam(required = false) String academicYear,
            @RequestParam(required = false) Long semesterId) {
        return ResponseEntity.ok(ApiResponse.ok(
                submissionService.lecturerDashboard(academicYear, semesterId)));
    }

    @GetMapping("/submissions/search")
    @PreAuthorize("hasRole('LECTURER')")
    public ResponseEntity<ApiResponse<PageResponse<SubmissionResponse>>> search(
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) Long semesterId,
            @RequestParam(required = false) String academicYear,
            @RequestParam(required = false) String examinationType,
            @RequestParam(required = false) SubmissionStatus status,
            @RequestParam(required = false) String search,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(submissionService.mySubmissions(
                courseId, semesterId, academicYear, examinationType, status, search, pageable)));
    }

    @GetMapping("/submissions/{id}")
    @PreAuthorize("hasRole('LECTURER')")
    public ResponseEntity<ApiResponse<SubmissionDetailResponse>> detail(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(submissionService.getMySubmission(id)));
    }

    @GetMapping("/submissions/{id}/history")
    @PreAuthorize("hasRole('LECTURER')")
    public ResponseEntity<ApiResponse<List<SubmissionHistoryResponse>>> history(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(submissionService.getHistory(id)));
    }

    @GetMapping("/submissions/{id}/feedback")
    @PreAuthorize("hasRole('LECTURER')")
    public ResponseEntity<ApiResponse<List<ApprovalResponse>>> feedback(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(
                submissionService.getMySubmission(id).decisions()));
    }

    @PostMapping("/submissions/{id}/resubmit")
    @PreAuthorize("hasRole('LECTURER')")
    public ResponseEntity<ApiResponse<SubmissionResponse>> resubmit(
            @PathVariable Long id, @Valid @RequestBody SubmitRequest request) {
        return ResponseEntity.status(201)
                .body(ApiResponse.ok("Corrected results submitted",
                        submissionService.resubmit(id, request.uploadId())));
    }
}
