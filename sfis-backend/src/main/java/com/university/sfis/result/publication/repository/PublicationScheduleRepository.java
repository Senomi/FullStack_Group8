package com.university.sfis.result.publication.repository;

import com.university.sfis.result.publication.entity.PublicationSchedule;
import com.university.sfis.result.publication.entity.PublicationStatus;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PublicationScheduleRepository extends JpaRepository<PublicationSchedule, Long> {

    Optional<PublicationSchedule> findBySubmissionId(Long submissionId);

    List<PublicationSchedule> findAllByStatusOrderByScheduledAtAsc(PublicationStatus status);

    List<PublicationSchedule> findAllByStatusAndScheduledAtLessThanEqual(
            PublicationStatus status, LocalDateTime scheduledAt);

    List<PublicationSchedule> findTop20ByOrderByCreatedAtDesc();

    List<PublicationSchedule> findAllByOrderByCreatedAtDesc();

    long countByStatus(PublicationStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from PublicationSchedule p join fetch p.submission where p.id = :id")
    Optional<PublicationSchedule> findLockedById(@Param("id") Long id);
}
