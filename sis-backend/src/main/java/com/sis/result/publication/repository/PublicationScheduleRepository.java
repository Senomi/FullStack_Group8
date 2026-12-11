package com.sis.result.publication.repository;

import com.sis.result.publication.entity.PublicationSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface PublicationScheduleRepository extends JpaRepository<PublicationSchedule, String> {
    List<PublicationSchedule> findByStatusAndPublishAtLessThanEqual(String status, LocalDateTime publishAt);
    List<PublicationSchedule> findByStatus(String status);
    List<PublicationSchedule> findBySubmissionId(String submissionId);
}
