package com.bank.eip.api.dashboard;

import java.time.OffsetDateTime;
import java.util.List;

public record DashboardConfigResponse(
    String rolePresetCode,
    List<String> moduleOrder,
    List<String> quickLinkOrder,
    OffsetDateTime updatedAt
) {
}
