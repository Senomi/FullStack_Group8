package com.sis.result.submission.entity;

import com.sis.result.submission.enums.SubmissionStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Convert;
import jakarta.persistence.Column;
import jakarta.persistence.Lob;
import com.sis.result.persistence.UploadRowsConverter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "result_submissions")
public class ResultSubmission {
    @Id
    private String id;
    private String uploadId;
    private Long subjectId;
    private Long semesterId;
    private Long lecturerId;
    private int version = 1;
    @Enumerated(EnumType.STRING)
    private SubmissionStatus status = SubmissionStatus.SUBMITTED;
    private final LocalDateTime submittedAt = LocalDateTime.now();
    private String rejectionReason;
    @Convert(converter = UploadRowsConverter.class)
    @Lob
    @Column(name = "rows_json")
    private List<com.sis.result.upload.entity.ResultUploadRow> rows = new ArrayList<>();

    @PrePersist
    public void assignId() {
        if (id == null) id = java.util.UUID.randomUUID().toString();
    }

    public ResultSubmission() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUploadId() { return uploadId; }
    public void setUploadId(String uploadId) { this.uploadId = uploadId; }
    public Long getSubjectId() { return subjectId; }
    public void setSubjectId(Long subjectId) { this.subjectId = subjectId; }
    public Long getSemesterId() { return semesterId; }
    public void setSemesterId(Long semesterId) { this.semesterId = semesterId; }
    public Long getLecturerId() { return lecturerId; }
    public void setLecturerId(Long lecturerId) { this.lecturerId = lecturerId; }
    public int getVersion() { return version; }
    public void setVersion(int version) { this.version = version; }
    public SubmissionStatus getStatus() { return status; }
    public void setStatus(SubmissionStatus status) { this.status = status; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
    public List<com.sis.result.upload.entity.ResultUploadRow> getRows() { return rows; }
    public void setRows(List<com.sis.result.upload.entity.ResultUploadRow> rows) { this.rows = rows; }
}
