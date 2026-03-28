package com.bank.eip.integration;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.ArgumentMatchers.argThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bank.eip.api.announcement.AnnouncementController;
import com.bank.eip.application.announcement.AnnouncementService;
import com.bank.eip.application.audit.AuditLogService;
import com.bank.eip.domain.announcement.Announcement;
import com.bank.eip.domain.announcement.AnnouncementWorkflowState;
import com.bank.eip.domain.audit.AuditEventType;
import com.bank.eip.domain.audit.AuditResult;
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

@WebMvcTest(AnnouncementController.class)
class AnnouncementControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AnnouncementService announcementService;

    @MockBean
    private AuditLogService auditLogService;

    private static final OffsetDateTime FROM = OffsetDateTime.parse("2026-04-01T00:00:00+08:00");
    private static final OffsetDateTime TO = OffsetDateTime.parse("2026-04-30T00:00:00+08:00");

    private Announcement sampleAnnouncement(AnnouncementWorkflowState state) {
        return new Announcement(
            "ann-001",
            "Test Announcement",
            "Summary",
            "Content body",
            "ALL",
            FROM,
            TO,
            state,
            "E100001",
            "E100001",
            OffsetDateTime.now(),
            OffsetDateTime.now()
        );
    }

    @Test
    void employeeShouldOnlySeePublishedAnnouncements() throws Exception {
        when(announcementService.getAnnouncements(any(), any(), anyList(), any()))
            .thenReturn(List.of(sampleAnnouncement(AnnouncementWorkflowState.PUBLISHED)));

        mockMvc.perform(get("/api/v1/announcements")
                .with(jwt().jwt(jwt -> jwt
                    .claim("employee_id", "E123456")
                    .claim("roles", List.of("EMPLOYEE"))
                    .claim("sid", "sid-003")
                )))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.items[0].announcementId").value("ann-001"))
            .andExpect(jsonPath("$.items[0].workflowState").value("PUBLISHED"));

        verify(auditLogService).log(argThat(e -> e.eventType() == AuditEventType.ANNOUNCEMENT_ACCESS));
    }

    @Test
    void announcementManagerCanCreateDraft() throws Exception {
        when(announcementService.createDraft(anyString(), anyString(), anyString(), anyString(),
            anyString(), anyString(), any(), any()))
            .thenReturn(sampleAnnouncement(AnnouncementWorkflowState.DRAFT));

        Map<String, Object> body = Map.of(
            "title", "Test Announcement",
            "summary", "Summary",
            "content", "Content body",
            "targetAudience", "ALL",
            "effectiveFrom", "2026-04-01T00:00:00+08:00",
            "effectiveTo", "2026-04-30T00:00:00+08:00"
        );

        mockMvc.perform(post("/api/v1/announcements")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body))
                .with(jwt().jwt(jwt -> jwt
                    .claim("employee_id", "E100001")
                    .claim("roles", List.of("ANNOUNCEMENT_MANAGER"))
                    .claim("sid", "sid-004")
                )))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.announcementId").value("ann-001"))
            .andExpect(jsonPath("$.workflowState").value("DRAFT"));

        verify(auditLogService).log(argThat(e ->
            e.eventType() == AuditEventType.ANNOUNCEMENT_STATE_CHANGE && e.result() == AuditResult.SUCCESS));
    }

    @Test
    void employeeCannotCreateAnnouncement() throws Exception {
        Map<String, Object> body = Map.of(
            "title", "Test",
            "summary", "S",
            "content", "C",
            "targetAudience", "ALL",
            "effectiveFrom", "2026-04-01T00:00:00+08:00",
            "effectiveTo", "2026-04-30T00:00:00+08:00"
        );

        mockMvc.perform(post("/api/v1/announcements")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body))
                .with(jwt().jwt(jwt -> jwt
                    .claim("employee_id", "E999999")
                    .claim("roles", List.of("EMPLOYEE"))
                    .claim("sid", "sid-005")
                )))
            .andExpect(status().isForbidden());

        verify(auditLogService).log(argThat(e ->
            e.eventType() == AuditEventType.ACCESS_DENIED && e.result() == AuditResult.DENIED));
    }

    @Test
    void managerCanApproveAnnouncement() throws Exception {
        when(announcementService.approve(anyString(), anyString(), anyString()))
            .thenReturn(sampleAnnouncement(AnnouncementWorkflowState.APPROVED));

        mockMvc.perform(post("/api/v1/announcements/ann-001/approve")
                .with(jwt().jwt(jwt -> jwt
                    .claim("employee_id", "M100001")
                    .claim("roles", List.of("MANAGER"))
                    .claim("sid", "sid-006")
                )))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.workflowState").value("APPROVED"));

        verify(auditLogService).log(argThat(e ->
            e.eventType() == AuditEventType.ANNOUNCEMENT_STATE_CHANGE && e.result() == AuditResult.SUCCESS));
    }

    @Test
    void employeeCannotApproveAnnouncement() throws Exception {
        mockMvc.perform(post("/api/v1/announcements/ann-001/approve")
                .with(jwt().jwt(jwt -> jwt
                    .claim("employee_id", "E999999")
                    .claim("roles", List.of("EMPLOYEE"))
                    .claim("sid", "sid-007")
                )))
            .andExpect(status().isForbidden());
    }

    @Test
    void managerCanPublishApprovedAnnouncement() throws Exception {
        when(announcementService.publish(anyString(), anyString(), anyString()))
            .thenReturn(sampleAnnouncement(AnnouncementWorkflowState.PUBLISHED));

        mockMvc.perform(post("/api/v1/announcements/ann-001/publish")
                .with(jwt().jwt(jwt -> jwt
                    .claim("employee_id", "M100001")
                    .claim("roles", List.of("MANAGER"))
                    .claim("sid", "sid-008")
                )))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.workflowState").value("PUBLISHED"));

        verify(auditLogService).log(argThat(e ->
            e.eventType() == AuditEventType.ANNOUNCEMENT_STATE_CHANGE && e.result() == AuditResult.SUCCESS));
    }

    @Test
    void managerCanWithdrawPublishedAnnouncement() throws Exception {
        when(announcementService.withdraw(anyString(), anyString(), anyString()))
            .thenReturn(sampleAnnouncement(AnnouncementWorkflowState.WITHDRAWN));

        mockMvc.perform(post("/api/v1/announcements/ann-001/withdraw")
                .with(jwt().jwt(jwt -> jwt
                    .claim("employee_id", "M100001")
                    .claim("roles", List.of("MANAGER"))
                    .claim("sid", "sid-009")
                )))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.workflowState").value("WITHDRAWN"));
    }
}
