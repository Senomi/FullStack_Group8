package com.sis.analytics.lookup.controller;

import com.sis.analytics.lookup.dto.AcademicYearResponse;
import com.sis.analytics.lookup.dto.BatchResponse;
import com.sis.analytics.lookup.dto.GradingScaleResponse;
import com.sis.analytics.lookup.dto.LookupStudentResponse;
import com.sis.analytics.lookup.service.LookupService;
import com.sis.analytics.support.security.AnalyticsAccessGuard;
import com.sis.analytics.support.security.AnalyticsRole;
import com.sis.analytics.support.web.AnalyticsResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Dropdown data for the analytics pages. */
@RestController
@RequestMapping("/api/v1/analytics/lookups")
public class LookupController {

    private final LookupService service;
    private final AnalyticsAccessGuard guard;

    public LookupController(LookupService service, AnalyticsAccessGuard guard) {
        this.service = service;
        this.guard = guard;
    }

    /** Grade to grade point table. */
    @GetMapping("/grading-scale")
    @PreAuthorize("hasAnyRole('STUDENT','LECTURER','ADMIN')")
    public AnalyticsResponse<List<GradingScaleResponse>> gradingScale() {
        guard.requireAnyRole(AnalyticsRole.STUDENT, AnalyticsRole.LECTURER, AnalyticsRole.ADMIN);
        return AnalyticsResponse.ok("Grading scale", service.gradingScale());
    }

    /** Intake years, newest first. */
    @GetMapping("/batches")
    @PreAuthorize("hasAnyRole('LECTURER','ADMIN')")
    public AnalyticsResponse<List<BatchResponse>> batches() {
        guard.requireAnyRole(AnalyticsRole.LECTURER, AnalyticsRole.ADMIN);
        return AnalyticsResponse.ok("Batches", service.batches());
    }

    /** Academic years, newest first. */
    @GetMapping("/academic-years")
    @PreAuthorize("hasAnyRole('STUDENT','LECTURER','ADMIN')")
    public AnalyticsResponse<List<AcademicYearResponse>> academicYears() {
        guard.requireAnyRole(AnalyticsRole.STUDENT, AnalyticsRole.LECTURER, AnalyticsRole.ADMIN);
        return AnalyticsResponse.ok("Academic years", service.academicYears());
    }

    /** Lightweight student list; optional batch and search text. */
    @GetMapping("/students")
    @PreAuthorize("hasAnyRole('LECTURER','ADMIN')")
    public AnalyticsResponse<List<LookupStudentResponse>> students(@RequestParam(required = false) Integer batch,
                                                                   @RequestParam(required = false) String q) {
        guard.requireAnyRole(AnalyticsRole.LECTURER, AnalyticsRole.ADMIN);
        return AnalyticsResponse.ok("Students", service.students(batch, q));
    }
}
