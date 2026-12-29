package com.university.sfis.result.submission.repository;

import com.university.sfis.result.submission.entity.ResultSubmissionHistory;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResultSubmissionHistoryRepository
        extends JpaRepository<ResultSubmissionHistory, Long> {

    List<ResultSubmissionHistory> findAllBySubmissionIdOrderByChangedAtAsc(Long submissionId);
}
