package com.bank.eip.domain.todo;

import java.time.OffsetDateTime;

public record TodoItem(
    String todoId,
    String sourceSystem,
    String sourceReferenceId,
    String title,
    String status,
    String priority,
    String assignedEmployeeId,
    OffsetDateTime dueAt,
    OffsetDateTime sourceUpdatedAt,
    String navigationUrl
) {
}
