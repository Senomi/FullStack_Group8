package com.sis.result.dto;

public record ValidationIssue(Integer rowNumber, String column, String errorCode, String message) {}
