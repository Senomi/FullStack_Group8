package com.university.sfis.result.audit;

import com.university.sfis.result.audit.entity.ResultAuditLog;
import com.university.sfis.result.audit.repository.ResultAuditLogRepository;
import com.university.sfis.result.event.ResultAuditEvent;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class ResultAuditListener {

    private final ResultAuditLogRepository auditRepository;

    @TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
    public void record(ResultAuditEvent event) {
        ResultAuditLog log = new ResultAuditLog();
        log.setUserId(event.userId());
        log.setAction(event.action());
        log.setEntityType(event.entityType());
        log.setEntityId(event.entityId());
        log.setPreviousValue(event.previousValue());
        log.setNewValue(event.newValue());
        log.setDescription(event.description());
        log.setOccurredAt(LocalDateTime.now(ZoneOffset.UTC));
        auditRepository.save(log);
    }
}
