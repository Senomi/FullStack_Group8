package com.university.sfis.result.submission.dto;

import com.university.sfis.result.approval.dto.ApprovalResponse;
import com.university.sfis.result.upload.dto.PreviewRow;
import java.util.List;

public record SubmissionDetailResponse(
        SubmissionResponse submission,
        String originalFilename,
        List<PreviewRow> rows,
        List<ApprovalResponse> decisions,
        LocalDateTimePublication publication) {

    public record LocalDateTimePublication(
            Long publicationId,
            java.time.LocalDateTime scheduledAt,
            java.time.LocalDateTime publishedAt,
            String status,
            String administrativeNote) {
    }
}
