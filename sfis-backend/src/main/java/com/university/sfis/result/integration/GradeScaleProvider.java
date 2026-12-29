package com.university.sfis.result.integration;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Port to the university's authoritative, versioned grading-scale configuration.
 */
public interface GradeScaleProvider {

    Optional<GradeResult> calculate(Long courseId, String academicYear, BigDecimal marks);
}
