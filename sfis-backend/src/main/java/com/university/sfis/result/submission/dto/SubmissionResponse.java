package com.university.sfis.result.submission.dto;

import com.university.sfis.result.submission.enums.SubmissionStatus;
import java.time.LocalDateTime;

public record SubmissionResponse(
        Long id,
        String submissionReference,
        Long lecturerUserId,
        Long courseId,
        Long semesterId,
        String academicYear,
        String examinationType,
        int totalRecords,
        SubmissionStatus status,
        LocalDateTime submittedAt) {
}
