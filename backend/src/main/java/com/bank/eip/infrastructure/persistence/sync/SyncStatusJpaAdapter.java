package com.bank.eip.infrastructure.persistence.sync;

import com.bank.eip.domain.sync.SourceSyncStatus;
import com.bank.eip.domain.sync.SyncState;
import com.bank.eip.domain.sync.SyncStatusRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class SyncStatusJpaAdapter implements SyncStatusRepository {

    private final SyncStatusJpaRepository repository;

    public SyncStatusJpaAdapter(SyncStatusJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<SourceSyncStatus> findBySourceSystem(String sourceSystem) {
        return repository.findBySourceSystem(sourceSystem).map(this::toDomain);
    }

    @Override
    public List<SourceSyncStatus> findAllBySourceSystems(List<String> sourceSystems) {
        return repository.findBySourceSystemIn(sourceSystems).stream().map(this::toDomain).toList();
    }

    @Override
    public void save(SourceSyncStatus status) {
        SyncStatusEntity entity = repository.findBySourceSystem(status.sourceSystem()).orElseGet(SyncStatusEntity::new);
        entity.setSourceSystem(status.sourceSystem());
        entity.setLastSuccessAt(status.lastSuccessAt());
        entity.setLastAttemptAt(status.lastAttemptAt());
        entity.setState(status.state().name());
        entity.setMessage(status.message());
        repository.save(entity);
    }

    private SourceSyncStatus toDomain(SyncStatusEntity entity) {
        return new SourceSyncStatus(
            entity.getSourceSystem(),
            SyncState.valueOf(entity.getState()),
            entity.getLastSuccessAt(),
            entity.getLastAttemptAt(),
            entity.getMessage()
        );
    }
}
