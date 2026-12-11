package com.sis.analytics.ranking;

import com.sis.analytics.ranking.service.CompetitionRanking;
import com.sis.analytics.ranking.service.CompetitionRanking.Candidate;
import com.sis.analytics.ranking.service.CompetitionRanking.Ranked;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Section 8.4: competition ranking (1, 2, 2, 4) and the optional tie-breaker. */
class CompetitionRankingTest {

    private static Candidate candidate(long id, String regNo, String gpa, int creditsEarned) {
        return new Candidate(id, regNo, new BigDecimal(gpa), 40, creditsEarned);
    }

    @Test
    void twoStudentsSharingCgpa360BothRankFirstAndTheNextIsThird() {
        List<Ranked> ranked = CompetitionRanking.rank(List.of(
                candidate(3, "SC/2023/003", "3.10", 40),
                candidate(1, "SC/2023/001", "3.60", 40),
                candidate(2, "SC/2023/002", "3.6", 38)), false);
        assertThat(ranked.stream().map(Ranked::rank).toList()).containsExactly(1, 1, 3);
        assertThat(ranked.get(0).candidate().registrationNo()).isEqualTo("SC/2023/001");
        assertThat(ranked.get(2).candidate().studentId()).isEqualTo(3L);
    }

    @Test
    void classicOneTwoTwoFour() {
        List<Ranked> ranked = CompetitionRanking.rank(List.of(
                candidate(1, "A", "3.90", 40),
                candidate(2, "B", "3.50", 40),
                candidate(3, "C", "3.50", 40),
                candidate(4, "D", "3.00", 40)), false);
        assertThat(ranked.stream().map(Ranked::rank).toList()).containsExactly(1, 2, 2, 4);
    }

    @Test
    void tieBreakerUsesHigherCreditsEarned() {
        List<Ranked> ranked = CompetitionRanking.rank(List.of(
                candidate(1, "A", "3.60", 38),
                candidate(2, "B", "3.60", 40),
                candidate(3, "C", "3.60", 40)), true);
        assertThat(ranked.stream().map(r -> r.candidate().studentId()).toList()).containsExactly(2L, 3L, 1L);
        assertThat(ranked.stream().map(Ranked::rank).toList()).containsExactly(1, 1, 3);
    }

    @Test
    void emptyInputGivesEmptyRanking() {
        assertThat(CompetitionRanking.rank(List.of(), false)).isEmpty();
    }
}
