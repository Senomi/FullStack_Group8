package com.university.sfis.result.approval.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RejectionRequest(
        @NotBlank @Size(min = 5, max = 1000) String reason) {
}
