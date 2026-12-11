package com.sis.result.approval.controller;

import com.sis.result.dto.ResultResponse;
import com.sis.result.service.ResultManagementService;
import com.sis.result.submission.entity.ResultSubmission;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/results")
public class ResultApprovalController {
    private final ResultManagementService service;

    public ResultApprovalController(ResultManagementService service) {
        this.service = service;
    }

    @GetMapping("/pending")
    public ResultResponse<List<ResultSubmission>> pending() {
        return ResultResponse.ok("Pending submissions", service.pending());
    }

    @GetMapping("/{id}")
    public ResultResponse<ResultSubmission> review(@PathVariable String id) {
        return ResultResponse.ok("Submission review", service.submission(id));
    }

    @PostMapping("/{id}/approve")
    public ResultResponse<ResultSubmission> approve(@PathVariable String id,
                                                     @RequestHeader(value = "X-SIS-User-Id", defaultValue = "2") Long adminId,
                                                     @RequestBody(required = false) Map<String, String> body) {
        String note = body == null ? null : body.get("note");
        return ResultResponse.ok("Submission approved", service.approve(id, adminId, note));
    }

    @PostMapping("/{id}/reject")
    public ResultResponse<ResultSubmission> reject(@PathVariable String id,
                                                    @RequestHeader(value = "X-SIS-User-Id", defaultValue = "2") Long adminId,
                                                    @RequestBody Map<String, String> body) {
        String reason = body == null ? null : body.get("reason");
        return ResultResponse.ok("Submission rejected", service.reject(id, adminId, reason));
    }

    @GetMapping("/approved")
    public ResultResponse<List<ResultSubmission>> approved() {
        return ResultResponse.ok("Approved submissions", service.approved());
    }
}
