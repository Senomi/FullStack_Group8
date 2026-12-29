package com.university.sfis.result.revision.controller;

import com.university.sfis.common.dto.ApiResponse;
import com.university.sfis.result.revision.dto.ReviseRequest;
import com.university.sfis.result.revision.dto.RevisionResponse;
import com.university.sfis.result.revision.service.ResultRevisionService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/results")
public class ResultRevisionController {

    private final ResultRevisionService revisionService;

    public ResultRevisionController(ResultRevisionService revisionService) {
        this.revisionService = revisionService;
    }

    @GetMapping("/{id}/revisions")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<RevisionResponse>>> history(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(revisionService.historyForSubmission(id)));
    }

    @PostMapping("/{id}/revise")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<RevisionResponse>> revise(
            @PathVariable Long id, @Valid @RequestBody ReviseRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Published result revised",
                revisionService.revise(id, request)));
    }
}
