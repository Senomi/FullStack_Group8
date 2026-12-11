package com.sis.analytics.ranking.dto;

import java.time.LocalDateTime;

/**
 * The logged-in student's ranks in the latest snapshot of their batch. A stream rank is
 * {@code null} when the student is below the stream's minimum credits.
 */
public record MyRankResponse(
        Long studentId,
        int intakeYear,
        String generationId,
        LocalDateTime generatedAt,
        boolean stale,
        RankPosition overall,
        RankPosition computerScience,
        RankPosition electronics) {
}
