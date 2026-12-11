package com.sis.analytics.ranking.dto;

import java.math.BigDecimal;

/** One row of a ranking table. */
public record RankingEntryResponse(
        int rank,
        Long studentId,
        String registrationNo,
        String fullName,
        BigDecimal gpa,
        int credits,
        int creditsEarned) {
}
