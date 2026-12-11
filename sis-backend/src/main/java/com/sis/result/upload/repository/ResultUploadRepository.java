package com.sis.result.upload.repository;

import com.sis.result.upload.entity.ResultUpload;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ResultUploadRepository extends JpaRepository<ResultUpload, String> {
    List<ResultUpload> findByLecturerId(Long lecturerId);
}
