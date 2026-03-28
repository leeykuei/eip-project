package com.bank.eip.domain.dashboard;

import java.time.OffsetDateTime;
import java.util.List;

public record DashboardConfiguration(
    String employeeId,
    String rolePresetCode,
    List<String> moduleOrder,
    List<String> quickLinkOrder,
    OffsetDateTime updatedAt
) {
}
