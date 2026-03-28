package com.bank.eip.api.announcement;

import java.time.OffsetDateTime;

public record AnnouncementDetailResponse(
    String announcementId,
    String title,
    String summary,
    String content,
    String targetAudience,
    String workflowState,
    OffsetDateTime effectiveFrom,
    OffsetDateTime effectiveTo
) {
}
