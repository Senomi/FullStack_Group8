package com.sis.analytics.deanslist.repository;

import com.sis.analytics.deanslist.entity.DeansListRecord;
import com.sis.analytics.deanslist.entity.DeansListStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface DeansListRecordRepository extends JpaRepository<DeansListRecord, Long> {

    /** Highest version of an academic year (any row of it). */
    Optional<DeansListRecord> findFirstByAcademicYearIdOrderByVersionDesc(Long academicYearId);

    /** Any row of the most recently generated current list, whatever the year. */
    Optional<DeansListRecord> findFirstByCurrentVersionTrueOrderByGeneratedAtDescIdDesc();

    List<DeansListRecord> findByAcademicYearIdAndCurrentVersionTrueAndStatusOrderByListPositionAscIdAsc(
            Long academicYearId, DeansListStatus status);

    List<DeansListRecord> findByAcademicYearIdAndCurrentVersionTrueAndStatusOrderByYearGpaDescIdAsc(
            Long academicYearId, DeansListStatus status);

    List<DeansListRecord> findByStudentIdAndCurrentVersionTrue(Long studentId);

    @Modifying
    @Query("update DeansListRecord d set d.currentVersion = false "
            + "where d.academicYearId = :academicYearId and d.currentVersion = true")
    int retireCurrentVersion(@Param("academicYearId") Long academicYearId);

    @Modifying
    @Query("update DeansListRecord d set d.stale = true "
            + "where d.currentVersion = true and d.academicYearId in :academicYearIds")
    int markStale(@Param("academicYearIds") Collection<Long> academicYearIds);
}
