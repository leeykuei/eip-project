package com.bank.eip.api.search;

import java.util.List;

public record SearchResponseWrapper(List<SearchResultResponse> items) {
}
