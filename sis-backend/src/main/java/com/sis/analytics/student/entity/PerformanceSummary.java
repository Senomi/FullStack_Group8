package com.sis.analytics.student.entity;

import com.sis.analytics.support.persistence.AnalyticsBaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Cached GPA figures per student and curriculum semester (table {@code performance_summaries}).
 * Derived data: it can always be rebuilt from published results (section 4). Rows are marked
 * stale when results are published or revised and rebuilt on the next read (section 8.7).
 */
@Entity
@Table(name = "performance_summaries",
        uniqueConstraints = @UniqueConstraint(name = "uk_perf_summary_student_semester",
                columnNames = {"student_id", "academic_level", "semester_no"}))
public class PerformanceSummary extends AnalyticsBaseEntity {

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "academic_level", nullable = false)
    private int academicLevel;

    @Column(name = "semester_no", nullable = false)
    private int semesterNo;

    @Column(name = "semester_gpa", precision = 3, scale = 2)
    private BigDecimal semesterGpa;

    @Column(name = "semester_credits", nullable = false)
    private int semesterCredits;

    @Column(name = "semester_grade_points", nullable = false, precision = 8, scale = 2)
    private BigDecimal semesterGradePoints;

    @Column(name = "cumulative_gpa", precision = 3, scale = 2)
    private BigDecimal cumulativeGpa;

    @Column(name = "cumulative_credits", nullable = false)
    private int cumulativeCredits;

    @Column(name = "cumulative_grade_points", nullable = false, precision = 8, scale = 2)
    private BigDecimal cumulativeGradePoints;

    @Column(name = "stale", nullable = false)
    private boolean stale;

    @Column(name = "calculated_at", nullable = false)
    private LocalDateTime calculatedAt;

    protected PerformanceSummary() {
        // for JPA
    }

    public PerformanceSummary(Long studentId, int academicLevel, int semesterNo,
                              BigDecimal semesterGpa, int semesterCredits, BigDecimal semesterGradePoints,
                              BigDecimal cumulativeGpa, int cumulativeCredits, BigDecimal cumulativeGradePoints,
                              LocalDateTime calculatedAt) {
        this.studentId = studentId;
        this.academicLevel = academicLevel;
        this.semesterNo = semesterNo;
        this.semesterGpa = semesterGpa;
        this.semesterCredits = semesterCredits;
        this.semesterGradePoints = semesterGradePoints;
        this.cumulativeGpa = cumulativeGpa;
        this.cumulativeCredits = cumulativeCredits;
        this.cumulativeGradePoints = cumulativeGradePoints;
        this.calculatedAt = calculatedAt;
        this.stale = false;
    }

    public Long getStudentId() {
        return studentId;
    }

    public int getAcademicLevel() {
        return academicLevel;
    }

    public int getSemesterNo() {
        return semesterNo;
    }

    public BigDecimal getSemesterGpa() {
        return semesterGpa;
    }

    public int getSemesterCredits() {
        return semesterCredits;
    }

    public BigDecimal getSemesterGradePoints() {
        return semesterGradePoints;
    }

    public BigDecimal getCumulativeGpa() {
        return cumulativeGpa;
    }

    public int getCumulativeCredits() {
        return cumulativeCredits;
    }

    public BigDecimal getCumulativeGradePoints() {
        return cumulativeGradePoints;
    }

    public boolean isStale() {
        return stale;
    }

    public LocalDateTime getCalculatedAt() {
        return calculatedAt;
    }
}
