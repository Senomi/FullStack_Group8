package com.sis.analytics.deanslist.dto;

import com.sis.analytics.deanslist.entity.ExclusionReason;

import java.math.BigDecimal;
import java.util.List;

/** A student who missed the Dean's List, with every reason code that applied. */
public record ExcludedStudentResponse(
        Long studentId,
        String registrationNo,
        String fullName,
        Integer intakeYear,
        int studyYear,
        BigDecimal yearGpa,
        int credits,
        List<ExclusionReason> reasons) {
}
