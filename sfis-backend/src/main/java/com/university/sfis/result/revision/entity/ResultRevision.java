package com.university.sfis.result.revision.entity;

import com.university.sfis.common.entity.BaseEntity;
import com.university.sfis.result.student.entity.ExaminationResult;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "result_revisions")
public class ResultRevision extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "examination_result_id", nullable = false)
    private ExaminationResult examinationResult;

    @Column(name = "administrator_user_id", nullable = false)
    private Long administratorUserId;

    @Column(name = "previous_marks", nullable = false, precision = 5, scale = 2)
    private BigDecimal previousMarks;

    @Column(name = "new_marks", nullable = false, precision = 5, scale = 2)
    private BigDecimal newMarks;

    @Column(name = "previous_grade", nullable = false, length = 10)
    private String previousGrade;

    @Column(name = "new_grade", nullable = false, length = 10)
    private String newGrade;

    @Column(name = "previous_grade_point", precision = 4, scale = 2)
    private BigDecimal previousGradePoint;

    @Column(name = "new_grade_point", precision = 4, scale = 2)
    private BigDecimal newGradePoint;

    @Column(name = "previous_grade_scale_id")
    private Long previousGradeScaleId;

    @Column(name = "new_grade_scale_id")
    private Long newGradeScaleId;

    @Column(nullable = false, length = 1000)
    private String reason;

    @Column(name = "revised_at", nullable = false)
    private LocalDateTime revisedAt;
}
