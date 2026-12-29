package com.university.sfis.result.submission.dto;

import java.util.List;

public record LecturerDashboardResponse(
        long totalUploads,
        long draftSubmissions,
        long pendingSubmissions,
        long approvedSubmissions,
        long rejectedSubmissions,
        long publishedSubmissions,
        List<SubmissionResponse> recentSubmissions) {
}
