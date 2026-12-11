package com.sis.analytics.deanslist.controller;

import com.sis.analytics.deanslist.dto.DeansListGenerationResponse;
import com.sis.analytics.deanslist.dto.DeansListResponse;
import com.sis.analytics.deanslist.dto.ExcludedListResponse;
import com.sis.analytics.deanslist.dto.GenerateDeansListRequest;
import com.sis.analytics.deanslist.dto.MyDeansListResponse;
import com.sis.analytics.deanslist.service.DeansListService;
import com.sis.analytics.support.security.AnalyticsAccessGuard;
import com.sis.analytics.support.security.AnalyticsRole;
import com.sis.analytics.support.web.AnalyticsResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Year-wise Dean's List (section 8.5). */
@RestController
@RequestMapping("/api/v1/analytics/deans-list")
public class DeansListController {

    private final DeansListService service;
    private final AnalyticsAccessGuard guard;

    public DeansListController(DeansListService service, AnalyticsAccessGuard guard) {
        this.service = service;
        this.guard = guard;
    }

    /**
     * Current list. {@code academicYearId} defaults to the most recently generated year;
     * {@code year} filters by year of study (1 to 4).
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','LECTURER','STUDENT')")
    public AnalyticsResponse<DeansListResponse> list(@RequestParam(required = false) Long academicYearId,
                                                     @RequestParam(required = false) Integer year) {
        guard.requireAnyRole(AnalyticsRole.ADMIN, AnalyticsRole.LECTURER, AnalyticsRole.STUDENT);
        return AnalyticsResponse.ok("Dean's List", service.getList(academicYearId, year));
    }

    /** Generates (or regenerates) the list of an academic year. Body: {"academicYearId": 2}. */
    @PostMapping("/generate")
    @PreAuthorize("hasRole('ADMIN')")
    public AnalyticsResponse<DeansListGenerationResponse> generate(@Valid @RequestBody GenerateDeansListRequest request) {
        guard.requireAnyRole(AnalyticsRole.ADMIN);
        return AnalyticsResponse.ok("Dean's List generated", service.generate(request.academicYearId()));
    }

    /** Students excluded from the list and why. */
    @GetMapping("/{academicYearId}/excluded")
    @PreAuthorize("hasRole('ADMIN')")
    public AnalyticsResponse<ExcludedListResponse> excluded(@PathVariable Long academicYearId) {
        guard.requireAnyRole(AnalyticsRole.ADMIN);
        return AnalyticsResponse.ok("Excluded students", service.getExcluded(academicYearId));
    }

    /** Is the logged-in student on any Dean's List? */
    @GetMapping("/my")
    @PreAuthorize("hasRole('STUDENT')")
    public AnalyticsResponse<MyDeansListResponse> mine() {
        Long studentId = guard.requireOwnStudentId();
        return AnalyticsResponse.ok("My Dean's List status", service.getMine(studentId));
    }
}
