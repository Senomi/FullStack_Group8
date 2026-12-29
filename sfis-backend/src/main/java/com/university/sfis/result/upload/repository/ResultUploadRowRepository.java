package com.university.sfis.result.upload.repository;

import com.university.sfis.result.upload.entity.ResultUploadRow;
import com.university.sfis.result.upload.entity.ValidationStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResultUploadRowRepository extends JpaRepository<ResultUploadRow, Long> {

    List<ResultUploadRow> findAllByUploadIdOrderByExcelRowNumber(Long uploadId);

    long countByUploadIdAndValidationStatus(Long uploadId, ValidationStatus validationStatus);

    void deleteAllByUploadId(Long uploadId);
}
