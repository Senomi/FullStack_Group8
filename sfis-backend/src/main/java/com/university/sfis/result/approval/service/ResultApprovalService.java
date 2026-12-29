package com.university.sfis.result.approval.service;

import com.university.sfis.common.dto.PageResponse;
import com.university.sfis.result.approval.dto.AdminDashboardResponse;
import com.university.sfis.result.approval.dto.ApprovalResponse;
import com.university.sfis.result.submission.dto.SubmissionDetailResponse;
import com.university.sfis.result.submission.dto.SubmissionResponse;
import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Pageable;

public interface ResultApprovalService {

    AdminDashboardResponse dashboard();

    PageResponse<SubmissionResponse> pending(Pageable pageable);

    List<SubmissionResponse> approved();

    SubmissionDetailResponse getForReview(Long submissionId);

    Resource getSubmissionFile(Long submissionId);

    ApprovalResponse approve(Long submissionId, String comment);

    ApprovalResponse reject(Long submissionId, String reason);

    List<ApprovalResponse> history();
}
