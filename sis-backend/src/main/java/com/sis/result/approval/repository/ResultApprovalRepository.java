package com.sis.result.approval.repository;

import com.sis.result.approval.entity.ResultApproval;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ResultApprovalRepository extends JpaRepository<ResultApproval, String> {
    List<ResultApproval> findBySubmissionId(String submissionId);
}
