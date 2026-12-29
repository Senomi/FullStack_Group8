package com.university.sfis.result.submission.dto;

import com.university.sfis.result.submission.enums.SubmissionStatus;
import java.time.LocalDateTime;

public record SubmissionHistoryResponse(
        Long id,
        SubmissionStatus previousStatus,
        SubmissionStatus newStatus,
        Long changedBy,
        String comment,
        LocalDateTime changedAt) {
}
