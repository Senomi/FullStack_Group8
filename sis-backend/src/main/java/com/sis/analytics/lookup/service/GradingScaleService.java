package com.sis.analytics.lookup.service;

import com.sis.analytics.calculation.model.GradeBand;
import com.sis.analytics.calculation.model.GradingScheme;

import java.math.BigDecimal;
import java.util.List;

/**
 * The faculty grading scale, read from Member 04's {@code grading_scale} table.
 * <p>
 * Also offered to Member 03: their GradeCalculator can call {@link #gradeForMarks(int)} instead
 * of reading the table directly (team rule b: call another module's service, never its repository).
 */
public interface GradingScaleService {

    /** The scale as a lookup object, best grade first. */
    GradingScheme currentScheme();

    List<GradeBand> getScale();

    /**
     * Grade for a whole-mark total (CA + final, rounded half up by the caller).
     * With the default scale 74 gives A- (3.7) and 75 gives A (4.0).
     *
     * @throws IllegalArgumentException when no band covers the mark
     */
    GradeBand gradeForMarks(int totalMarks);

    /** Grade point of a grade, or {@code null} for MC. */
    BigDecimal gradePointFor(String grade);
}
