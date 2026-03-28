package com.bank.eip.application.dashboard;

import java.util.List;

public record DashboardView(
    List<DashboardModuleView> modules,
    List<QuickLinkView> quickLinks
) {
}
