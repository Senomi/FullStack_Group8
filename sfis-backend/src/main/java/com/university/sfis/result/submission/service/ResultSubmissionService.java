package com.university.sfis.result.submission.service;

import com.university.sfis.common.dto.PageResponse;
import com.university.sfis.result.submission.dto.SubmissionDetailResponse;
import com.university.sfis.result.submission.dto.LecturerDashboardResponse;
import com.university.sfis.result.submission.dto.SubmissionResponse;
import com.university.sfis.result.submission.dto.SubmissionHistoryResponse;
import com.university.sfis.result.submission.enums.SubmissionStatus;
import org.springframework.core.io.Resource;
import java.util.List;
import org.springframework.data.domain.Pageable;

public interface ResultSubmissionService {

    SubmissionResponse submit(Long uploadId);

    SubmissionResponse resubmit(Long rejectedSubmissionId, Long uploadId);

    PageResponse<SubmissionResponse> mySubmissions(Pageable pageable);

    PageResponse<SubmissionResponse> mySubmissions(
            Long courseId, Long semesterId, String academicYear, String examinationType,
            SubmissionStatus status, String search, Pageable pageable);

    LecturerDashboardResponse lecturerDashboard(String academicYear, Long semesterId);

    SubmissionDetailResponse getMySubmission(Long submissionId);

    SubmissionDetailResponse getSubmissionForReview(Long submissionId);

    Resource getSubmissionFile(Long submissionId);

    List<SubmissionHistoryResponse> getHistory(Long submissionId);
}
