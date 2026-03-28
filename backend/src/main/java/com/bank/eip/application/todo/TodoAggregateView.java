package com.bank.eip.application.todo;

import com.bank.eip.domain.sync.SourceSyncStatus;
import com.bank.eip.domain.todo.TodoItem;
import java.util.List;

public record TodoAggregateView(
    List<TodoItem> items,
    List<SourceSyncStatus> syncStatuses
) {
}
