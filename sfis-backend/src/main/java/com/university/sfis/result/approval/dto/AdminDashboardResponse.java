package com.university.sfis.result.approval.dto;

import com.university.sfis.result.submission.dto.SubmissionResponse;
import java.util.List;

public record AdminDashboardResponse(
        long totalSubmissions,
        long pendingSubmissions,
        long approvedSubmissions,
        long rejectedSubmissions,
        long scheduledPublications,
        long publishedSubmissions,
        List<SubmissionResponse> recentSubmissions) {
}
