package com.sis.analytics.ranking.repository;

import com.sis.analytics.ranking.entity.RankingRecord;
import com.sis.analytics.ranking.entity.RankingType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RankingRecordRepository extends JpaRepository<RankingRecord, Long> {

    /** Any row of the most recent generation of a batch (gives the generation id). */
    Optional<RankingRecord> findFirstByIntakeYearOrderByGeneratedAtDescIdDesc(int intakeYear);

    Page<RankingRecord> findByGenerationIdAndRankingTypeOrderByRankPositionAscIdAsc(
            String generationId, RankingType rankingType, Pageable pageable);

    List<RankingRecord> findByGenerationIdAndRankingTypeAndRankPositionLessThanEqualOrderByRankPositionAscIdAsc(
            String generationId, RankingType rankingType, int maxRank);

    List<RankingRecord> findByGenerationIdAndStudentId(String generationId, Long studentId);

    long countByGenerationIdAndRankingType(String generationId, RankingType rankingType);

    @Modifying
    @Query("update RankingRecord r set r.stale = true where r.generationId = :generationId")
    int markGenerationStale(@Param("generationId") String generationId);
}
