package com.sis.result.approval.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "result_approvals")
public class ResultApproval {
    @Id
    private String id;
    private String submissionId;
    private Long adminId;
    private String decision;
    private String note;
    private final LocalDateTime decidedAt = LocalDateTime.now();

    @PrePersist
    public void assignId() {
        if (id == null) id = java.util.UUID.randomUUID().toString();
    }

    public ResultApproval() {}
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getSubmissionId() { return submissionId; }
    public void setSubmissionId(String submissionId) { this.submissionId = submissionId; }
    public Long getAdminId() { return adminId; }
    public void setAdminId(Long adminId) { this.adminId = adminId; }
    public String getDecision() { return decision; }
    public void setDecision(String decision) { this.decision = decision; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public LocalDateTime getDecidedAt() { return decidedAt; }
}
