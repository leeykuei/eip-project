package com.bank.eip.api.todo;

import java.time.OffsetDateTime;

public record SyncStatusResponse(
    String sourceSystem,
    String state,
    OffsetDateTime lastSuccessAt,
    OffsetDateTime lastAttemptAt,
    String message
) {
}
