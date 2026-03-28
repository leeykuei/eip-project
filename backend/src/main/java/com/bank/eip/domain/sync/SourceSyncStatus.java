package com.bank.eip.domain.sync;

import java.time.OffsetDateTime;

public record SourceSyncStatus(
    String sourceSystem,
    SyncState state,
    OffsetDateTime lastSuccessAt,
    OffsetDateTime lastAttemptAt,
    String message
) {
    public boolean isStale() {
        return state == SyncState.STALE;
    }

    public boolean isError() {
        return state == SyncState.ERROR;
    }
}
