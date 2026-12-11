package com.sis.result.dto;

import com.sis.result.upload.entity.ResultUploadRow;

import java.util.List;

public record ValidationResponse(boolean valid, List<ValidationIssue> errors, List<String> warnings,
                                 List<ResultUploadRow> rows) {}
