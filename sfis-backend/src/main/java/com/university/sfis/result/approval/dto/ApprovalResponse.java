package com.university.sfis.result.approval.dto;

import com.university.sfis.result.approval.entity.ApprovalDecision;
import java.time.LocalDateTime;

public record ApprovalResponse(
        Long id,
        Long submissionId,
        Long administratorUserId,
        ApprovalDecision decision,
        String comment,
        LocalDateTime decisionAt) {
}
