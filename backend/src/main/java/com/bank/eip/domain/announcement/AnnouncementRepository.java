package com.bank.eip.domain.announcement;

import java.util.List;
import java.util.Optional;

public interface AnnouncementRepository {
    Announcement save(Announcement announcement);
    Optional<Announcement> findById(String announcementId);
    List<Announcement> findAll();
    List<Announcement> findByState(AnnouncementWorkflowState state);
    void saveWorkflowEvent(AnnouncementWorkflowEvent event);
}
