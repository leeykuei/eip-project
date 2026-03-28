package com.bank.eip.domain.identity;

import java.util.Set;

public record QuickLink(
    String quickLinkId,
    String name,
    String targetUrl,
    int defaultOrder,
    Set<String> roleVisibility
) {
}
