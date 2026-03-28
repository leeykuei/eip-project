package com.bank.eip.infrastructure.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

import com.bank.eip.application.audit.AuditLogService;
import com.bank.eip.domain.audit.AuditEvent;
import com.bank.eip.domain.audit.AuditEventType;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;

class AuditAuthenticationEntryPointTest {

    @Test
    void shouldLogAuthenticationFailedForGenericAuthError() throws Exception {
        AuditLogService auditLogService = Mockito.mock(AuditLogService.class);
        AuditAuthenticationEntryPoint entryPoint = new AuditAuthenticationEntryPoint(auditLogService);

        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        HttpServletResponse response = Mockito.mock(HttpServletResponse.class);
        Mockito.when(request.getRequestURI()).thenReturn("/api/v1/dashboard");
        AuthenticationException exception = new BadCredentialsException("invalid bearer token");

        entryPoint.commence(request, response, exception);

        ArgumentCaptor<AuditEvent> captor = ArgumentCaptor.forClass(AuditEvent.class);
        verify(auditLogService).log(captor.capture());
        assertThat(captor.getValue().eventType()).isEqualTo(AuditEventType.AUTHENTICATION_FAILED);
    }

    @Test
    void shouldLogSessionExpiredAccessWhenTokenIsExpired() throws Exception {
        AuditLogService auditLogService = Mockito.mock(AuditLogService.class);
        AuditAuthenticationEntryPoint entryPoint = new AuditAuthenticationEntryPoint(auditLogService);

        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        HttpServletResponse response = Mockito.mock(HttpServletResponse.class);
        Mockito.when(request.getRequestURI()).thenReturn("/api/v1/dashboard");
        AuthenticationException exception = new BadCredentialsException("Jwt expired at 2026-03-26T10:00:00Z");

        entryPoint.commence(request, response, exception);

        ArgumentCaptor<AuditEvent> captor = ArgumentCaptor.forClass(AuditEvent.class);
        verify(auditLogService).log(captor.capture());
        assertThat(captor.getValue().eventType()).isEqualTo(AuditEventType.SESSION_EXPIRED_ACCESS);
    }
}
