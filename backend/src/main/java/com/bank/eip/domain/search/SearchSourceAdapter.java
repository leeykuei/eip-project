package com.bank.eip.domain.search;

import java.util.List;

public interface SearchSourceAdapter {
    String sourceType();
    List<SearchResult> search(String keyword, String employeeId, List<String> roles);
}
