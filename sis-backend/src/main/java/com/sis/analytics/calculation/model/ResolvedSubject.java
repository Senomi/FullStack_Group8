package com.sis.analytics.calculation.model;

import java.math.BigDecimal;

/**
 * The single attempt that counts for a subject after applying the rules of section 8.1.
 *
 * @param rawGrade       grade of the counted attempt as published
 * @param effectiveGrade grade used for GPA (a normal repeat is capped, default C)
 * @param gradePoint     points of the effective grade, {@code null} for MC
 * @param countedInGpa   GPA subject with a grade that counts (MC and non-GPA subjects do not)
 * @param passed         effective grade is a pass (default C- or better)
 * @param repeat         an earlier real attempt (not MC) exists, so this is a normal repeat
 * @param capped         the repeat cap lowered the grade
 * @param medicalResit   earlier sittings were all MC, so this counts as a first attempt
 * @param attempts       number of published sittings of the subject, MC included
 */
public record ResolvedSubject(
        Long subjectId,
        String subjectCode,
        String subjectName,
        int credits,
        int level,
        int semesterNo,
        SubjectStream stream,
        boolean gpaSubject,
        String rawGrade,
        String effectiveGrade,
        BigDecimal gradePoint,
        boolean countedInGpa,
        boolean passed,
        boolean repeat,
        boolean capped,
        boolean medicalResit,
        int attempts,
        BigDecimal marks,
        Long semesterId,
        Long academicYearId) {

    /** Credits multiplied by grade points, or zero when the subject does not count. */
    public BigDecimal weightedPoints() {
        if (!countedInGpa || gradePoint == null) {
            return BigDecimal.ZERO;
        }
        return gradePoint.multiply(BigDecimal.valueOf(credits));
    }
}
