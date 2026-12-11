package com.sis.analytics.deanslist.dto;

import java.math.BigDecimal;

/** A listed student, ordered by year GPA (ties share a position). */
public record DeansListEntryResponse(
        int position,
        Long studentId,
        String registrationNo,
        String fullName,
        Integer intakeYear,
        int studyYear,
        BigDecimal yearGpa,
        int credits) {
}
