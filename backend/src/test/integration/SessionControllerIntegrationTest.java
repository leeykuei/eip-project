package com.bank.eip.integration;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bank.eip.api.session.SessionController;
import com.bank.eip.application.audit.AuditLogService;
import com.bank.eip.application.session.CurrentSessionService;
import com.bank.eip.application.session.SessionContext;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(SessionController.class)
class SessionControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CurrentSessionService currentSessionService;

    @MockBean
    private AuditLogService auditLogService;

    @Test
    void shouldReturnSessionContextForAuthenticatedUser() throws Exception {
        when(currentSessionService.buildContext(any(), any()))
            .thenReturn(new SessionContext("E123456", "Alex Chen", List.of("EMPLOYEE"), 30));

        mockMvc.perform(get("/api/v1/session/me")
                .with(jwt().jwt(jwt -> jwt
                    .claim("employee_id", "E123456")
                    .claim("display_name", "Alex Chen")
                    .claim("roles", List.of("EMPLOYEE"))
                    .claim("sid", "sid-001")
                )))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.employeeId").value("E123456"))
            .andExpect(jsonPath("$.displayName").value("Alex Chen"))
            .andExpect(jsonPath("$.roles[0]").value("EMPLOYEE"))
            .andExpect(jsonPath("$.idleTimeoutMinutes").value(30));

        verify(auditLogService).log(any());
    }

    @Test
    void shouldLogLogoutEventForAuthenticatedUser() throws Exception {
        mockMvc.perform(post("/api/v1/session/logout")
                .with(jwt().jwt(jwt -> jwt
                    .claim("employee_id", "E123456")
                    .claim("sid", "sid-logout-001")
                )))
            .andExpect(status().isNoContent());

        verify(auditLogService).log(any());
    }

    @Test
    void shouldRequireAuthenticationForSessionContextAndLogSecurityEvent() throws Exception {
        mockMvc.perform(get("/api/v1/session/me"))
            .andExpect(status().isUnauthorized());

        verify(auditLogService).log(any());
    }

    // T054 - FR-019 failure-path: malformed/invalid Bearer token must be rejected with 401
    @Test
    void shouldRejectMalformedTokenAndReturn401() throws Exception {
        mockMvc.perform(get("/api/v1/session/me")
                .header("Authorization", "Bearer this.is.not.a.valid.jwt"))
            .andExpect(status().isUnauthorized());
    }

    // T054 - FR-019 failure-path: unauthenticated access to logout must be rejected
    @Test
    void shouldRejectUnauthenticatedLogoutAttempt() throws Exception {
        mockMvc.perform(post("/api/v1/session/logout"))
            .andExpect(status().isUnauthorized());
    }
}
