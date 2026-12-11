package com.sis.result.revision.repository;

import com.sis.result.revision.entity.ResultRevision;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ResultRevisionRepository extends JpaRepository<ResultRevision, String> {
    List<ResultRevision> findByResultId(String resultId);
}
