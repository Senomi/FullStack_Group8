package com.sis.analytics.calculation;

import com.sis.analytics.calculation.model.GpaFigure;
import com.sis.analytics.calculation.model.ResolvedSubject;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;

/**
 * The one weighted-average formula used everywhere (section 8.2):
 * {@code sum(credit x grade point) / sum(credit)}, rounded once to 2 decimals, half up.
 * BigDecimal only, never float or double.
 */
public final class GpaMath {

    public static final int GPA_SCALE = 2;

    private GpaMath() {
    }

    /** Weighted average of the subjects that count in GPA; other subjects are skipped. */
    public static GpaFigure weightedAverage(Collection<ResolvedSubject> subjects) {
        int credits = 0;
        BigDecimal points = BigDecimal.ZERO;
        for (ResolvedSubject subject : subjects) {
            if (!subject.countedInGpa() || subject.gradePoint() == null) {
                continue;
            }
            credits += subject.credits();
            points = points.add(subject.weightedPoints());
        }
        return figure(points, credits);
    }

    /** Builds a figure from a points total; the division is the only rounding step. */
    public static GpaFigure figure(BigDecimal gradePoints, int credits) {
        BigDecimal total = gradePoints == null ? BigDecimal.ZERO : gradePoints;
        if (credits <= 0) {
            return new GpaFigure(null, 0, total);
        }
        BigDecimal gpa = total.divide(BigDecimal.valueOf(credits), GPA_SCALE, RoundingMode.HALF_UP);
        return new GpaFigure(gpa, credits, total);
    }

    /** Rounds a mean or difference for display (2 decimals, half up). */
    public static BigDecimal round(BigDecimal value) {
        return value == null ? null : value.setScale(GPA_SCALE, RoundingMode.HALF_UP);
    }
}
