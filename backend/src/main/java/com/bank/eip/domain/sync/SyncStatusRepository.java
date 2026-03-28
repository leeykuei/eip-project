package com.bank.eip.domain.sync;

import java.util.List;
import java.util.Optional;

public interface SyncStatusRepository {

    Optional<SourceSyncStatus> findBySourceSystem(String sourceSystem);

    List<SourceSyncStatus> findAllBySourceSystems(List<String> sourceSystems);

    void save(SourceSyncStatus status);
}
