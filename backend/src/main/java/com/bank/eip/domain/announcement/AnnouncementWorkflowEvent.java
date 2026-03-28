package com.bank.eip.domain.announcement;

import java.time.OffsetDateTime;

public record AnnouncementWorkflowEvent(
    Long eventId,
    String announcementId,
    AnnouncementWorkflowState fromState,
    AnnouncementWorkflowState toState,
    String actedBy,
    OffsetDateTime actedAt,
    String comment
) {
}
