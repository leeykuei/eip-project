package com.bank.eip.api.session;

import com.bank.eip.application.audit.AuditLogService;
import com.bank.eip.application.session.CurrentSessionService;
import com.bank.eip.application.session.SessionContext;
import com.bank.eip.domain.audit.AuditEvent;
import com.bank.eip.domain.audit.AuditEventType;
import com.bank.eip.domain.audit.AuditResult;
import java.time.OffsetDateTime;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/session")
public class SessionController {

    private final CurrentSessionService currentSessionService;
    private final AuditLogService auditLogService;

    public SessionController(CurrentSessionService currentSessionService, AuditLogService auditLogService) {
        this.currentSessionService = currentSessionService;
        this.auditLogService = auditLogService;
    }

    @GetMapping("/me")
    public SessionContextResponse me(JwtAuthenticationToken authentication) {
        Jwt jwt = authentication.getToken();
        SessionContext sessionContext = currentSessionService.buildContext(jwt, authentication.getAuthorities());

        auditLogService.log(new AuditEvent(
            AuditEventType.LOGIN,
            sessionContext.employeeId(),
            sessionId(jwt),
            "session",
            "me",
            AuditResult.SUCCESS,
            OffsetDateTime.now(),
            null
        ));

        return new SessionContextResponse(
            sessionContext.employeeId(),
            sessionContext.displayName(),
            sessionContext.roles(),
            sessionContext.idleTimeoutMinutes()
        );
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(Authentication authentication) {
        String employeeId = authentication.getName();
        String sessionId = null;
        if (authentication instanceof JwtAuthenticationToken jwtAuthenticationToken) {
            employeeId = claimOrFallback(jwtAuthenticationToken.getToken(), "employee_id", employeeId);
            sessionId = sessionId(jwtAuthenticationToken.getToken());
        }

        auditLogService.log(new AuditEvent(
            AuditEventType.LOGOUT,
            employeeId,
            sessionId,
            "session",
            "logout",
            AuditResult.SUCCESS,
            OffsetDateTime.now(),
            null
        ));

        return ResponseEntity.noContent().build();
    }

    private String sessionId(Jwt jwt) {
        return claimOrFallback(jwt, "sid", jwt.getId());
    }

    private String claimOrFallback(Jwt jwt, String key, String fallback) {
        String value = jwt.getClaimAsString(key);
        if (value != null && !value.isBlank()) {
            return value;
        }
        return fallback;
    }
}
