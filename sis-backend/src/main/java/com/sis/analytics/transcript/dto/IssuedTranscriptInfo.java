package com.sis.analytics.transcript.dto;

import com.sis.analytics.transcript.entity.TranscriptRecord;
import com.sis.analytics.transcript.entity.TranscriptStatus;

import java.time.LocalDateTime;

/** Short description of an issued transcript (number, date and status). */
public record IssuedTranscriptInfo(String transcriptNo, LocalDateTime issuedAt, TranscriptStatus status,
                                   LocalDateTime supersededAt) {

    public static IssuedTranscriptInfo from(TranscriptRecord record) {
        return new IssuedTranscriptInfo(record.getTranscriptNo(), record.getIssuedAt(), record.getStatus(),
                record.getSupersededAt());
    }
}
