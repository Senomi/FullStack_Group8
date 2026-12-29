package com.university.sfis.result.audit.repository;

import com.university.sfis.result.audit.entity.ResultAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResultAuditLogRepository extends JpaRepository<ResultAuditLog, Long> {
}
