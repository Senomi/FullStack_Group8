package com.university.sfis.result.approval.repository;

import com.university.sfis.result.approval.entity.ResultApproval;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResultApprovalRepository extends JpaRepository<ResultApproval, Long> {

    List<ResultApproval> findAllBySubmissionIdOrderByDecisionAtDesc(Long submissionId);

    List<ResultApproval> findTop50ByOrderByDecisionAtDesc();

    boolean existsBySubmissionId(Long submissionId);
}
