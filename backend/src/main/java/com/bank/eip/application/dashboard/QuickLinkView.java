package com.bank.eip.application.dashboard;

public record QuickLinkView(
    String quickLinkId,
    String name,
    String targetUrl,
    int order
) {
}
