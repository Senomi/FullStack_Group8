package com.university.sfis.result.event;

public record ResultAuditEvent(
        Long userId,
        String action,
        String entityType,
        Long entityId,
        String previousValue,
        String newValue,
        String description) {
}
