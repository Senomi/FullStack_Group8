package com.sis.analytics.deanslist.dto;

import jakarta.validation.constraints.NotNull;

/** Body of the generate call: {"academicYearId": 2}. */
public record GenerateDeansListRequest(@NotNull(message = "academicYearId is required") Long academicYearId) {
}
