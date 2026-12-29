package com.university.sfis.result.event;

public record ResultWorkflowEvent(
        Type type,
        Long submissionId,
        Long recipientUserId,
        String message) {

    public enum Type {
        UPLOADED,
        SUBMITTED,
        APPROVED,
        REJECTED,
        PUBLICATION_SCHEDULED,
        PUBLISHED,
        PUBLICATION_FAILED,
        REVISED
    }
}
