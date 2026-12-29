package com.university.sfis.result.publication.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.OffsetDateTime;

public record ScheduleRequest(
        @NotNull @Future OffsetDateTime scheduledAt,
        @Size(max = 1000) String administrativeNote) {
}
