package com.university.sfis.result.revision.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ReviseRequest(
        @DecimalMin("0.00") BigDecimal marks,
        @NotBlank @Size(min = 5, max = 1000) String reason) {
}
