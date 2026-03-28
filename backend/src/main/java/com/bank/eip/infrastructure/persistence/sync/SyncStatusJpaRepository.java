package com.bank.eip.infrastructure.persistence.sync;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SyncStatusJpaRepository extends JpaRepository<SyncStatusEntity, Long> {

    Optional<SyncStatusEntity> findBySourceSystem(String sourceSystem);

    List<SyncStatusEntity> findBySourceSystemIn(List<String> sourceSystems);
}
