package com.university.sfis.result.revision.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RevisionResponse(
        Long id,
        Long resultId,
        Long administratorUserId,
        BigDecimal previousMarks,
        BigDecimal newMarks,
        String previousGrade,
        String newGrade,
        BigDecimal previousGradePoint,
        BigDecimal newGradePoint,
        Long previousGradeScaleId,
        Long newGradeScaleId,
        String reason,
        LocalDateTime revisedAt) {
}
