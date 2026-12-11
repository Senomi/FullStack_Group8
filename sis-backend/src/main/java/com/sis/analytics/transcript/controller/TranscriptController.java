package com.sis.analytics.transcript.controller;

import com.sis.analytics.report.dto.ReportHistoryResponse;
import com.sis.analytics.report.entity.ReportType;
import com.sis.analytics.report.service.ReportHistoryService;
import com.sis.analytics.support.exception.AnalyticsBadRequestException;
import com.sis.analytics.support.security.AnalyticsAccessGuard;
import com.sis.analytics.support.security.AnalyticsRole;
import com.sis.analytics.support.web.AnalyticsPage;
import com.sis.analytics.support.web.AnalyticsResponse;
import com.sis.analytics.transcript.dto.TranscriptIssueResponse;
import com.sis.analytics.transcript.dto.TranscriptPdf;
import com.sis.analytics.transcript.dto.TranscriptResponse;
import com.sis.analytics.transcript.dto.TranscriptVerifyResponse;
import com.sis.analytics.transcript.service.TranscriptService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Locale;

/**
 * Transcripts and report history (section 8.6). Kept in Member 04's module, as the endpoint
 * list decided, under /api/v1/analytics/students/{studentId}/transcript.
 */
@RestController
@RequestMapping("/api/v1/analytics")
public class TranscriptController {

    private final TranscriptService transcripts;
    private final ReportHistoryService reportHistory;
    private final AnalyticsAccessGuard guard;

    public TranscriptController(TranscriptService transcripts, ReportHistoryService reportHistory,
                                AnalyticsAccessGuard guard) {
        this.transcripts = transcripts;
        this.reportHistory = reportHistory;
        this.guard = guard;
    }

    /** Transcript preview as JSON (a student can only see their own). */
    @GetMapping("/students/{studentId}/transcript")
    @PreAuthorize("hasAnyRole('STUDENT','ADMIN')")
    public AnalyticsResponse<TranscriptResponse> preview(@PathVariable String studentId) {
        Long id = guard.resolveStudentId(studentId, AnalyticsRole.STUDENT, AnalyticsRole.ADMIN);
        return AnalyticsResponse.ok("Transcript preview", transcripts.preview(id));
    }

    /** Transcript PDF: the latest official copy if issued, otherwise a provisional print. */
    @GetMapping("/students/{studentId}/transcript/pdf")
    @PreAuthorize("hasAnyRole('STUDENT','ADMIN')")
    public ResponseEntity<byte[]> pdf(@PathVariable String studentId) {
        Long id = guard.resolveStudentId(studentId, AnalyticsRole.STUDENT, AnalyticsRole.ADMIN);
        TranscriptPdf pdf = transcripts.downloadPdf(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(pdf.fileName()).build().toString())
                .header("X-Transcript-Official", String.valueOf(pdf.official()))
                .body(pdf.content());
    }

    /** Issues an official transcript (stores the record, number and fingerprint). */
    @PostMapping("/students/{studentId}/transcript/generate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AnalyticsResponse<TranscriptIssueResponse>> issue(@PathVariable String studentId) {
        Long id = guard.resolveStudentId(studentId, AnalyticsRole.ADMIN);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(AnalyticsResponse.ok("Transcript issued", transcripts.issue(id)));
    }

    /** PUBLIC: verifies a transcript number. Member 01's SecurityConfig must permit this path. */
    @GetMapping("/transcripts/{transcriptNo}/verify")
    public AnalyticsResponse<TranscriptVerifyResponse> verify(@PathVariable String transcriptNo) {
        TranscriptVerifyResponse result = transcripts.verify(transcriptNo);
        return AnalyticsResponse.ok(result.valid() ? "Transcript is valid" : "Transcript is not valid", result);
    }

    /** Report generation history (transcripts, rankings, Dean's Lists), newest first. */
    @GetMapping("/reports/history")
    @PreAuthorize("hasRole('ADMIN')")
    public AnalyticsResponse<AnalyticsPage<ReportHistoryResponse>> history(
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        guard.requireAnyRole(AnalyticsRole.ADMIN);
        ReportType reportType = null;
        if (type != null && !type.isBlank()) {
            try {
                reportType = ReportType.valueOf(type.trim().toUpperCase(Locale.ROOT).replace('-', '_'));
            } catch (IllegalArgumentException ex) {
                throw new AnalyticsBadRequestException("type must be TRANSCRIPT, RANKING or DEANS_LIST");
            }
        }
        return AnalyticsResponse.ok("Report history", reportHistory.list(reportType, page, size));
    }
}
