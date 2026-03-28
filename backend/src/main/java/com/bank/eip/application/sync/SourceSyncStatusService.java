package com.bank.eip.application.sync;

import com.bank.eip.domain.sync.SourceSyncStatus;
import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class SourceSyncStatusService {

    public SyncStatusSnapshot summarize(List<SourceSyncStatus> statuses) {
        List<SourceSyncStatus> normalizedStatuses = statuses.stream()
            .sorted(Comparator.comparing(SourceSyncStatus::sourceSystem))
            .toList();

        boolean staleDataPresent = normalizedStatuses.stream().anyMatch(status -> status.isStale() || status.isError());
        OffsetDateTime latestSuccessAt = normalizedStatuses.stream()
            .map(SourceSyncStatus::lastSuccessAt)
            .filter(value -> value != null)
            .max(OffsetDateTime::compareTo)
            .orElse(null);

        return new SyncStatusSnapshot(normalizedStatuses, staleDataPresent, latestSuccessAt);
    }
}
