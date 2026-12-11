package com.sis.result.student.controller;

import com.sis.result.dto.ResultResponse;
import com.sis.result.service.ResultManagementService;
import com.sis.result.student.entity.ExaminationResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/student/results")
public class StudentResultController {
    private final ResultManagementService service;

    public StudentResultController(ResultManagementService service) {
        this.service = service;
    }

    @GetMapping
    public ResultResponse<List<ExaminationResult>> myResults(
            @RequestParam(required = false) Long semesterId,
            @RequestHeader(value = "X-SIS-User-Id", defaultValue = "1") Long studentId) {
        return ResultResponse.ok("Published examination results",
                service.studentResults(studentId, semesterId));
    }

    @GetMapping("/{semesterId}")
    public ResultResponse<List<ExaminationResult>> semesterResults(
            @PathVariable Long semesterId,
            @RequestHeader(value = "X-SIS-User-Id", defaultValue = "1") Long studentId) {
        return ResultResponse.ok("Semester examination results",
                service.studentResults(studentId, semesterId));
    }
}
