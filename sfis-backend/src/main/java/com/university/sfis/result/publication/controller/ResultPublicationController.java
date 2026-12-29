package com.university.sfis.result.publication.controller;

import com.university.sfis.common.dto.ApiResponse;
import com.university.sfis.result.publication.dto.ScheduleRequest;
import com.university.sfis.result.publication.dto.ScheduleResponse;
import com.university.sfis.result.publication.service.ResultPublicationService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/results")
public class ResultPublicationController {

    private final ResultPublicationService publicationService;

    public ResultPublicationController(ResultPublicationService publicationService) {
        this.publicationService = publicationService;
    }

    @GetMapping("/schedules")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<ScheduleResponse>>> schedules() {
        return ResponseEntity.ok(ApiResponse.ok(publicationService.schedules()));
    }

    @PostMapping("/{id}/schedule")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ScheduleResponse>> schedule(
            @PathVariable Long id, @Valid @RequestBody ScheduleRequest request) {
        return ResponseEntity.status(201).body(ApiResponse.ok("Publication scheduled",
                publicationService.schedule(id, request)));
    }

    @PutMapping("/{id}/schedule")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ScheduleResponse>> reschedule(
            @PathVariable Long id, @Valid @RequestBody ScheduleRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Publication rescheduled",
                publicationService.reschedule(id, request)));
    }

    @DeleteMapping("/{id}/schedule")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> cancel(@PathVariable Long id) {
        publicationService.cancel(id);
        return ResponseEntity.ok(ApiResponse.ok("Publication schedule cancelled", null));
    }

    @PostMapping("/{id}/publish")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ScheduleResponse>> publish(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Examination results published",
                publicationService.publishNow(id)));
    }
}
