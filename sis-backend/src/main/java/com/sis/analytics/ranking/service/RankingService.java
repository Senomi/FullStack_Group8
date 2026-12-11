package com.sis.analytics.ranking.service;

import com.sis.analytics.calculation.model.SubjectStream;
import com.sis.analytics.ranking.dto.MyRankResponse;
import com.sis.analytics.ranking.dto.RankPosition;
import com.sis.analytics.ranking.dto.RankingGenerationResponse;
import com.sis.analytics.ranking.dto.RankingResponse;
import com.sis.analytics.ranking.dto.TopPerformerResponse;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Batch rankings (section 8.4). Rankings are generated on purpose by an admin and stored as
 * snapshots; reading never recalculates, so published lists stay stable.
 */
public interface RankingService {

    RankingGenerationResponse generate(int intakeYear, LocalDateTime asOf);

    RankingResponse getBatchRanking(int intakeYear, int page, int size);

    TopPerformerResponse getTop(int intakeYear, Integer limit);

    TopPerformerResponse getStreamTop(int intakeYear, SubjectStream stream, Integer limit);

    MyRankResponse getMyRank(Long studentId);

    /** Overall rank in the latest snapshot, or empty when the batch has no snapshot yet. */
    Optional<RankPosition> findCurrentOverallRank(Long studentId, Integer intakeYear);

    /** Flags the latest snapshot of a batch as stale (a published mark was revised). */
    void markBatchStale(int intakeYear);
}
