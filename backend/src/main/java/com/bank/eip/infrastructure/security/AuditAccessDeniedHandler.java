package com.bank.eip.infrastructure.security;

import com.bank.eip.application.audit.AuditLogService;
import com.bank.eip.domain.audit.AuditEvent;
import com.bank.eip.domain.audit.AuditEventType;
import com.bank.eip.domain.audit.AuditResult;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.OffsetDateTime;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.access.AccessDeniedHandlerImpl;
import org.springframework.stereotype.Component;

@Component
public class AuditAccessDeniedHandler implements AccessDeniedHandler {

    private final AuditLogService auditLogService;
    private final AccessDeniedHandler delegate = new AccessDeniedHandlerImpl();

    public AuditAccessDeniedHandler(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @Override
    public void handle(
        HttpServletRequest request,
        HttpServletResponse response,
        AccessDeniedException accessDeniedException
    ) throws IOException, ServletException {
        auditLogService.log(new AuditEvent(
            AuditEventType.ACCESS_DENIED,
            "anonymous",
            null,
            "security",
            request.getRequestURI(),
            AuditResult.DENIED,
            OffsetDateTime.now(),
            "{\"httpStatus\":403}"
        ));

        delegate.handle(request, response, accessDeniedException);
    }
}
