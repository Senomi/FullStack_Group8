package com.sis.analytics.calculation;

import com.sis.analytics.calculation.model.GradeBand;
import com.sis.analytics.calculation.model.GradingScheme;

import java.math.BigDecimal;

/**
 * Grade to grade point, using the grading scale table, plus the repeat cap
 * (a normal repeat is capped at C = 2.0 by default, section 6.7 / 8.1).
 */
public class GradePointCalculator {

    private final GradingScheme scheme;
    private final GradeBand repeatCap;

    public GradePointCalculator(GradingScheme scheme, String repeatCapGrade) {
        this.scheme = scheme;
        this.repeatCap = scheme.require(repeatCapGrade);
        if (!repeatCap.hasPoints()) {
            throw new IllegalArgumentException("Repeat cap grade '" + repeatCapGrade + "' must carry grade points");
        }
    }

    public GradingScheme scheme() {
        return scheme;
    }

    /** Grade point of a grade, or {@code null} for MC and unknown grades. */
    public BigDecimal pointsFor(String grade) {
        return scheme.pointsFor(grade);
    }

    /**
     * Grade used for GPA. A normal repeat with more points than the cap grade is lowered
     * to the cap grade; any other grade is returned unchanged.
     */
    public String effectiveGrade(String rawGrade, boolean normalRepeat) {
        String grade = GradingScheme.normalise(rawGrade);
        if (!normalRepeat) {
            return grade;
        }
        BigDecimal points = scheme.pointsFor(grade);
        if (points != null && points.compareTo(repeatCap.gradePoint()) > 0) {
            return repeatCap.grade();
        }
        return grade;
    }

    public String repeatCapGrade() {
        return repeatCap.grade();
    }

    public BigDecimal repeatCapPoints() {
        return repeatCap.gradePoint();
    }
}
