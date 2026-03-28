package com.bank.eip.integration;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bank.eip.api.audit.AuditController;
import com.bank.eip.application.audit.AuditQueryService;
import com.bank.eip.domain.audit.AuditCategory;
import com.bank.eip.domain.audit.AuditEvent;
import com.bank.eip.domain.audit.AuditEventType;
import com.bank.eip.domain.audit.AuditResult;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AuditController.class)
class AuditControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuditQueryService auditQueryService;

    @Test
    void auditorShouldQuerySecurityEvents() throws Exception {
        when(auditQueryService.query(isNull(), isNull(), any(), isNull(), isNull()))
            .thenReturn(List.of(new AuditEvent(
                1L,
                AuditEventType.ACCESS_DENIED,
                AuditCategory.SECURITY,
                "E123456",
                "sid-audit-001",
                "announcement",
                "ann-002",
                AuditResult.DENIED,
                OffsetDateTime.parse("2026-03-26T11:30:00+08:00"),
                null
            )));

        mockMvc.perform(get("/api/v1/audit/events")
                .param("category", "SECURITY")
                .with(jwt().jwt(jwt -> jwt
                    .claim("employee_id", "A123456")
                    .claim("roles", List.of("AUDITOR"))
                    .claim("sid", "sid-audit-001")
                )))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.items[0].eventType").value("ACCESS_DENIED"))
            .andExpect(jsonPath("$.items[0].category").value("SECURITY"));
    }

    @Test
    void employeeShouldNotQueryAuditEvents() throws Exception {
        mockMvc.perform(get("/api/v1/audit/events")
                .with(jwt().jwt(jwt -> jwt
                    .claim("employee_id", "E123456")
                    .claim("roles", List.of("EMPLOYEE"))
                    .claim("sid", "sid-audit-002")
                )))
            .andExpect(status().isForbidden());
    }

    @Test
    void securityAuditorShouldQueryByEventTypeAndTimeRange() throws Exception {
        when(auditQueryService.query(any(), any(), any(), any(), any()))
            .thenReturn(List.of(new AuditEvent(
                2L,
                AuditEventType.LOGIN,
                AuditCategory.SECURITY,
                "E223344",
                "sid-audit-003",
                "session",
                "session-1",
                AuditResult.SUCCESS,
                OffsetDateTime.parse("2026-03-26T09:00:00+08:00"),
                null
            )));

        mockMvc.perform(get("/api/v1/audit/events")
                .param("employeeId", "E223344")
                .param("eventType", "LOGIN")
                .param("category", "SECURITY")
                .param("from", "2026-03-26T00:00:00+08:00")
                .param("to", "2026-03-26T23:59:59+08:00")
                .with(jwt().jwt(jwt -> jwt
                    .claim("employee_id", "S123456")
                    .claim("roles", List.of("SECURITY_AUDITOR"))
                    .claim("sid", "sid-audit-003")
                )))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.items[0].employeeId").value("E223344"))
            .andExpect(jsonPath("$.items[0].eventType").value("LOGIN"));
    }
}
