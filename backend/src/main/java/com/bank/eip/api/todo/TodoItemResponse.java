package com.bank.eip.api.todo;

import java.time.OffsetDateTime;

public record TodoItemResponse(
    String todoId,
    String sourceSystem,
    String title,
    String status,
    String priority,
    OffsetDateTime sourceUpdatedAt,
    OffsetDateTime dueAt,
    String navigationUrl
) {
}
