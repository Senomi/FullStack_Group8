package com.sis.result.student.repository;

import com.sis.result.student.entity.ExaminationResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExaminationResultRepository extends JpaRepository<ExaminationResult, String> {
    List<ExaminationResult> findByStudentId(Long studentId);
    List<ExaminationResult> findByStudentIdAndSemesterId(Long studentId, Long semesterId);
    List<ExaminationResult> findBySubjectId(Long subjectId);
    List<ExaminationResult> findBySubmissionId(String submissionId);
}
