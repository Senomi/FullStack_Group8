package com.university.sfis.result.approval.dto;

import jakarta.validation.constraints.Size;

public record ApprovalRequest(@Size(max = 1000) String comment) {
}
