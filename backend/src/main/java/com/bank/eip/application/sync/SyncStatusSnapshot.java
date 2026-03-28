package com.bank.eip.application.sync;

import com.bank.eip.domain.sync.SourceSyncStatus;
import java.time.OffsetDateTime;
import java.util.List;

public record SyncStatusSnapshot(
    List<SourceSyncStatus> statuses,
    boolean staleDataPresent,
    OffsetDateTime latestSuccessAt
) {
}
