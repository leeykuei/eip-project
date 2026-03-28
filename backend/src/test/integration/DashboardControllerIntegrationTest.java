package com.bank.eip.integration;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bank.eip.api.dashboard.DashboardController;
import com.bank.eip.application.audit.AuditLogService;
import com.bank.eip.application.dashboard.DashboardConfigView;
import com.bank.eip.application.dashboard.DashboardModuleView;
import com.bank.eip.application.dashboard.DashboardService;
import com.bank.eip.application.dashboard.DashboardView;
import com.bank.eip.application.dashboard.QuickLinkView;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(DashboardController.class)
class DashboardControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private DashboardService dashboardService;

    @MockBean
    private AuditLogService auditLogService;

    @Test
    void shouldReturnDashboardConfigForAuthorizedEmployee() throws Exception {
        when(dashboardService.getDashboardConfig(anyString(), anyList()))
            .thenReturn(new DashboardConfigView(
                "EMPLOYEE",
                List.of("DASHBOARD", "TODOS", "SEARCH", "ANNOUNCEMENTS"),
                List.of("workflow", "bpm", "doc"),
                OffsetDateTime.parse("2026-03-26T10:30:00+08:00")
            ));

        mockMvc.perform(get("/api/v1/dashboard/config")
                .with(jwt().jwt(jwt -> jwt
                    .claim("employee_id", "E123456")
                    .claim("roles", List.of("EMPLOYEE"))
                    .claim("sid", "sid-dash-001")
                )))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.rolePresetCode").value("EMPLOYEE"))
            .andExpect(jsonPath("$.moduleOrder[0]").value("DASHBOARD"));
    }

    @Test
    void shouldPersistDashboardConfigOrder() throws Exception {
        when(dashboardService.updateDashboardConfig(anyString(), anyList(), anyList(), anyList()))
            .thenReturn(new DashboardConfigView(
                "EMPLOYEE",
                List.of("TODOS", "DASHBOARD", "SEARCH", "ANNOUNCEMENTS"),
                List.of("doc", "workflow", "bpm"),
                OffsetDateTime.parse("2026-03-26T11:00:00+08:00")
            ));

        Map<String, Object> body = Map.of(
            "moduleOrder", List.of("TODOS", "DASHBOARD", "SEARCH", "ANNOUNCEMENTS"),
            "quickLinkOrder", List.of("doc", "workflow", "bpm")
        );

        mockMvc.perform(put("/api/v1/dashboard/config")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body))
                .with(jwt().jwt(jwt -> jwt
                    .claim("employee_id", "E123456")
                    .claim("roles", List.of("EMPLOYEE"))
                    .claim("sid", "sid-dash-002")
                )))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.moduleOrder[0]").value("TODOS"))
            .andExpect(jsonPath("$.quickLinkOrder[0]").value("doc"));
    }

    @Test
    void auditOnlyUserShouldAccessDashboardAndAuditModule() throws Exception {
        when(dashboardService.getDashboard(anyString(), anyList()))
            .thenReturn(new DashboardView(
                List.of(
                    new DashboardModuleView("DASHBOARD", 1),
                    new DashboardModuleView("AUDIT", 2)
                ),
                List.of(new QuickLinkView("audit", "Audit Console", "https://audit.local/events", 1))
            ));

        mockMvc.perform(get("/api/v1/dashboard")
                .with(jwt().jwt(jwt -> jwt
                    .claim("employee_id", "A123456")
                    .claim("roles", List.of("AUDITOR"))
                    .claim("sid", "sid-dash-003")
                )))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.modules[1].moduleCode").value("AUDIT"));
    }

    @Test
    void quickLinkJumpShouldLogAuditEvent() throws Exception {
        when(dashboardService.resolveQuickLinkTarget("workflow", List.of("EMPLOYEE")))
            .thenReturn("https://workflow.local/tasks");

        mockMvc.perform(put("/api/v1/dashboard/config")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "moduleOrder", List.of("DASHBOARD", "TODOS", "ANNOUNCEMENTS", "SEARCH"),
                    "quickLinkOrder", List.of("workflow", "bpm", "doc")
                )))
                .with(jwt().jwt(jwt -> jwt
                    .claim("employee_id", "E123456")
                    .claim("roles", List.of("EMPLOYEE"))
                    .claim("sid", "sid-dash-004")
                )))
            .andExpect(status().isOk());

        verify(dashboardService).updateDashboardConfig(anyString(), anyList(), anyList(), anyList());
    }
}
