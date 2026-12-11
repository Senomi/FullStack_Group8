package com.sis.analytics.lookup.entity;

import com.sis.analytics.calculation.model.GradeBand;
import com.sis.analytics.support.persistence.AnalyticsBaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * One row of table {@code grading_scale}: a grade, its marks range and grade point.
 * The faculty changes boundaries here, not in code (section 7.4).
 */
@Entity
@Table(name = "grading_scale")
public class GradingScale extends AnalyticsBaseEntity {

    @Column(name = "grade", nullable = false, unique = true, length = 5)
    private String grade;

    @Column(name = "min_marks")
    private Integer minMarks;

    @Column(name = "max_marks")
    private Integer maxMarks;

    @Column(name = "grade_point", precision = 3, scale = 1)
    private BigDecimal gradePoint;

    @Column(name = "counts_in_gpa", nullable = false)
    private boolean countsInGpa;

    @Column(name = "passing", nullable = false)
    private boolean passing;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    @Column(name = "description", length = 100)
    private String description;

    protected GradingScale() {
        // for JPA
    }

    public GradeBand toBand() {
        return new GradeBand(grade, minMarks, maxMarks, gradePoint, countsInGpa, passing, sortOrder);
    }

    public String getGrade() {
        return grade;
    }

    public Integer getMinMarks() {
        return minMarks;
    }

    public Integer getMaxMarks() {
        return maxMarks;
    }

    public BigDecimal getGradePoint() {
        return gradePoint;
    }

    public boolean isCountsInGpa() {
        return countsInGpa;
    }

    public boolean isPassing() {
        return passing;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public String getDescription() {
        return description;
    }
}
