package com.bank.eip.api.dashboard;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record UpdateDashboardConfigRequest(
    @NotEmpty List<String> moduleOrder,
    @NotEmpty List<String> quickLinkOrder
) {
}
