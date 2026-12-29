package com.university.sfis.result.upload.dto;

import com.university.sfis.result.upload.entity.UploadStatus;

public record UploadResponse(
        Long uploadId,
        UploadStatus status,
        int totalRows,
        int validRows,
        int invalidRows) {
}
