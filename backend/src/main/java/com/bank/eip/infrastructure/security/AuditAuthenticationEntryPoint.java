package com.bank.eip.infrastructure.security;

import com.bank.eip.application.audit.AuditLogService;
import com.bank.eip.domain.audit.AuditEvent;
import com.bank.eip.domain.audit.AuditEventType;
import com.bank.eip.domain.audit.AuditResult;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.OffsetDateTime;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

@Component
public class AuditAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final AuditLogService auditLogService;
    private final BearerTokenAuthenticationEntryPoint delegate = new BearerTokenAuthenticationEntryPoint();

    public AuditAuthenticationEntryPoint(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @Override
    public void commence(
        HttpServletRequest request,
        HttpServletResponse response,
        AuthenticationException authException
    ) throws IOException {
        AuditEventType eventType = isExpired(authException)
            ? AuditEventType.SESSION_EXPIRED_ACCESS
            : AuditEventType.AUTHENTICATION_FAILED;

        auditLogService.log(new AuditEvent(
            eventType,
            "anonymous",
            null,
            "security",
            request.getRequestURI(),
            AuditResult.DENIED,
            OffsetDateTime.now(),
            "{\"httpStatus\":401}"
        ));

        delegate.commence(request, response, authException);
    }

    private boolean isExpired(AuthenticationException authException) {
        String message = authException.getMessage();
        return message != null && message.toLowerCase().contains("expired");
    }
}
