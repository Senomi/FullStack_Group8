package com.university.sfis.result.student.service;

import com.university.sfis.common.dto.PageResponse;
import com.university.sfis.result.student.dto.StudentResultResponse;
import java.util.List;
import org.springframework.data.domain.Pageable;

public interface StudentResultService {

    PageResponse<StudentResultResponse> myResults(
            Long semesterId, Long courseId, String academicYear,
            String examinationType, Pageable pageable);

    PageResponse<StudentResultResponse> semesterResults(Long semesterId, Pageable pageable);

    StudentResultResponse result(Long resultId);

    List<String> academicYears();
}
