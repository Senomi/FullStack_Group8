package com.sis.analytics.deanslist.entity;

import com.sis.analytics.support.persistence.AnalyticsBaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * One student's outcome in one Dean's List generation (table {@code deans_list_records}).
 * Regenerating an academic year writes a new version and retires the previous one, which is
 * kept as history (section 8.5).
 */
@Entity
@Table(name = "deans_list_records", indexes = {
        @Index(name = "idx_deans_list_year_version", columnList = "academic_year_id, version"),
        @Index(name = "idx_deans_list_student", columnList = "student_id, current_version")})
public class DeansListRecord extends AnalyticsBaseEntity {

    @Column(name = "academic_year_id", nullable = false)
    private Long academicYearId;

    @Column(name = "version", nullable = false)
    private int version;

    @Column(name = "current_version", nullable = false)
    private boolean currentVersion;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "intake_year")
    private Integer intakeYear;

    /** Year of study (1 to 4) in that academic year, 0 when unknown. */
    @Column(name = "study_year", nullable = false)
    private int studyYear;

    @Column(name = "year_gpa", precision = 3, scale = 2)
    private BigDecimal yearGpa;

    @Column(name = "credits", nullable = false)
    private int credits;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 10, columnDefinition = "VARCHAR(10)")
    private DeansListStatus status;

    /** Comma-separated {@link ExclusionReason} codes; empty for listed students. */
    @Column(name = "exclusion_reasons", length = 200)
    private String exclusionReasons;

    /** Position on the list (ties share a position); {@code null} for excluded students. */
    @Column(name = "list_position")
    private Integer listPosition;

    @Column(name = "generated_at", nullable = false)
    private LocalDateTime generatedAt;

    @Column(name = "generated_by_user_id")
    private Long generatedByUserId;

    @Column(name = "generated_by", length = 100)
    private String generatedBy;

    /** Set when a published mark of a listed or excluded student is revised after generation. */
    @Column(name = "stale", nullable = false)
    private boolean stale;

    protected DeansListRecord() {
        // for JPA
    }

    public DeansListRecord(Long academicYearId, int version, Long studentId, Integer intakeYear, int studyYear,
                           BigDecimal yearGpa, int credits, DeansListStatus status, List<ExclusionReason> reasons,
                           Integer listPosition, LocalDateTime generatedAt, Long generatedByUserId, String generatedBy) {
        this.academicYearId = academicYearId;
        this.version = version;
        this.currentVersion = true;
        this.studentId = studentId;
        this.intakeYear = intakeYear;
        this.studyYear = studyYear;
        this.yearGpa = yearGpa;
        this.credits = credits;
        this.status = status;
        this.exclusionReasons = reasons.stream().map(Enum::name).collect(Collectors.joining(","));
        this.listPosition = listPosition;
        this.generatedAt = generatedAt;
        this.generatedByUserId = generatedByUserId;
        this.generatedBy = generatedBy;
        this.stale = false;
    }

    public List<ExclusionReason> getReasons() {
        if (exclusionReasons == null || exclusionReasons.isBlank()) {
            return List.of();
        }
        return Arrays.stream(exclusionReasons.split(","))
                .map(String::trim)
                .filter(code -> !code.isEmpty())
                .map(ExclusionReason::valueOf)
                .toList();
    }

    public Long getAcademicYearId() {
        return academicYearId;
    }

    public int getVersion() {
        return version;
    }

    public boolean isCurrentVersion() {
        return currentVersion;
    }

    public Long getStudentId() {
        return studentId;
    }

    public Integer getIntakeYear() {
        return intakeYear;
    }

    public int getStudyYear() {
        return studyYear;
    }

    public BigDecimal getYearGpa() {
        return yearGpa;
    }

    public int getCredits() {
        return credits;
    }

    public DeansListStatus getStatus() {
        return status;
    }

    public String getExclusionReasons() {
        return exclusionReasons;
    }

    public Integer getListPosition() {
        return listPosition;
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
