package com.sis.analytics.ranking.dto;

import com.sis.analytics.ranking.entity.RankingType;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Top performers of a batch (overall or one stream). Every student whose rank is within
 * {@code limit} is included, so ties at the cut-off can make the list longer than the limit.
 */
public record TopPerformerResponse(
        int intakeYear,
        RankingType rankingType,
        int limit,
        String generationId,
        LocalDateTime generatedAt,
        boolean stale,
        List<RankingEntryResponse> entries) {
}
