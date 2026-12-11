package com.sis.result.publication.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "publication_schedules")
public class PublicationSchedule {
    @Id
    private String id;
    private String submissionId;
    private LocalDateTime publishAt;
    private String status = "SCHEDULED";
    private final LocalDateTime createdAt = LocalDateTime.now();

    @PrePersist
    public void assignId() {
        if (id == null) id = java.util.UUID.randomUUID().toString();
    }

    public PublicationSchedule() {}
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getSubmissionId() { return submissionId; }
    public void setSubmissionId(String submissionId) { this.submissionId = submissionId; }
    public LocalDateTime getPublishAt() { return publishAt; }
    public void setPublishAt(LocalDateTime publishAt) { this.publishAt = publishAt; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
