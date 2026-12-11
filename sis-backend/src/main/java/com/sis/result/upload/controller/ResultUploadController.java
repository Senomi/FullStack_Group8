package com.sis.result.upload.controller;

import com.sis.result.dto.ResultResponse;
import com.sis.result.dto.ValidationResponse;
import com.sis.result.service.ResultManagementService;
import com.sis.result.upload.entity.ResultUpload;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/results")
public class ResultUploadController {
    private final ResultManagementService service;

    public ResultUploadController(ResultManagementService service) {
        this.service = service;
    }

    @GetMapping("/template")
    public ResponseEntity<byte[]> template(@RequestParam Long subjectId, @RequestParam Long semesterId) {
        byte[] content = service.template(subjectId, semesterId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=marks_template.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(content);
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResultResponse<ResultUpload> upload(@RequestParam Long subjectId,
                                                @RequestParam Long semesterId,
                                                @RequestHeader(value = "X-SIS-User-Id", defaultValue = "1") Long lecturerId,
                                                @RequestParam("file") MultipartFile file) {
        return ResultResponse.ok("Excel file uploaded", service.upload(subjectId, semesterId, lecturerId, file));
    }

    @GetMapping("/uploads/{uploadId}")
    public ResultResponse<ResultUpload> preview(@PathVariable String uploadId) {
        return ResultResponse.ok("Upload preview", service.upload(uploadId));
    }

    @PostMapping("/validate")
    public ResultResponse<ValidationResponse> validate(@RequestParam String uploadId) {
        return ResultResponse.ok("Upload validation completed", service.validate(uploadId));
    }

    @DeleteMapping("/uploads/{uploadId}")
    public ResultResponse<Void> discard(@PathVariable String uploadId) {
        service.discard(uploadId);
        return ResultResponse.ok("Upload discarded", null);
    }
}
