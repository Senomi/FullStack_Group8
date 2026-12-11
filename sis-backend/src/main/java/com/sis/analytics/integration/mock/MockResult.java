package com.sis.analytics.integration.mock;

import com.sis.analytics.integration.port.dto.PublishedResultInfo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * A stand-in examination result with its workflow status, so the mock can prove that only
 * published results reach Member 04 (section 7.1).
 */
public record MockResult(
        Long id,
        Long studentId,
        Long subjectId,
        Long semesterId,
        BigDecimal marks,
        String grade,
        Status status,
        LocalDateTime publishAt) {

    /** The part of Member 03's workflow that matters here. */
    public enum Status {
        /** Approved by the admin, not yet scheduled: hidden. */
        APPROVED,
        /** Scheduled: hidden until {@code publishAt}, then treated as published by the scheduler. */
        SCHEDULED,
        /** Published: visible. */
        PUBLISHED
    }

    /** True when Member 03 would show this result to students at {@code now}. */
    public boolean visibleAt(LocalDateTime now) {
        return switch (status) {
            case PUBLISHED -> true;
            case SCHEDULED -> publishAt != null && !publishAt.isAfter(now);
            case APPROVED -> false;
        };
    }

    public PublishedResultInfo toPublished() {
        return new PublishedResultInfo(id, studentId, subjectId, semesterId, marks, grade, publishAt);
    }
}
