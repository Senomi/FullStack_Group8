package com.university.sfis.result.student.controller;

import com.university.sfis.common.dto.ApiResponse;
import com.university.sfis.common.dto.PageResponse;
import com.university.sfis.result.student.dto.StudentResultResponse;
import com.university.sfis.result.student.service.StudentResultService;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/student/results")
public class StudentResultController {

    private final StudentResultService studentResultService;

    public StudentResultController(StudentResultService studentResultService) {
        this.studentResultService = studentResultService;
    }

    @GetMapping
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<PageResponse<StudentResultResponse>>> myResults(
            @RequestParam(required = false) Long semesterId,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) String academicYear,
            @RequestParam(required = false) String examinationType,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(studentResultService.myResults(
                semesterId, courseId, academicYear, examinationType, pageable)));
    }

    @GetMapping("/academic-years")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<List<String>>> academicYears() {
        return ResponseEntity.ok(ApiResponse.ok(studentResultService.academicYears()));
    }

    @GetMapping("/records/{id}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<StudentResultResponse>> result(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(studentResultService.result(id)));
    }

    @GetMapping("/{semesterId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<PageResponse<StudentResultResponse>>> semesterResults(
            @PathVariable Long semesterId, Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(
                studentResultService.semesterResults(semesterId, pageable)));
    }
}
