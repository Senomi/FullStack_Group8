package com.sis.analytics.admin.controller;

import com.sis.analytics.admin.dto.AdminGradeDistributionResponse;
import com.sis.analytics.admin.dto.OverviewResponse;
import com.sis.analytics.admin.dto.SubjectPerformanceResponse;
import com.sis.analytics.admin.service.AdminAnalyticsService;
import com.sis.analytics.calculation.model.SubjectStream;
import com.sis.analytics.support.exception.AnalyticsBadRequestException;
import com.sis.analytics.support.security.AnalyticsAccessGuard;
import com.sis.analytics.support.security.AnalyticsRole;
import com.sis.analytics.support.web.AnalyticsResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** University-level analytics (section 8.3). */
@RestController
@RequestMapping("/api/v1/analytics/admin")
public class AdminAnalyticsController {

    private final AdminAnalyticsService service;
    private final AnalyticsAccessGuard guard;

    public AdminAnalyticsController(AdminAnalyticsService service, AnalyticsAccessGuard guard) {
        this.service = service;
        this.guard = guard;
    }

    /** KPIs: student counts, average CGPA, pass rate, class distribution, per-batch figures. */
    @GetMapping("/overview")
    @PreAuthorize("hasRole('ADMIN')")
    public AnalyticsResponse<OverviewResponse> overview() {
        guard.requireAnyRole(AnalyticsRole.ADMIN);
        return AnalyticsResponse.ok("University overview", service.getOverview());
    }

    /**
     * Grade distribution with optional filters: batch (intake year), academicYearId,
     * year (year of study 1 to 4), stream (CS, ELECTRONICS or COMMON) and subjectCode.
     */
    @GetMapping("/grade-distribution")
    @PreAuthorize("hasRole('ADMIN')")
    public AnalyticsResponse<AdminGradeDistributionResponse> gradeDistribution(
            @RequestParam(required = false) Integer batch,
            @RequestParam(required = false) Long academicYearId,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) String stream,
            @RequestParam(required = false) String subjectCode) {
        guard.requireAnyRole(AnalyticsRole.ADMIN);
        SubjectStream parsed = null;
        if (stream != null && !stream.isBlank()) {
            try {
                parsed = SubjectStream.fromFilterValue(stream);
            } catch (IllegalArgumentException ex) {
                throw new AnalyticsBadRequestException("stream must be CS, ELECTRONICS or COMMON");
            }
        }
        return AnalyticsResponse.ok("Grade distribution",
                service.getGradeDistribution(batch, academicYearId, year, parsed, subjectCode));
    }

    /** Pass rate, mean, median and grade spread of one subject. */
    @GetMapping("/subjects/{subjectCode}/performance")
    @PreAuthorize("hasAnyRole('ADMIN','LECTURER')")
    public AnalyticsResponse<SubjectPerformanceResponse> subjectPerformance(
            @PathVariable String subjectCode,
            @RequestParam(required = false) Long academicYearId,
            @RequestParam(required = false) Long semesterId) {
        guard.requireAnyRole(AnalyticsRole.ADMIN, AnalyticsRole.LECTURER);
        return AnalyticsResponse.ok("Subject performance",
                service.getSubjectPerformance(subjectCode, academicYearId, semesterId));
    }
}
