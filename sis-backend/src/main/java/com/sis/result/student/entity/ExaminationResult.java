package com.sis.result.student.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "examination_results")
public class ExaminationResult {
    @Id
    private String id;
    private String submissionId;
    private Long studentId;
    private String registrationNo;
    private Long subjectId;
    private Long semesterId;
    private String attendanceStatus;
    private BigDecimal continuousAssessment;
    private BigDecimal finalExam;
    private BigDecimal totalMarks;
    private String grade;
    private BigDecimal gradePoint;
    private LocalDateTime publishedAt;

    @PrePersist
    public void assignId() {
        if (id == null) id = java.util.UUID.randomUUID().toString();
    }

    public ExaminationResult() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getSubmissionId() { return submissionId; }
    public void setSubmissionId(String submissionId) { this.submissionId = submissionId; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public String getRegistrationNo() { return registrationNo; }
    public void setRegistrationNo(String registrationNo) { this.registrationNo = registrationNo; }
    public Long getSubjectId() { return subjectId; }
    public void setSubjectId(Long subjectId) { this.subjectId = subjectId; }
    public Long getSemesterId() { return semesterId; }
    public void setSemesterId(Long semesterId) { this.semesterId = semesterId; }
    public String getAttendanceStatus() { return attendanceStatus; }
    public void setAttendanceStatus(String attendanceStatus) { this.attendanceStatus = attendanceStatus; }
    public BigDecimal getContinuousAssessment() { return continuousAssessment; }
    public void setContinuousAssessment(BigDecimal continuousAssessment) { this.continuousAssessment = continuousAssessment; }
    public BigDecimal getFinalExam() { return finalExam; }
    public void setFinalExam(BigDecimal finalExam) { this.finalExam = finalExam; }
    public BigDecimal getTotalMarks() { return totalMarks; }
    public void setTotalMarks(BigDecimal totalMarks) { this.totalMarks = totalMarks; }
    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }
    public BigDecimal getGradePoint() { return gradePoint; }
    public void setGradePoint(BigDecimal gradePoint) { this.gradePoint = gradePoint; }
    public LocalDateTime getPublishedAt() { return publishedAt; }
    public void setPublishedAt(LocalDateTime publishedAt) { this.publishedAt = publishedAt; }
}
