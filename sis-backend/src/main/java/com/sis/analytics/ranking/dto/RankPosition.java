package com.sis.analytics.ranking.dto;

import com.sis.analytics.ranking.entity.RankingType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * A student's place in the latest ranking snapshot of their batch.
 *
 * @param rankedStudents how many students that ranking contains
 * @param stale          a published mark changed after the snapshot; an admin should regenerate
 */
public record RankPosition(
        RankingType rankingType,
        int rank,
        long rankedStudents,
        BigDecimal gpa,
        LocalDateTime generatedAt,
        boolean stale) {
}
