package com.university.sfis.result.upload.dto;

public record RowError(
        int excelRowNumber,
        String registrationNumber,
        Severity severity,
        String message) {

    public enum Severity {
        ERROR,
        WARNING,
        INFO
    }
}
