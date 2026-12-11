package com.sis.analytics.ranking.controller;

import com.sis.analytics.calculation.model.SubjectStream;
import com.sis.analytics.ranking.dto.GenerateRankingRequest;
import com.sis.analytics.ranking.dto.MyRankResponse;
import com.sis.analytics.ranking.dto.RankingGenerationResponse;
import com.sis.analytics.ranking.dto.RankingResponse;
import com.sis.analytics.ranking.dto.TopPerformerResponse;
import com.sis.analytics.ranking.service.RankingService;
import com.sis.analytics.support.exception.AnalyticsBadRequestException;
import com.sis.analytics.support.security.AnalyticsAccessGuard;
import com.sis.analytics.support.security.AnalyticsRole;
import com.sis.analytics.support.web.AnalyticsResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Batch rankings and top performers (section 8.4). */
@RestController
@RequestMapping("/api/v1/analytics/rankings")
public class RankingController {

    private static final AnalyticsRole[] EVERYONE = {AnalyticsRole.ADMIN, AnalyticsRole.LECTURER, AnalyticsRole.STUDENT};

    private final RankingService service;
    private final AnalyticsAccessGuard guard;

    public RankingController(RankingService service, AnalyticsAccessGuard guard) {
        this.service = service;
        this.guard = guard;
    }

    /** Full batch ranking from the latest snapshot. */
    @GetMapping("/batches/{intakeYear}")
    @PreAuthorize("hasAnyRole('ADMIN','LECTURER','STUDENT')")
    public AnalyticsResponse<RankingResponse> batchRanking(@PathVariable int intakeYear,
                                                           @RequestParam(defaultValue = "0") int page,
                                                           @RequestParam(defaultValue = "50") int size) {
        guard.requireAnyRole(EVERYONE);
        return AnalyticsResponse.ok("Batch ranking", service.getBatchRanking(intakeYear, page, size));
    }

    /** Top N of the batch (default from app.ranking.top-n). */
    @GetMapping("/batches/{intakeYear}/top")
    @PreAuthorize("hasAnyRole('ADMIN','LECTURER','STUDENT')")
    public AnalyticsResponse<TopPerformerResponse> top(@PathVariable int intakeYear,
                                                       @RequestParam(required = false) Integer limit) {
        guard.requireAnyRole(EVERYONE);
        return AnalyticsResponse.ok("Batch top performers", service.getTop(intakeYear, limit));
    }

    /** Top N of the Computer Science (CS) or Electronics stream. */
    @GetMapping("/batches/{intakeYear}/streams/{stream}/top")
    @PreAuthorize("hasAnyRole('ADMIN','LECTURER','STUDENT')")
    public AnalyticsResponse<TopPerformerResponse> streamTop(@PathVariable int intakeYear,
                                                             @PathVariable String stream,
                                                             @RequestParam(required = false) Integer limit) {
        guard.requireAnyRole(EVERYONE);
        SubjectStream parsed;
        try {
            parsed = SubjectStream.fromGpaPathValue(stream);
        } catch (IllegalArgumentException ex) {
            throw new AnalyticsBadRequestException(ex.getMessage());
        }
        return AnalyticsResponse.ok("Stream top performers", service.getStreamTop(intakeYear, parsed, limit));
    }

    /** (Re)generates and stores the ranking snapshot of a batch. Body is optional: {"asOf": "..."}. */
    @PostMapping("/batches/{intakeYear}/generate")
    @PreAuthorize("hasRole('ADMIN')")
    public AnalyticsResponse<RankingGenerationResponse> generate(@PathVariable int intakeYear,
                                                                 @RequestBody(required = false) GenerateRankingRequest request) {
        guard.requireAnyRole(AnalyticsRole.ADMIN);
        return AnalyticsResponse.ok("Ranking generated",
                service.generate(intakeYear, request == null ? null : request.asOf()));
    }

    /** The logged-in student's rank in their batch. */
    @GetMapping("/my")
    @PreAuthorize("hasRole('STUDENT')")
    public AnalyticsResponse<MyRankResponse> myRank() {
        Long studentId = guard.requireOwnStudentId();
        return AnalyticsResponse.ok("My rank", service.getMyRank(studentId));
    }
}
