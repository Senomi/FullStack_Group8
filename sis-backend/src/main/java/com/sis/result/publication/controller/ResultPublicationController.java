package com.sis.result.publication.controller;

import com.sis.result.dto.ResultResponse;
import com.sis.result.publication.entity.PublicationSchedule;
import com.sis.result.service.ResultManagementService;
import com.sis.result.submission.entity.ResultSubmission;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/results")
public class ResultPublicationController {
    private final ResultManagementService service;

    public ResultPublicationController(ResultManagementService service) {
        this.service = service;
    }

    @PostMapping("/{id}/schedule")
    public ResultResponse<PublicationSchedule> schedule(@PathVariable String id,
                                                         @RequestBody Map<String, String> body) {
        LocalDateTime publishAt = parse(body == null ? null : body.get("publishAt"));
        return ResultResponse.ok("Publication scheduled", service.schedule(id, publishAt));
    }

    @PutMapping("/{id}/schedule")
    public ResultResponse<PublicationSchedule> reschedule(@PathVariable String id,
                                                           @RequestBody Map<String, String> body) {
        return ResultResponse.ok("Publication rescheduled",
                service.reschedule(id, parse(body == null ? null : body.get("publishAt"))));
    }

    @DeleteMapping("/{id}/schedule")
    public ResultResponse<Void> cancel(@PathVariable String id) {
        service.cancelSchedule(id);
        return ResultResponse.ok("Publication schedule cancelled", null);
    }

    @GetMapping("/schedules")
    public ResultResponse<List<PublicationSchedule>> schedules() {
        return ResultResponse.ok("Scheduled publications", service.schedules());
    }

    @PostMapping("/{id}/publish")
    public ResultResponse<ResultSubmission> publish(@PathVariable String id) {
        return ResultResponse.ok("Results published", service.publish(id));
    }

    private LocalDateTime parse(String value) {
        if (value == null || value.isBlank()) return null;
        return LocalDateTime.parse(value);
    }
}
