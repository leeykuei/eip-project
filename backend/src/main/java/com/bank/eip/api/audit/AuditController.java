package com.bank.eip.api.audit;

import com.bank.eip.application.audit.AuditQueryService;
import com.bank.eip.domain.audit.AuditCategory;
import com.bank.eip.domain.audit.AuditEventType;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/audit")
public class AuditController {

    private static final Set<String> AUDIT_QUERY_ROLES = Set.of("AUDITOR", "SECURITY_AUDITOR", "ADMIN");

    private final AuditQueryService auditQueryService;

    public AuditController(AuditQueryService auditQueryService) {
        this.auditQueryService = auditQueryService;
    }

    @GetMapping("/events")
    public AuditEventListResponse queryEvents(
        @RequestParam(required = false) String employeeId,
        @RequestParam(required = false) AuditEventType eventType,
        @RequestParam(required = false) AuditCategory category,
        @RequestParam(name = "from", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime from,
        @RequestParam(name = "to", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime to,
        JwtAuthenticationToken authentication
    ) {
        List<String> roles = authentication.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .filter(authority -> authority.startsWith("ROLE_"))
            .map(authority -> authority.substring("ROLE_".length()))
            .toList();

        boolean authorized = roles.stream().anyMatch(AUDIT_QUERY_ROLES::contains);
        if (!authorized) {
            throw new AccessDeniedException("Only AUDITOR, SECURITY_AUDITOR, or ADMIN can query audit events");
        }

        List<AuditEventResponse> items = auditQueryService.query(employeeId, eventType, category, from, to).stream()
            .map(event -> new AuditEventResponse(
                event.auditEventId(),
                event.eventType().name(),
                event.category().name(),
                event.employeeId(),
                event.resourceType(),
                event.resourceId(),
                event.result().name(),
                event.occurredAt()
            ))
            .toList();

        return new AuditEventListResponse(items);
    }
}
