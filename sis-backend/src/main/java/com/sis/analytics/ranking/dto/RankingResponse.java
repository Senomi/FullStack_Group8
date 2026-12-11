package com.sis.analytics.ranking.dto;

import com.sis.analytics.ranking.entity.RankingType;
import com.sis.analytics.support.web.AnalyticsPage;

import java.time.LocalDateTime;

/** Full batch ranking from the latest snapshot, one page at a time. */
public record RankingResponse(
        int intakeYear,
        RankingType rankingType,
        String generationId,
        LocalDateTime generatedAt,
        String generatedBy,
        LocalDateTime asOf,
        boolean stale,
        AnalyticsPage<RankingEntryResponse> entries) {
}
