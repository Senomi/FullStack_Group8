package com.university.sfis.result.upload.controller;

import com.university.sfis.common.dto.ApiResponse;
import com.university.sfis.result.upload.dto.UploadResponse;
import com.university.sfis.result.upload.dto.ValidationResult;
import com.university.sfis.result.upload.excel.ExcelTemplateGenerator;
import com.university.sfis.result.upload.service.ResultUploadService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Validated
@RestController
@RequestMapping("/api/v1/results")
public class ResultUploadController {

    private static final MediaType XLSX_MEDIA_TYPE = MediaType.parseMediaType(
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final ResultUploadService uploadService;
    private final ExcelTemplateGenerator templateGenerator;

    public ResultUploadController(ResultUploadService uploadService,
                                  ExcelTemplateGenerator templateGenerator) {
        this.uploadService = uploadService;
        this.templateGenerator = templateGenerator;
    }

    @GetMapping("/template")
    @PreAuthorize("hasRole('LECTURER')")
    public ResponseEntity<byte[]> downloadTemplate() {
        byte[] workbook = templateGenerator.generate();
        return ResponseEntity.ok()
                .contentType(XLSX_MEDIA_TYPE)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("result-template.xlsx").build().toString())
                .body(workbook);
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('LECTURER')")
    public ResponseEntity<ApiResponse<UploadResponse>> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam @NotNull Long courseId,
            @RequestParam @NotNull Long semesterId,
            @RequestParam @NotBlank String academicYear,
            @RequestParam @NotBlank String examinationType) {
        UploadResponse response = uploadService.upload(
                file, courseId, semesterId, academicYear, examinationType);
        return ResponseEntity.status(201)
                .body(ApiResponse.ok("Result file uploaded", response));
    }

    @GetMapping("/uploads/{uploadId}")
    @PreAuthorize("hasRole('LECTURER')")
    public ResponseEntity<ApiResponse<ValidationResult>> preview(@PathVariable Long uploadId) {
        return ResponseEntity.ok(ApiResponse.ok(uploadService.getPreview(uploadId)));
    }

    @GetMapping("/uploads/{uploadId}/errors")
    @PreAuthorize("hasRole('LECTURER')")
    public ResponseEntity<ApiResponse<ValidationResult>> errors(@PathVariable Long uploadId) {
        return ResponseEntity.ok(ApiResponse.ok(uploadService.getErrors(uploadId)));
    }

    @PostMapping("/validate")
    @PreAuthorize("hasRole('LECTURER')")
    public ResponseEntity<ApiResponse<ValidationResult>> validate(@RequestParam Long uploadId) {
        return ResponseEntity.ok(ApiResponse.ok("Result rows validated",
                uploadService.validate(uploadId)));
    }

    @DeleteMapping("/uploads/{uploadId}")
    @PreAuthorize("hasRole('LECTURER')")
    public ResponseEntity<ApiResponse<Void>> cancel(@PathVariable Long uploadId) {
        uploadService.cancel(uploadId);
        return ResponseEntity.ok(ApiResponse.ok("Upload cancelled", null));
    }
}
