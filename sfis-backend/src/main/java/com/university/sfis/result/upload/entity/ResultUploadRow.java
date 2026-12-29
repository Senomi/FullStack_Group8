package com.university.sfis.result.upload.entity;

import com.university.sfis.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
@Table(name = "result_upload_rows",
        uniqueConstraints = @UniqueConstraint(name = "uq_result_upload_rows_excel_row",
                columnNames = {"upload_id", "excel_row_number"}))
public class ResultUploadRow extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "upload_id", nullable = false)
    private ResultUpload upload;

    @Column(name = "excel_row_number", nullable = false)
    private int excelRowNumber;

    @Column(name = "registration_number", nullable = false, length = 50)
    private String registrationNumber;

    @Column(name = "student_id")
    private Long studentId;

    @Column(name = "student_name", length = 150)
    private String studentName;

    @Column(precision = 5, scale = 2)
    private BigDecimal marks;

    @Column(name = "marks_error", length = 200)
    private String marksError;

    @Column(length = 10)
    private String grade;

    @Column(name = "grade_point", precision = 4, scale = 2)
    private BigDecimal gradePoint;

    @Column(name = "grade_scale_id")
    private Long gradeScaleId;

    @Enumerated(EnumType.STRING)
    @Column(name = "validation_status", nullable = false, length = 20)
    private ValidationStatus validationStatus = ValidationStatus.PENDING;

    @Column(name = "validation_messages", columnDefinition = "TEXT")
    private String validationMessages;
}
