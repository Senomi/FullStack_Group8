package com.university.sfis.common.util;

/**
 * Grade helpers shared by the result and analytics modules.
 *
 * <p>Business rule: grade boundaries and grade points come from the grading_scale table,
 * never from hard-coded constants. Members 03 and 04 own the implementations.</p>
 */
public final class GradeUtil {

    private GradeUtil() {
    }

    // TODO(Member 03 / Member 04): implement marks -> grade and grade -> point lookups
    // using BigDecimal + RoundingMode.HALF_UP and the grading_scale table.
}
