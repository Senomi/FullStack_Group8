package com.university.sfis.result.approval.controller;

import com.university.sfis.common.dto.ApiResponse;
import com.university.sfis.common.dto.PageResponse;
import com.university.sfis.result.approval.dto.AdminDashboardResponse;
import com.university.sfis.result.approval.dto.ApprovalRequest;
import com.university.sfis.result.approval.dto.ApprovalResponse;
import com.university.sfis.result.approval.dto.RejectionRequest;
import com.university.sfis.result.approval.service.ResultApprovalService;
import com.university.sfis.result.submission.dto.SubmissionDetailResponse;
import com.university.sfis.result.submission.dto.SubmissionResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/results")
public class ResultApprovalController {

    private final ResultApprovalService approvalService;

    public ResultApprovalController(ResultApprovalService approvalService) {
        this.approvalService = approvalService;
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<AdminDashboardResponse>> dashboard() {
        return ResponseEntity.ok(ApiResponse.ok(approvalService.dashboard()));
    }

    @GetMapping("/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<SubmissionResponse>>> pending(Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(approvalService.pending(pageable)));
    }

    @GetMapping("/approved")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<SubmissionResponse>>> approved() {
        return ResponseEntity.ok(ApiResponse.ok(approvalService.approved()));
    }

    @GetMapping("/approvals/history")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<ApprovalResponse>>> history() {
        return ResponseEntity.ok(ApiResponse.ok(approvalService.history()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<SubmissionDetailResponse>> review(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(approvalService.getForReview(id)));
    }

    @GetMapping("/{id}/file")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Resource> sourceFile(@PathVariable Long id) {
        SubmissionDetailResponse detail = approvalService.getForReview(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename(detail.originalFilename()).build().toString())
                .body(approvalService.getSubmissionFile(id));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ApprovalResponse>> approve(
            @PathVariable Long id, @Valid @RequestBody ApprovalRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Submission approved",
                approvalService.approve(id, request.comment())));
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ApprovalResponse>> reject(
            @PathVariable Long id, @Valid @RequestBody RejectionRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Submission rejected",
                approvalService.reject(id, request.reason())));
    }
}
