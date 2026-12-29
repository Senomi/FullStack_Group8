package com.university.sfis.result.student.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record StudentResultResponse(
        Long id,
        Long courseId,
        Long semesterId,
        String academicYear,
        String examinationType,
        BigDecimal marks,
        String grade,
        BigDecimal gradePoint,
        OffsetDateTime publicationDate) {
}
