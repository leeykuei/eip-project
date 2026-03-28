package com.bank.eip.integration;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bank.eip.api.todo.TodoController;
import com.bank.eip.application.audit.AuditLogService;
import com.bank.eip.application.todo.TodoAggregateView;
import com.bank.eip.application.todo.TodoAggregationService;
import com.bank.eip.domain.sync.SourceSyncStatus;
import com.bank.eip.domain.sync.SyncState;
import com.bank.eip.domain.todo.TodoItem;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(TodoController.class)
class TodoControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TodoAggregationService todoAggregationService;

    @MockBean
    private AuditLogService auditLogService;

    @Test
    void shouldReturnAggregatedTodosWithSyncStatuses() throws Exception {
        TodoItem item = new TodoItem(
            "WF-E123456-001",
            "WORKFLOW",
            "WF-REF-001",
            "Workflow approval pending",
            "OPEN",
            "HIGH",
            "E123456",
            OffsetDateTime.parse("2026-03-27T08:00:00+08:00"),
            OffsetDateTime.parse("2026-03-26T08:00:00+08:00"),
            "https://workflow.local/tasks/WF-REF-001"
        );

        SourceSyncStatus syncStatus = new SourceSyncStatus(
            "WORKFLOW",
            SyncState.STALE,
            OffsetDateTime.parse("2026-03-26T07:30:00+08:00"),
            OffsetDateTime.parse("2026-03-26T08:00:00+08:00"),
            "Source unavailable, using last successful snapshot"
        );

        when(todoAggregationService.getTodos(any(), any()))
            .thenReturn(new TodoAggregateView(List.of(item), List.of(syncStatus)));

        mockMvc.perform(get("/api/v1/todos")
                .with(jwt().jwt(jwt -> jwt
                    .claim("employee_id", "E123456")
                    .claim("roles", List.of("EMPLOYEE"))
                    .claim("sid", "sid-002")
                )))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.items[0].todoId").value("WF-E123456-001"))
            .andExpect(jsonPath("$.syncStatuses[0].sourceSystem").value("WORKFLOW"))
            .andExpect(jsonPath("$.syncStatuses[0].state").value("STALE"));
    }

    @Test
    void shouldReturnJumpTargetUrl() throws Exception {
        when(todoAggregationService.resolveTodoNavigation("E123456", "WF-E123456-001"))
            .thenReturn("https://workflow.local/tasks/WF-REF-001");

        mockMvc.perform(post("/api/v1/todos/WF-E123456-001/jump")
                .with(jwt().jwt(jwt -> jwt
                    .claim("employee_id", "E123456")
                    .claim("roles", List.of("EMPLOYEE"))
                    .claim("sid", "sid-002")
                )))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.targetUrl").value("https://workflow.local/tasks/WF-REF-001"));

        verify(auditLogService).log(any());
    }
}
