package com.bank.eip.api.audit;

import java.util.List;

public record AuditEventListResponse(List<AuditEventResponse> items) {
}
