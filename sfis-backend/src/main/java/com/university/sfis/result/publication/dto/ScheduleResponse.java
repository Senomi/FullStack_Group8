package com.university.sfis.result.publication.dto;

import com.university.sfis.result.publication.entity.PublicationStatus;
import java.time.OffsetDateTime;

public record ScheduleResponse(
        Long id,
        Long submissionId,
        OffsetDateTime scheduledAt,
        OffsetDateTime publishedAt,
        Long publishedBy,
        PublicationStatus status,
        String administrativeNote) {
}
