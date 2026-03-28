package com.bank.eip.application.audit;

import com.bank.eip.domain.audit.AuditEvent;
import com.bank.eip.infrastructure.persistence.audit.AuditEventJpaAdapter;
import org.springframework.stereotype.Service;

@Service
public class AuditLogService {

    private final AuditEventJpaAdapter auditEventJpaAdapter;

    public AuditLogService(AuditEventJpaAdapter auditEventJpaAdapter) {
        this.auditEventJpaAdapter = auditEventJpaAdapter;
    }

    public void log(AuditEvent event) {
        auditEventJpaAdapter.save(event);
    }
}
