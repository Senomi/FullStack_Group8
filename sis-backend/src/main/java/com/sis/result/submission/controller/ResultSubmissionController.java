package com.sis.result.submission.controller;

import com.sis.result.dto.ResultResponse;
import com.sis.result.dto.SubmissionSummary;
import com.sis.result.service.ResultManagementService;
import com.sis.result.submission.entity.ResultSubmission;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/results")
public class ResultSubmissionController {
    private final ResultManagementService service;

    public ResultSubmissionController(ResultManagementService service) {
        this.service = service;
    }

    @PostMapping("/submit")
    public ResultResponse<ResultSubmission> submit(@RequestParam String uploadId,
                                                    @RequestHeader(value = "X-SIS-User-Id", defaultValue = "1") Long lecturerId) {
        return ResultResponse.ok("Results submitted", service.submit(uploadId, lecturerId));
    }

    @GetMapping("/submissions")
    public ResultResponse<List<ResultSubmission>> history(
            @RequestHeader(value = "X-SIS-User-Id", defaultValue = "1") Long lecturerId) {
        return ResultResponse.ok("Submission history", service.mySubmissions(lecturerId));
    }

    @GetMapping("/submissions/{id}")
    public ResultResponse<ResultSubmission> detail(@PathVariable String id) {
        return ResultResponse.ok("Submission detail", service.submission(id));
    }

    @PostMapping("/submissions/{id}/resubmit")
    public ResultResponse<ResultSubmission> resubmit(
            @PathVariable String id,
            @RequestHeader(value = "X-SIS-User-Id", defaultValue = "1") Long lecturerId) {
        return ResultResponse.ok("Submission resubmitted", service.resubmit(id, lecturerId));
    }

    @GetMapping("/submissions/{id}/summary")
    public ResultResponse<SubmissionSummary> summary(@PathVariable String id) {
        return ResultResponse.ok("Submission summary", service.summary(id));
    }
}
