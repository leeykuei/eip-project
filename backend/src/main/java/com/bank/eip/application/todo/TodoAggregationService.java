package com.bank.eip.application.todo;

import com.bank.eip.application.audit.AuditLogService;
import com.bank.eip.domain.audit.AuditEvent;
import com.bank.eip.domain.audit.AuditEventType;
import com.bank.eip.domain.audit.AuditResult;
import com.bank.eip.domain.sync.SourceSyncStatus;
import com.bank.eip.domain.sync.SyncState;
import com.bank.eip.domain.sync.SyncStatusRepository;
import com.bank.eip.domain.todo.TodoItem;
import com.bank.eip.domain.todo.TodoRepository;
import com.bank.eip.infrastructure.integration.todo.TodoSourceAdapter;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.springframework.stereotype.Service;

@Service
public class TodoAggregationService {

    // T045: Each source adapter has at most 5 seconds to respond before falling back to cached data
    private static final long ADAPTER_TIMEOUT_SECONDS = 5L;

    private final List<TodoSourceAdapter> adapters;
    private final TodoRepository todoRepository;
    private final SyncStatusRepository syncStatusRepository;
    private final AuditLogService auditLogService;
    private final ExecutorService adapterExecutor;

    public TodoAggregationService(
        List<TodoSourceAdapter> adapters,
        TodoRepository todoRepository,
        SyncStatusRepository syncStatusRepository,
        AuditLogService auditLogService
    ) {
        this.adapters = adapters;
        this.todoRepository = todoRepository;
        this.syncStatusRepository = syncStatusRepository;
        this.auditLogService = auditLogService;
        this.adapterExecutor = Executors.newVirtualThreadPerTaskExecutor();
    }

    public TodoAggregateView getTodos(String employeeId, String sessionId) {
        List<TodoItem> aggregated = new ArrayList<>();
        List<SourceSyncStatus> statuses = new ArrayList<>();

        // T045: Fetch from all source adapters in parallel; each bounded by ADAPTER_TIMEOUT_SECONDS
        List<CompletableFuture<AdapterResult>> futures = adapters.stream()
            .map(adapter -> CompletableFuture
                .supplyAsync(() -> fetchFromAdapter(adapter, employeeId), adapterExecutor)
                .orTimeout(ADAPTER_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .exceptionally(ex -> fallbackResult(adapter, employeeId)))
            .toList();

        for (CompletableFuture<AdapterResult> future : futures) {
            AdapterResult result = future.join();
            aggregated.addAll(result.items());
            statuses.add(result.status());
            if (result.itemsToUpsert() != null) {
                todoRepository.upsertAll(result.itemsToUpsert());
            }
            syncStatusRepository.save(result.status());
        }

        List<TodoItem> sortedItems = aggregated.stream()
            .sorted(Comparator.comparing(TodoItem::sourceUpdatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
            .toList();

        auditLogService.log(new AuditEvent(
            AuditEventType.TODO_VIEW,
            employeeId,
            sessionId,
            "todo",
            "list",
            AuditResult.SUCCESS,
            OffsetDateTime.now(),
            "{\"count\":" + sortedItems.size() + "}"
        ));

        return new TodoAggregateView(sortedItems, statuses.stream()
            .sorted(Comparator.comparing(SourceSyncStatus::sourceSystem))
            .toList());
    }

    public String resolveTodoNavigation(String employeeId, String todoId) {
        return todoRepository.findByAssignedEmployeeId(employeeId).stream()
            .filter(item -> item.todoId().equals(todoId))
            .map(TodoItem::navigationUrl)
            .findFirst()
            .orElse("/");
    }

    private AdapterResult fetchFromAdapter(TodoSourceAdapter adapter, String employeeId) {
        String sourceSystem = adapter.sourceSystem();
        OffsetDateTime now = OffsetDateTime.now();
        List<TodoItem> latest = adapter.fetchTodos(employeeId);
        SourceSyncStatus status = new SourceSyncStatus(sourceSystem, SyncState.FRESH, now, now, null);
        return new AdapterResult(latest, latest, status);
    }

    private AdapterResult fallbackResult(TodoSourceAdapter adapter, String employeeId) {
        String sourceSystem = adapter.sourceSystem();
        OffsetDateTime now = OffsetDateTime.now();
        List<TodoItem> cached = todoRepository.findByAssignedEmployeeIdAndSourceSystem(employeeId, sourceSystem);
        OffsetDateTime lastSuccessAt = syncStatusRepository.findBySourceSystem(sourceSystem)
            .map(SourceSyncStatus::lastSuccessAt)
            .orElse(null);
        SourceSyncStatus status = new SourceSyncStatus(
            sourceSystem, SyncState.ERROR, lastSuccessAt, now,
            "Source unavailable, using last successful snapshot");
        return new AdapterResult(cached, null, status);
    }

    private record AdapterResult(List<TodoItem> items, List<TodoItem> itemsToUpsert, SourceSyncStatus status) {}
}
