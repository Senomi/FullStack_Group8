package com.sis.analytics.calculation.model;

import java.math.BigDecimal;
import java.util.List;

/**
 * The default scale from section 7.4 of the business-logic guide.
 * <p>
 * The live scale is read from the {@code grading_scale} table. This copy is used only by
 * unit tests, the mock data set, and as a logged fallback while the table is still empty.
 * The future V400 seed migration must insert exactly these rows.
 */
public final class DefaultGradingScheme {

    private DefaultGradingScheme() {
    }

    public static List<GradeBand> bands() {
        return List.of(
                band("A+", 85, 100, "4.0", true, true, 1),
                band("A", 75, 84, "4.0", true, true, 2),
                band("A-", 70, 74, "3.7", true, true, 3),
                band("B+", 65, 69, "3.3", true, true, 4),
                band("B", 60, 64, "3.0", true, true, 5),
                band("B-", 55, 59, "2.7", true, true, 6),
                band("C+", 50, 54, "2.3", true, true, 7),
                band("C", 45, 49, "2.0", true, true, 8),
                band("C-", 40, 44, "1.7", true, true, 9),
                band("D+", 35, 39, "1.3", true, false, 10),
                band("D", 30, 34, "1.0", true, false, 11),
                band("E", 0, 29, "0.0", true, false, 12),
                // Absent: 0.0 and counts as a failed attempt.
                band("AB", null, null, "0.0", true, false, 13),
                // Medical: not counted in GPA until the subject is sat.
                band("MC", null, null, null, false, false, 14));
    }

    public static GradingScheme scheme() {
        return new GradingScheme(bands());
    }

    private static GradeBand band(String grade, Integer min, Integer max, String points,
                                  boolean countsInGpa, boolean passing, int order) {
        return new GradeBand(grade, min, max, points == null ? null : new BigDecimal(points),
                countsInGpa, passing, order);
    }
}
