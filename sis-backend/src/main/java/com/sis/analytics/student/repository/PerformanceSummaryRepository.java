package com.sis.analytics.student.repository;

import com.sis.analytics.student.entity.PerformanceSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface PerformanceSummaryRepository extends JpaRepository<PerformanceSummary, Long> {

    List<PerformanceSummary> findByStudentIdOrderByAcademicLevelAscSemesterNoAsc(Long studentId);

    List<PerformanceSummary> findByStudentIdIn(Collection<Long> studentIds);

    @Modifying
    @Query("delete from PerformanceSummary p where p.studentId = :studentId")
    int deleteAllForStudent(@Param("studentId") Long studentId);

    @Modifying
    @Query("update PerformanceSummary p set p.stale = true where p.studentId in :studentIds")
    int markStale(@Param("studentIds") Collection<Long> studentIds);
}
