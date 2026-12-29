package com.university.sfis.result.upload.repository;

import com.university.sfis.result.upload.entity.ResultUpload;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.university.sfis.result.upload.entity.UploadStatus;

public interface ResultUploadRepository extends JpaRepository<ResultUpload, Long> {

    Optional<ResultUpload> findByIdAndLecturerUserId(Long id, Long lecturerUserId);

    long countByLecturerUserId(Long lecturerUserId);

    @Query("""
            select count(u) from ResultUpload u
            where u.lecturerUserId = :lecturerId
              and (:status is null or u.status = :status)
              and (:academicYear is null or u.academicYear = :academicYear)
              and (:semesterId is null or u.semesterId = :semesterId)
            """)
    long countLecturerUploads(
            @Param("lecturerId") Long lecturerId,
            @Param("status") UploadStatus status,
            @Param("academicYear") String academicYear,
            @Param("semesterId") Long semesterId);

    @Query("""
            select count(u) from ResultUpload u
            where u.lecturerUserId = :lecturerId
              and u.status in :statuses
              and (:academicYear is null or u.academicYear = :academicYear)
              and (:semesterId is null or u.semesterId = :semesterId)
            """)
    long countLecturerUploadsByStatuses(
            @Param("lecturerId") Long lecturerId,
            @Param("statuses") java.util.Collection<UploadStatus> statuses,
            @Param("academicYear") String academicYear,
            @Param("semesterId") Long semesterId);
}
