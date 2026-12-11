package com.sis.result.submission.repository;

import com.sis.result.submission.entity.ResultSubmission;
import com.sis.result.submission.enums.SubmissionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ResultSubmissionRepository extends JpaRepository<ResultSubmission, String> {
    List<ResultSubmission> findByLecturerId(Long lecturerId);
    List<ResultSubmission> findByStatus(SubmissionStatus status);
    List<ResultSubmission> findBySubjectIdAndSemesterIdAndStatusIn(Long subjectId, Long semesterId, List<SubmissionStatus> statuses);
}
