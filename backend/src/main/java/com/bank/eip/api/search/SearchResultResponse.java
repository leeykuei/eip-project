package com.bank.eip.api.search;

public record SearchResultResponse(
    String resultId,
    String sourceType,
    String sourceSystem,
    String title,
    String summary,
    String visibilityState,
    String targetUrl
) {
}
