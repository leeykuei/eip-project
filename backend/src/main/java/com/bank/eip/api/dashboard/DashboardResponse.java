package com.bank.eip.api.dashboard;

import java.util.List;

public record DashboardResponse(
    List<DashboardModuleResponse> modules,
    List<QuickLinkResponse> quickLinks
) {
}
