package com.university.sfis.result.student.entity;

import com.university.sfis.common.entity.BaseEntity;
import com.university.sfis.result.submission.entity.ResultSubmission;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "examination_results",
        uniqueConstraints = @UniqueConstraint(name = "uq_result_student_submission",
                columnNames = {"submission_id", "student_id"}))
public class ExaminationResult extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "submission_id", nullable = false)
    private ResultSubmission submission;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "registration_number", nullable = false, length = 50)
    private String registrationNumber;

    @Column(name = "student_name", length = 150)
    private String studentName;

    @Column(name = "excel_row_number", nullable = false)
    private int excelRowNumber;

    @Column(name = "course_id", nullable = false)
    private Long courseId;

    @Column(name = "semester_id", nullable = false)
    private Long semesterId;

    @Column(name = "academic_year", nullable = false, length = 20)
    private String academicYear;

    @Column(name = "examination_type", nullable = false, length = 40)
    private String examinationType;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal marks;

    @Column(nullable = false, length = 10)
    private String grade;

    @Column(name = "grade_point", precision = 4, scale = 2)
    private BigDecimal gradePoint;

    @Column(name = "grade_scale_id")
    private Long gradeScaleId;
}
