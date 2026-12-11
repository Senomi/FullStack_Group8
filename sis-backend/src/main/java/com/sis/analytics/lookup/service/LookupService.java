package com.sis.analytics.lookup.service;

import com.sis.analytics.lookup.dto.AcademicYearResponse;
import com.sis.analytics.lookup.dto.BatchResponse;
import com.sis.analytics.lookup.dto.GradingScaleResponse;
import com.sis.analytics.lookup.dto.LookupStudentResponse;

import java.util.List;

/** Small lists for the analytics pages' dropdowns. */
public interface LookupService {

    List<GradingScaleResponse> gradingScale();

    List<BatchResponse> batches();

    List<AcademicYearResponse> academicYears();

    /** Students, optionally of one batch and/or matching a name or registration number fragment. */
    List<LookupStudentResponse> students(Integer intakeYear, String query);
}
