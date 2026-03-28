package com.bank.eip.domain.search;

public record SearchResult(
    String resultId,
    String sourceType,
    String sourceSystem,
    String title,
    String summary,
    String targetUrl,
    String visibilityState
) {
}
