package com.university.sfis.result.submission.repository;

import com.university.sfis.result.submission.entity.ResultSubmission;
import com.university.sfis.result.submission.enums.SubmissionStatus;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResultSubmissionRepository extends JpaRepository<ResultSubmission, Long> {

    Page<ResultSubmission> findAllByLecturerUserId(Long lecturerUserId, Pageable pageable);

    @Query("""
            select s from ResultSubmission s
            where s.lecturerUserId = :lecturerId
              and (:courseId is null or s.courseId = :courseId)
              and (:semesterId is null or s.semesterId = :semesterId)
              and (:academicYear is null or s.academicYear = :academicYear)
              and (:examinationType is null or s.examinationType = :examinationType)
              and (:status is null or s.status = :status)
              and (:search is null or lower(s.submissionReference) like lower(concat('%', :search, '%')))
            """)
    Page<ResultSubmission> searchLecturerSubmissions(
            @Param("lecturerId") Long lecturerId,
            @Param("courseId") Long courseId,
            @Param("semesterId") Long semesterId,
            @Param("academicYear") String academicYear,
            @Param("examinationType") String examinationType,
            @Param("status") SubmissionStatus status,
            @Param("search") String search,
            Pageable pageable);

    @Query("""
            select count(s) from ResultSubmission s
            where s.lecturerUserId = :lecturerId and s.status = :status
              and (:academicYear is null or s.academicYear = :academicYear)
              and (:semesterId is null or s.semesterId = :semesterId)
            """)
    long countLecturerStatus(
            @Param("lecturerId") Long lecturerId,
            @Param("status") SubmissionStatus status,
            @Param("academicYear") String academicYear,
            @Param("semesterId") Long semesterId);

    Optional<ResultSubmission> findByIdAndLecturerUserId(Long id, Long lecturerUserId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from ResultSubmission s where s.id = :id")
    Optional<ResultSubmission> findLockedById(@Param("id") Long id);

    List<ResultSubmission> findTop10ByLecturerUserIdOrderBySubmittedAtDesc(Long lecturerUserId);

    List<ResultSubmission> findTop20ByOrderBySubmittedAtDesc();

    List<ResultSubmission> findAllByStatusOrderBySubmittedAtAsc(SubmissionStatus status);

    Page<ResultSubmission> findAllByStatus(SubmissionStatus status, Pageable pageable);

    long countByLecturerUserIdAndStatus(Long lecturerUserId, SubmissionStatus status);

    long countByStatus(SubmissionStatus status);

    boolean existsByCourseIdAndSemesterIdAndAcademicYearAndExaminationTypeAndStatusIn(
            Long courseId, Long semesterId, String academicYear, String examinationType,
            Collection<SubmissionStatus> statuses);
}
