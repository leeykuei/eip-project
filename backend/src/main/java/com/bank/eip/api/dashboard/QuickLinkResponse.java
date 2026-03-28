package com.bank.eip.api.dashboard;

public record QuickLinkResponse(
    String quickLinkId,
    String name,
    String targetUrl,
    int order
) {
}
