package com.sis.result.dto;

import java.time.LocalDateTime;

public record ResultErrorResponse(boolean success, int status, String error, String message,
                                  String path, LocalDateTime timestamp) {
}
