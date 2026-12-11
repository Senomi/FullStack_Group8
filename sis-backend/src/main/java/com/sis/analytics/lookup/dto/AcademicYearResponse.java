package com.sis.analytics.lookup.dto;

import com.sis.analytics.integration.port.dto.AcademicYearInfo;

import java.time.LocalDate;

/** An academic year for dropdowns. */
public record AcademicYearResponse(Long id, String name, LocalDate startDate, LocalDate endDate, boolean current) {

    public static AcademicYearResponse from(AcademicYearInfo year) {
        return new AcademicYearResponse(year.id(), year.name(), year.startDate(), year.endDate(), year.current());
    }
}
