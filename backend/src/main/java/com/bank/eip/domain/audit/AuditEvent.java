package com.bank.eip.domain.audit;

import java.time.OffsetDateTime;

public record AuditEvent(
    Long auditEventId,
    AuditEventType eventType,
    AuditCategory category,
    String employeeId,
    String sessionId,
    String resourceType,
    String resourceId,
    AuditResult result,
    OffsetDateTime occurredAt,
    String detailsJson
) {

    public AuditEvent(
        AuditEventType eventType,
        String employeeId,
        String sessionId,
        String resourceType,
        String resourceId,
        AuditResult result,
        OffsetDateTime occurredAt,
        String detailsJson
    ) {
        this(
            null,
            eventType,
            AuditCategory.fromEventType(eventType),
            employeeId,
            sessionId,
            resourceType,
            resourceId,
            result,
            occurredAt,
            detailsJson
        );
    }
}
