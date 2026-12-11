package com.sis.analytics.student.dto;

import com.sis.analytics.calculation.model.DegreeClass;
import com.sis.analytics.integration.port.dto.StudentStatus;
import com.sis.analytics.ranking.dto.RankPosition;

import java.math.BigDecimal;

/**
 * Student dashboard header: overall CGPA, credits, class and current rank.
 *
 * @param currentRank rank in the batch from the latest generated ranking, {@code null} if none yet
 */
public record StudentSummaryResponse(
        Long studentId,
        String registrationNo,
        String fullName,
        String programme,
        Integer intakeYear,
        StudentStatus status,
        BigDecimal cgpa,
        int gpaCredits,
        int creditsEarned,
        DegreeClass degreeClass,
        String degreeClassLabel,
        BigDecimal computerScienceGpa,
        BigDecimal electronicsGpa,
        int semestersWithResults,
        int subjectsCounted,
        RankPosition currentRank) {
}
