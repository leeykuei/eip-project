package com.bank.eip.api.todo;

import java.util.List;

public record TodoListResponse(
    List<TodoItemResponse> items,
    List<SyncStatusResponse> syncStatuses
) {
}
