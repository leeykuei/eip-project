package com.bank.eip.infrastructure.persistence.announcement;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AnnouncementWorkflowEventJpaRepository
        extends JpaRepository<AnnouncementWorkflowEventEntity, Long> {
}
