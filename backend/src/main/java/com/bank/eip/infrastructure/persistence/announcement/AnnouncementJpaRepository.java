package com.bank.eip.infrastructure.persistence.announcement;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AnnouncementJpaRepository extends JpaRepository<AnnouncementEntity, String> {
    List<AnnouncementEntity> findByWorkflowState(String workflowState);
}
