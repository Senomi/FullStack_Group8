package com.sis.analytics.ranking.entity;

import com.sis.analytics.support.persistence.AnalyticsBaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * One student's position in one stored ranking snapshot (table {@code ranking_records}).
 * All rows written by one "generate" call share a {@code generationId}; reads always use the
 * latest generation of a batch, so a rank never changes between two page loads (section 8.4).
 */
@Entity
@Table(name = "ranking_records", indexes = {
        @Index(name = "idx_ranking_batch_generated", columnList = "intake_year, generated_at"),
        @Index(name = "idx_ranking_generation_type", columnList = "generation_id, ranking_type, rank_position")})
public class RankingRecord extends AnalyticsBaseEntity {

    @Column(name = "generation_id", nullable = false, length = 36)
    private String generationId;

    @Column(name = "intake_year", nullable = false)
    private int intakeYear;

    @Enumerated(EnumType.STRING)
    @Column(name = "ranking_type", nullable = false, length = 20, columnDefinition = "VARCHAR(20)")
    private RankingType rankingType;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "rank_position", nullable = false)
    private int rankPosition;

    @Column(name = "gpa", nullable = false, precision = 3, scale = 2)
    private BigDecimal gpa;

    @Column(name = "credits", nullable = false)
    private int credits;

    @Column(name = "credits_earned", nullable = false)
    private int creditsEarned;

    /** Results published after this moment were ignored; {@code null} means "up to generation time". */
    @Column(name = "as_of")
    private LocalDateTime asOf;

    @Column(name = "generated_at", nullable = false)
    private LocalDateTime generatedAt;

    @Column(name = "generated_by_user_id")
    private Long generatedByUserId;

    @Column(name = "generated_by", length = 100)
    private String generatedBy;

    /** Set when a published mark of the batch is revised after this snapshot (regenerate to refresh). */
    @Column(name = "stale", nullable = false)
    private boolean stale;

    protected RankingRecord() {
        // for JPA
    }

    public RankingRecord(String generationId, int intakeYear, RankingType rankingType, Long studentId,
                         int rankPosition, BigDecimal gpa, int credits, int creditsEarned, LocalDateTime asOf,
                         LocalDateTime generatedAt, Long generatedByUserId, String generatedBy) {
        this.generationId = generationId;
        this.intakeYear = intakeYear;
        this.rankingType = rankingType;
        this.studentId = studentId;
        this.rankPosition = rankPosition;
        this.gpa = gpa;
        this.credits = credits;
        this.creditsEarned = creditsEarned;
        this.asOf = asOf;
        this.generatedAt = generatedAt;
        this.generatedByUserId = generatedByUserId;
        this.generatedBy = generatedBy;
        this.stale = false;
    }

    public String getGenerationId() {
        return generationId;
    }

    public int getIntakeYear() {
        return intakeYear;
    }

    public RankingType getRankingType() {
        return rankingType;
    }

    public Long getStudentId() {
        return studentId;
    }

    public int getRankPosition() {
        return rankPosition;
    }

    public BigDecimal getGpa() {
        return gpa;
    }

    public int getCredits() {
        return credits;
    }

    public int getCreditsEarned() {
        return creditsEarned;
    }

    public LocalDateTime getAsOf() {
        return asOf;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public Long getGeneratedByUserId() {
        return generatedByUserId;
    }

    public String getGeneratedBy() {
        return generatedBy;
    }

    public boolean isStale() {
        return stale;
    }
}
