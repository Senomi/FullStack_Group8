package com.university.sfis.result.submission.entity;

import com.university.sfis.common.entity.BaseEntity;
import com.university.sfis.result.submission.enums.SubmissionStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "result_submission_history")
public class ResultSubmissionHistory extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "submission_id", nullable = false)
    private ResultSubmission submission;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status", length = 20)
    private SubmissionStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", nullable = false, length = 20)
    private SubmissionStatus newStatus;

    @Column(name = "changed_by")
    private Long changedBy;

    @Column(length = 1000)
    private String comment;

    @Column(name = "changed_at", nullable = false)
    private LocalDateTime changedAt;
}
