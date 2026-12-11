package com.sis.result.revision.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "result_revisions")
public class ResultRevision {
    @Id
    private String id;
    private String resultId;
    private String registrationNo;
    private BigDecimal oldMarks;
    private String oldGrade;
    private BigDecimal newMarks;
    private String newGrade;
    private String reason;
    private Long revisedBy;
    private final LocalDateTime revisedAt = LocalDateTime.now();

    @PrePersist
    public void assignId() {
        if (id == null) id = java.util.UUID.randomUUID().toString();
    }

    public ResultRevision() {}
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getResultId() { return resultId; }
    public void setResultId(String resultId) { this.resultId = resultId; }
    public String getRegistrationNo() { return registrationNo; }
    public void setRegistrationNo(String registrationNo) { this.registrationNo = registrationNo; }
    public BigDecimal getOldMarks() { return oldMarks; }
    public void setOldMarks(BigDecimal oldMarks) { this.oldMarks = oldMarks; }
    public String getOldGrade() { return oldGrade; }
    public void setOldGrade(String oldGrade) { this.oldGrade = oldGrade; }
    public BigDecimal getNewMarks() { return newMarks; }
    public void setNewMarks(BigDecimal newMarks) { this.newMarks = newMarks; }
    public String getNewGrade() { return newGrade; }
    public void setNewGrade(String newGrade) { this.newGrade = newGrade; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public Long getRevisedBy() { return revisedBy; }
    public void setRevisedBy(Long revisedBy) { this.revisedBy = revisedBy; }
    public LocalDateTime getRevisedAt() { return revisedAt; }
}
