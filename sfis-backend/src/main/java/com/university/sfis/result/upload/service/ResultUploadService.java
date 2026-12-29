package com.university.sfis.result.upload.service;

import com.university.sfis.result.upload.dto.UploadResponse;
import com.university.sfis.result.upload.dto.ValidationResult;
import org.springframework.web.multipart.MultipartFile;

public interface ResultUploadService {

    UploadResponse upload(MultipartFile file, Long courseId, Long semesterId,
                          String academicYear, String examinationType);

    ValidationResult validate(Long uploadId);

    ValidationResult getPreview(Long uploadId);

    ValidationResult getErrors(Long uploadId);

    void cancel(Long uploadId);
}
