package com.sis.result.upload.entity;

import com.sis.result.submission.enums.SubmissionStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Convert;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import jakarta.persistence.Column;
import jakarta.persistence.Lob;
import com.sis.result.persistence.UploadRowsConverter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "result_uploads")
public class ResultUpload {
    @Id
    private String id;
    private Long subjectId;
    private Long semesterId;
    private Long lecturerId;
    private String fileName;
    @Enumerated(EnumType.STRING)
    private SubmissionStatus status = SubmissionStatus.UPLOADED;
    private final LocalDateTime uploadedAt = LocalDateTime.now();
    @Convert(converter = UploadRowsConverter.class)
    @Lob
    @Column(name = "rows_json")
    private List<ResultUploadRow> rows = new ArrayList<>();

    @PrePersist
    public void assignId() {
        if (id == null) id = java.util.UUID.randomUUID().toString();
    }

    public ResultUpload() {}

    public ResultUpload(Long subjectId, Long semesterId, Long lecturerId, String fileName) {
        this.subjectId = subjectId;
        this.semesterId = semesterId;
        this.lecturerId = lecturerId;
        this.fileName = fileName;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Long getSubjectId() { return subjectId; }
    public Long getSemesterId() { return semesterId; }
    public Long getLecturerId() { return lecturerId; }
    public String getFileName() { return fileName; }
    public SubmissionStatus getStatus() { return status; }
    public void setStatus(SubmissionStatus status) { this.status = status; }
    public LocalDateTime getUploadedAt() { return uploadedAt; }
    public List<ResultUploadRow> getRows() { return rows; }
    public void setRows(List<ResultUploadRow> rows) { this.rows = rows; }
}
