package com.bank.eip.infrastructure.scheduling;

import com.bank.eip.application.todo.TodoAggregationService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class TodoSyncScheduler {

    private final TodoAggregationService todoAggregationService;

    public TodoSyncScheduler(TodoAggregationService todoAggregationService) {
        this.todoAggregationService = todoAggregationService;
    }

    @Scheduled(fixedDelayString = "${app.sync.todo-refresh-ms:300000}")
    public void refreshSnapshotForDefaultDemoUser() {
        todoAggregationService.getTodos("E123456", "scheduler");
    }
}
