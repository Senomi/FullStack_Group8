package com.sis.analytics.transcript.repository;

import com.sis.analytics.transcript.entity.TranscriptRecord;
import com.sis.analytics.transcript.entity.TranscriptStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TranscriptRecordRepository extends JpaRepository<TranscriptRecord, Long> {

    Optional<TranscriptRecord> findByTranscriptNo(String transcriptNo);

    Optional<TranscriptRecord> findFirstByStudentIdOrderByIssuedAtDescIdDesc(Long studentId);

    Optional<TranscriptRecord> findFirstByStudentIdAndStatusOrderByIssuedAtDescIdDesc(Long studentId, TranscriptStatus status);

    List<TranscriptRecord> findByStudentIdAndStatus(Long studentId, TranscriptStatus status);
}
