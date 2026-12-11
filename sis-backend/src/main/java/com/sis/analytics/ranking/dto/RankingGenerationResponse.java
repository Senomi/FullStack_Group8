package com.sis.analytics.ranking.dto;

import java.time.LocalDateTime;
import java.util.List;

/** Result of generating (or regenerating) a batch ranking snapshot. */
public record RankingGenerationResponse(
        String generationId,
        int intakeYear,
        LocalDateTime generatedAt,
        LocalDateTime asOf,
        boolean tieBreakerEnabled,
        int overallRanked,
        int computerScienceRanked,
        int electronicsRanked,
        List<RankingEntryResponse> topThree) {
}
