package com.university.sfis.result.student.repository;

import com.university.sfis.result.student.entity.ExaminationResult;
import com.university.sfis.result.submission.enums.SubmissionStatus;
import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ExaminationResultRepository extends JpaRepository<ExaminationResult, Long> {

    Page<ExaminationResult> findAllByStudentIdAndSubmission_Status(
            Long studentId, SubmissionStatus status, Pageable pageable);

    Page<ExaminationResult> findAllByStudentIdAndSemesterIdAndSubmission_Status(
            Long studentId, Long semesterId, SubmissionStatus status, Pageable pageable);

    Optional<ExaminationResult> findByIdAndStudentIdAndSubmission_Status(
            Long id, Long studentId, SubmissionStatus status);

    @Query("""
            select r from ExaminationResult r
            where r.studentId = :studentId
              and r.submission.status = :status
              and (:semesterId is null or r.semesterId = :semesterId)
              and (:courseId is null or r.courseId = :courseId)
              and (:academicYear is null or r.academicYear = :academicYear)
              and (:examinationType is null or r.examinationType = :examinationType)
            """)
    Page<ExaminationResult> searchPublished(
            @Param("studentId") Long studentId,
            @Param("status") SubmissionStatus status,
            @Param("semesterId") Long semesterId,
            @Param("courseId") Long courseId,
            @Param("academicYear") String academicYear,
            @Param("examinationType") String examinationType,
            Pageable pageable);

    List<ExaminationResult> findAllBySubmissionIdOrderByRegistrationNumber(Long submissionId);

    long countBySubmissionId(Long submissionId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from ExaminationResult r where r.id = :id")
    Optional<ExaminationResult> findLockedById(@Param("id") Long id);

    @Query("""
            select distinct r.academicYear from ExaminationResult r
            where r.studentId = :studentId and r.submission.status = :status
            order by r.academicYear desc
            """)
    List<String> findPublishedAcademicYears(@Param("studentId") Long studentId,
                                            @Param("status") SubmissionStatus status);

    boolean existsByRegistrationNumberAndCourseIdAndSemesterIdAndAcademicYearAndExaminationTypeAndSubmission_StatusIn(
            String registrationNumber, Long courseId, Long semesterId, String academicYear,
            String examinationType, Collection<SubmissionStatus> statuses);
}
