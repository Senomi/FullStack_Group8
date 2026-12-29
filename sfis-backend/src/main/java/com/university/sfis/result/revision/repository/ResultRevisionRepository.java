package com.university.sfis.result.revision.repository;

import com.university.sfis.result.revision.entity.ResultRevision;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResultRevisionRepository extends JpaRepository<ResultRevision, Long> {

    List<ResultRevision> findAllByExaminationResultIdOrderByRevisedAtAsc(Long resultId);

    List<ResultRevision> findAllByExaminationResult_Submission_IdOrderByRevisedAtAsc(
            Long submissionId);
}
