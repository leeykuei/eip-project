package com.bank.eip.api.todo;

import com.bank.eip.application.audit.AuditLogService;
import com.bank.eip.application.todo.TodoAggregateView;
import com.bank.eip.application.todo.TodoAggregationService;
import com.bank.eip.domain.audit.AuditEvent;
import com.bank.eip.domain.audit.AuditEventType;
import com.bank.eip.domain.audit.AuditResult;
import com.bank.eip.domain.todo.TodoItem;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/todos")
public class TodoController {

    private final TodoAggregationService todoAggregationService;
    private final AuditLogService auditLogService;
    private final ObjectMapper objectMapper;

    public TodoController(
        TodoAggregationService todoAggregationService,
        AuditLogService auditLogService,
        ObjectMapper objectMapper
    ) {
        this.todoAggregationService = todoAggregationService;
        this.auditLogService = auditLogService;
        this.objectMapper = objectMapper;
    }

    @GetMapping
    public TodoListResponse getTodos(
        @RequestParam(name = "status", required = false) String status,
        JwtAuthenticationToken authentication
    ) {
        Jwt jwt = authentication.getToken();
        String employeeId = claimOrFallback(jwt, "employee_id", authentication.getName());
        String sessionId = claimOrFallback(jwt, "sid", jwt.getId());

        TodoAggregateView view = todoAggregationService.getTodos(employeeId, sessionId);

        List<TodoItemResponse> items = view.items().stream()
            .filter(item -> status == null || status.isBlank() || status.equalsIgnoreCase(item.status()))
            .map(this::toItemResponse)
            .toList();

        List<SyncStatusResponse> syncStatuses = view.syncStatuses().stream()
            .map(sync -> new SyncStatusResponse(
                sync.sourceSystem(),
                sync.state().name(),
                sync.lastSuccessAt(),
                sync.lastAttemptAt(),
                sync.message()
            ))
            .toList();

        return new TodoListResponse(items, syncStatuses);
    }

    @PostMapping("/{todoId}/jump")
    @ResponseStatus(HttpStatus.OK)
    public Map<String, String> jump(@PathVariable String todoId, JwtAuthenticationToken authentication) {
        Jwt jwt = authentication.getToken();
        String employeeId = claimOrFallback(jwt, "employee_id", authentication.getName());
        String sessionId = claimOrFallback(jwt, "sid", jwt.getId());

        String targetUrl = todoAggregationService.resolveTodoNavigation(employeeId, todoId);
        auditLogService.log(new AuditEvent(
            AuditEventType.JUMP_TO_SYSTEM,
            employeeId,
            sessionId,
            "todo",
            todoId,
            AuditResult.SUCCESS,
            OffsetDateTime.now(),
            toDetailsJson(targetUrl)
        ));

        return Map.of("targetUrl", targetUrl);
    }

    private TodoItemResponse toItemResponse(TodoItem item) {
        return new TodoItemResponse(
            item.todoId(),
            item.sourceSystem(),
            item.title(),
            item.status(),
            item.priority(),
            item.sourceUpdatedAt(),
            item.dueAt(),
            item.navigationUrl()
        );
    }

    private String claimOrFallback(Jwt jwt, String key, String fallback) {
        String value = jwt.getClaimAsString(key);
        if (value != null && !value.isBlank()) {
            return value;
        }
        return fallback;
    }

    private String toDetailsJson(String targetUrl) {
        try {
            return objectMapper.writeValueAsString(Map.of("targetUrl", targetUrl));
        } catch (JsonProcessingException ex) {
            return null;
        }
    }
}
