package com.university.sfis.result.submission.entity;

import com.university.sfis.common.entity.BaseEntity;
import com.university.sfis.result.submission.enums.SubmissionStatus;
import com.university.sfis.result.upload.entity.ResultUpload;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "result_submissions")
public class ResultSubmission extends BaseEntity {

    @Column(name = "submission_reference", nullable = false, unique = true, length = 40)
    private String submissionReference;

    @Column(name = "lecturer_user_id", nullable = false)
    private Long lecturerUserId;

    @Column(name = "course_id", nullable = false)
    private Long courseId;

    @Column(name = "semester_id", nullable = false)
    private Long semesterId;

    @Column(name = "academic_year", nullable = false, length = 20)
    private String academicYear;

    @Column(name = "examination_type", nullable = false, length = 40)
    private String examinationType;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "upload_id", nullable = false)
    private ResultUpload upload;

    @Column(name = "supersedes_submission_id")
    private Long supersedesSubmissionId;

    @Column(name = "total_records", nullable = false)
    private int totalRecords;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SubmissionStatus status = SubmissionStatus.PENDING;

    @Column(name = "submitted_at", nullable = false)
    private LocalDateTime submittedAt;
}
