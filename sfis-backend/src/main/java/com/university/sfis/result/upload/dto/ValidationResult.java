package com.university.sfis.result.upload.dto;

import java.util.List;

public record ValidationResult(
        Long uploadId,
        int totalRows,
        int validRows,
        int invalidRows,
        int duplicateRows,
        boolean submissionAllowed,
        List<PreviewRow> rows,
        List<RowError> errors) {
}
