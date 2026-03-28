package com.bank.eip.infrastructure.persistence.audit;

import com.bank.eip.domain.audit.AuditEvent;
import com.bank.eip.domain.audit.AuditCategory;
import com.bank.eip.domain.audit.AuditEventType;
import com.bank.eip.domain.audit.AuditResult;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class AuditEventJpaAdapter {

    private final AuditEventRepository repository;

    public AuditEventJpaAdapter(AuditEventRepository repository) {
        this.repository = repository;
    }

    public void save(AuditEvent event) {
        AuditEventEntity entity = new AuditEventEntity();
        entity.setEventType(event.eventType().name());
        AuditCategory category = event.category() != null
            ? event.category()
            : AuditCategory.fromEventType(event.eventType());
        entity.setCategory(category.name());
        entity.setEmployeeId(event.employeeId());
        entity.setSessionId(event.sessionId());
        entity.setResourceType(event.resourceType());
        entity.setResourceId(event.resourceId());
        entity.setResult(event.result().name());
        entity.setOccurredAt(event.occurredAt());
        entity.setDetailsJson(event.detailsJson());
        repository.save(entity);
    }

    public List<AuditEvent> query(
        String employeeId,
        AuditEventType eventType,
        AuditCategory category,
        OffsetDateTime from,
        OffsetDateTime to
    ) {
        return repository.findByFilters(
            employeeId,
            eventType != null ? eventType.name() : null,
            category != null ? category.name() : null,
            from,
            to
        ).stream().map(this::toDomain).toList();
    }

    private AuditEvent toDomain(AuditEventEntity entity) {
        AuditEventType eventType = AuditEventType.valueOf(entity.getEventType());
        AuditCategory category = entity.getCategory() == null
            ? AuditCategory.fromEventType(eventType)
            : AuditCategory.valueOf(entity.getCategory());
        return new AuditEvent(
            entity.getAuditEventId(),
            eventType,
            category,
            entity.getEmployeeId(),
            entity.getSessionId(),
            entity.getResourceType(),
            entity.getResourceId(),
            AuditResult.valueOf(entity.getResult()),
            entity.getOccurredAt(),
            entity.getDetailsJson()
        );
    }
}
