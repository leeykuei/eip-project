package com.bank.eip.application.dashboard;

import java.time.OffsetDateTime;
import java.util.List;

public record DashboardConfigView(
    String rolePresetCode,
    List<String> moduleOrder,
    List<String> quickLinkOrder,
    OffsetDateTime updatedAt
) {
}
