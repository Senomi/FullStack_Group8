CREATE TABLE result_uploads (
    id BIGINT NOT NULL AUTO_INCREMENT,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    lecturer_user_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    semester_id BIGINT NOT NULL,
    academic_year VARCHAR(20) NOT NULL,
    examination_type VARCHAR(40) NOT NULL,
    original_filename VARCHAR(255) NOT NULL,
    storage_path VARCHAR(500) NOT NULL,
    status VARCHAR(20) NOT NULL,
    total_rows INT NOT NULL DEFAULT 0,
    valid_rows INT NOT NULL DEFAULT 0,
    invalid_rows INT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_result_uploads_lecturer (lecturer_user_id, created_at),
    KEY idx_result_uploads_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE result_upload_rows (
    id BIGINT NOT NULL AUTO_INCREMENT,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    upload_id BIGINT NOT NULL,
    excel_row_number INT NOT NULL,
    registration_number VARCHAR(50) NOT NULL,
    student_id BIGINT,
    student_name VARCHAR(150),
    marks DECIMAL(5,2),
    marks_error VARCHAR(200),
    grade VARCHAR(10),
    grade_point DECIMAL(4,2),
    grade_scale_id BIGINT,
    validation_status VARCHAR(20) NOT NULL,
    validation_messages TEXT,
    PRIMARY KEY (id),
    CONSTRAINT fk_result_upload_rows_upload FOREIGN KEY (upload_id)
        REFERENCES result_uploads (id) ON DELETE CASCADE,
    KEY idx_result_upload_rows_registration (registration_number),
    UNIQUE KEY uq_result_upload_rows_excel_row (upload_id, excel_row_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE result_submissions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    submission_reference VARCHAR(40) NOT NULL,
    lecturer_user_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    semester_id BIGINT NOT NULL,
    academic_year VARCHAR(20) NOT NULL,
    examination_type VARCHAR(40) NOT NULL,
    upload_id BIGINT NOT NULL,
    supersedes_submission_id BIGINT,
    total_records INT NOT NULL,
    status VARCHAR(20) NOT NULL,
    submitted_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_result_submissions_upload FOREIGN KEY (upload_id)
        REFERENCES result_uploads (id),
    CONSTRAINT fk_result_submissions_supersedes FOREIGN KEY (supersedes_submission_id)
        REFERENCES result_submissions (id),
    UNIQUE KEY uq_result_submission_reference (submission_reference),
    KEY idx_result_submissions_lecturer (lecturer_user_id, submitted_at),
    KEY idx_result_submissions_context (course_id, semester_id, academic_year, examination_type),
    KEY idx_result_submissions_status (status, submitted_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE examination_results (
    id BIGINT NOT NULL AUTO_INCREMENT,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    submission_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    registration_number VARCHAR(50) NOT NULL,
    student_name VARCHAR(150),
    excel_row_number INT NOT NULL,
    course_id BIGINT NOT NULL,
    semester_id BIGINT NOT NULL,
    academic_year VARCHAR(20) NOT NULL,
    examination_type VARCHAR(40) NOT NULL,
    marks DECIMAL(5,2) NOT NULL,
    grade VARCHAR(10) NOT NULL,
    grade_point DECIMAL(4,2),
    grade_scale_id BIGINT,
    PRIMARY KEY (id),
    CONSTRAINT fk_examination_results_submission FOREIGN KEY (submission_id)
        REFERENCES result_submissions (id),
    UNIQUE KEY uq_result_student_submission (submission_id, student_id),
    KEY idx_examination_results_student (student_id, course_id, semester_id),
    KEY idx_examination_results_context (course_id, semester_id, academic_year, examination_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE result_approvals (
    id BIGINT NOT NULL AUTO_INCREMENT,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    submission_id BIGINT NOT NULL,
    administrator_user_id BIGINT NOT NULL,
    decision VARCHAR(20) NOT NULL,
    comment TEXT,
    decision_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_result_approvals_submission FOREIGN KEY (submission_id)
        REFERENCES result_submissions (id),
    KEY idx_result_approvals_submission (submission_id, decision_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE publication_schedules (
    id BIGINT NOT NULL AUTO_INCREMENT,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    submission_id BIGINT NOT NULL,
    scheduled_at DATETIME(6),
    published_at DATETIME(6),
    published_by BIGINT,
    status VARCHAR(20) NOT NULL,
    administrative_note VARCHAR(1000),
    PRIMARY KEY (id),
    CONSTRAINT fk_publication_schedules_submission FOREIGN KEY (submission_id)
        REFERENCES result_submissions (id),
    UNIQUE KEY uq_publication_schedule_submission (submission_id),
    KEY idx_publication_schedules_due (status, scheduled_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE result_revisions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    examination_result_id BIGINT NOT NULL,
    administrator_user_id BIGINT NOT NULL,
    previous_marks DECIMAL(5,2) NOT NULL,
    new_marks DECIMAL(5,2) NOT NULL,
    previous_grade VARCHAR(10) NOT NULL,
    new_grade VARCHAR(10) NOT NULL,
    previous_grade_point DECIMAL(4,2),
    new_grade_point DECIMAL(4,2),
    previous_grade_scale_id BIGINT,
    new_grade_scale_id BIGINT,
    reason VARCHAR(1000) NOT NULL,
    revised_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_result_revisions_result FOREIGN KEY (examination_result_id)
        REFERENCES examination_results (id),
    KEY idx_result_revisions_result (examination_result_id, revised_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE result_submission_history (
    id BIGINT NOT NULL AUTO_INCREMENT,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    submission_id BIGINT NOT NULL,
    previous_status VARCHAR(20),
    new_status VARCHAR(20) NOT NULL,
    changed_by BIGINT,
    comment VARCHAR(1000),
    changed_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_result_submission_history_submission FOREIGN KEY (submission_id)
        REFERENCES result_submissions (id),
    KEY idx_result_submission_history (submission_id, changed_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE result_audit_logs (
    id BIGINT NOT NULL AUTO_INCREMENT,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    user_id BIGINT,
    action VARCHAR(40) NOT NULL,
    entity_type VARCHAR(40) NOT NULL,
    entity_id BIGINT NOT NULL,
    previous_value TEXT,
    new_value TEXT,
    description VARCHAR(1000),
    occurred_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_result_audit_entity (entity_type, entity_id, occurred_at),
    KEY idx_result_audit_user (user_id, occurred_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
