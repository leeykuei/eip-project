package com.bank.eip.domain.announcement;

import java.time.OffsetDateTime;

public record Announcement(
    String announcementId,
    String title,
    String summary,
    String content,
    String targetAudience,
    OffsetDateTime effectiveFrom,
    OffsetDateTime effectiveTo,
    AnnouncementWorkflowState workflowState,
    String createdBy,
    String updatedBy,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt
) {
}
