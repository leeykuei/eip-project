package com.bank.eip.api.audit;

import java.time.OffsetDateTime;

public record AuditEventResponse(
    Long auditEventId,
    String eventType,
    String category,
    String employeeId,
    String resourceType,
    String resourceId,
    String result,
    OffsetDateTime occurredAt
) {
}
