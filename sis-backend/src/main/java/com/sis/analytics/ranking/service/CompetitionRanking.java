package com.sis.analytics.ranking.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Competition ranking (section 8.4): equal GPAs at 2 decimals share a rank and the next
 * rank is skipped (1, 2, 2, 4). The optional tie-breaker (default off) ranks equal GPAs by
 * higher credits earned; candidates still equal after that keep sharing the rank.
 * Pure logic, no Spring.
 */
public final class CompetitionRanking {

    /** A student to rank. {@code gpa} is already rounded to 2 decimals. */
    public record Candidate(Long studentId, String registrationNo, BigDecimal gpa, int credits, int creditsEarned) {
    }

    /** A ranked candidate. */
    public record Ranked(Candidate candidate, int rank) {
    }

    private CompetitionRanking() {
    }

    public static List<Ranked> rank(List<Candidate> candidates, boolean tieBreakerEnabled) {
        Comparator<Candidate> ranking = rankingOrder(tieBreakerEnabled);
        Comparator<Candidate> display = ranking.thenComparing(
                Candidate::registrationNo, Comparator.nullsLast(Comparator.<String>naturalOrder()));

        List<Candidate> sorted = new ArrayList<>(candidates);
        sorted.sort(display);

        List<Ranked> ranked = new ArrayList<>(sorted.size());
        int currentRank = 0;
        for (int i = 0; i < sorted.size(); i++) {
            Candidate candidate = sorted.get(i);
            if (i == 0 || ranking.compare(sorted.get(i - 1), candidate) != 0) {
                currentRank = i + 1;
            }
            ranked.add(new Ranked(candidate, currentRank));
        }
        return ranked;
    }

    private static Comparator<Candidate> rankingOrder(boolean tieBreakerEnabled) {
        Comparator<Candidate> byGpa = Comparator.comparing(Candidate::gpa,
                Comparator.nullsLast(Comparator.<BigDecimal>reverseOrder()));
        if (!tieBreakerEnabled) {
            return byGpa;
        }
        return byGpa.thenComparing(Comparator.comparingInt(Candidate::creditsEarned).reversed());
    }
}
