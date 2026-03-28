package com.bank.eip.application.audit;

import com.bank.eip.domain.audit.AuditCategory;
import com.bank.eip.domain.audit.AuditEvent;
import com.bank.eip.domain.audit.AuditEventType;
import com.bank.eip.infrastructure.persistence.audit.AuditEventJpaAdapter;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AuditQueryService {

    private final AuditEventJpaAdapter auditEventJpaAdapter;

    public AuditQueryService(AuditEventJpaAdapter auditEventJpaAdapter) {
        this.auditEventJpaAdapter = auditEventJpaAdapter;
    }

    public List<AuditEvent> query(
        String employeeId,
        AuditEventType eventType,
        AuditCategory category,
        OffsetDateTime from,
        OffsetDateTime to
    ) {
        return auditEventJpaAdapter.query(employeeId, eventType, category, from, to);
    }
}
