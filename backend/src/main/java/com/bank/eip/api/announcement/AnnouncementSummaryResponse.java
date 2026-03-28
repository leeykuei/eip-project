package com.bank.eip.api.announcement;

import java.time.OffsetDateTime;

public record AnnouncementSummaryResponse(
    String announcementId,
    String title,
    String summary,
    String workflowState,
    OffsetDateTime effectiveFrom,
    OffsetDateTime effectiveTo
) {
}
