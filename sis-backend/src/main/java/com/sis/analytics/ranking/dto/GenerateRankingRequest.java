package com.sis.analytics.ranking.dto;

import java.time.LocalDateTime;

/**
 * Optional body of the generate call.
 *
 * @param asOf only results published up to this moment are used ("the chosen point",
 *             section 8.4); omit it to use everything published so far
 */
public record GenerateRankingRequest(LocalDateTime asOf) {
}
