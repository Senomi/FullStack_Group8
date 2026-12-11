package com.sis.analytics.transcript.entity;

import com.sis.analytics.support.persistence.AnalyticsBaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * An officially issued transcript (table {@code transcript_records}). The data snapshot is kept
 * exactly as issued, with its SHA-256 hash, so the public verify endpoint can prove it was not
 * changed and the PDF can be re-printed identically (section 8.6).
 */
@Entity
@Table(name = "transcript_records", indexes = @Index(name = "idx_transcript_student", columnList = "student_id, status"))
public class TranscriptRecord extends AnalyticsBaseEntity {

    /** For example TR-2026-000123. */
    @Column(name = "transcript_no", nullable = false, unique = true, length = 40)
    private String transcriptNo;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 12, columnDefinition = "VARCHAR(12)")
    private TranscriptStatus status;

    // Limited facts returned by the public verify endpoint (never marks).
    @Column(name = "registration_no", length = 30)
    private String registrationNo;

    @Column(name = "student_name", length = 150)
    private String studentName;

    @Column(name = "programme", length = 150)
    private String programme;

    @Column(name = "cgpa", precision = 3, scale = 2)
    private BigDecimal cgpa;

    @Column(name = "degree_class", length = 50)
    private String degreeClass;

    /** Canonical JSON of the transcript data as issued. */
    @Lob
    @Column(name = "snapshot", nullable = false, columnDefinition = "LONGTEXT")
    private String snapshot;

    @Column(name = "snapshot_hash", nullable = false, length = 64)
    private String snapshotHash;

    @Column(name = "issued_at", nullable = false)
    private LocalDateTime issuedAt;

    @Column(name = "issued_by_user_id")
    private Long issuedByUserId;

    @Column(name = "issued_by", length = 100)
    private String issuedBy;

    @Column(name = "superseded_at")
    private LocalDateTime supersededAt;

    /** Path of the stored PDF, relative to app.storage.base-path. */
    @Column(name = "pdf_path", length = 255)
    private String pdfPath;

    protected TranscriptRecord() {
        // for JPA
    }

    public TranscriptRecord(String transcriptNo, Long studentId, String registrationNo, String studentName,
                            String programme, BigDecimal cgpa, String degreeClass, String snapshot,
                            String snapshotHash, LocalDateTime issuedAt, Long issuedByUserId, String issuedBy) {
        this.transcriptNo = transcriptNo;
        this.studentId = studentId;
        this.status = TranscriptStatus.ISSUED;
        this.registrationNo = registrationNo;
        this.studentName = studentName;
        this.programme = programme;
        this.cgpa = cgpa;
        this.degreeClass = degreeClass;
        this.snapshot = snapshot;
        this.snapshotHash = snapshotHash;
        this.issuedAt = issuedAt;
        this.issuedByUserId = issuedByUserId;
        this.issuedBy = issuedBy;
    }

    /** Final number, assigned once the database id is known. */
    public void assignTranscriptNo(String transcriptNo) {
        this.transcriptNo = transcriptNo;
    }

    public void supersede(LocalDateTime when) {
        this.status = TranscriptStatus.SUPERSEDED;
        this.supersededAt = when;
    }

    public void setPdfPath(String pdfPath) {
        this.pdfPath = pdfPath;
    }

    public String getTranscriptNo() {
        return transcriptNo;
    }

    public Long getStudentId() {
        return studentId;
    }

    public TranscriptStatus getStatus() {
        return status;
    }

    public String getRegistrationNo() {
        return registrationNo;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getProgramme() {
        return programme;
    }

    public BigDecimal getCgpa() {
        return cgpa;
    }

    public String getDegreeClass() {
        return degreeClass;
    }

    public String getSnapshot() {
        return snapshot;
    }

    public String getSnapshotHash() {
        return snapshotHash;
    }

    public LocalDateTime getIssuedAt() {
        return issuedAt;
    }

    public Long getIssuedByUserId() {
        return issuedByUserId;
    }

    public String getIssuedBy() {
        return issuedBy;
    }

    public LocalDateTime getSupersededAt() {
        return supersededAt;
    }

    public String getPdfPath() {
        return pdfPath;
    }
}
