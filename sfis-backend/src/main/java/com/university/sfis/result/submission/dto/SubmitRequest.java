package com.university.sfis.result.submission.dto;

import jakarta.validation.constraints.NotNull;

public record SubmitRequest(@NotNull Long uploadId) {
}
