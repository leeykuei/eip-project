package com.bank.eip.infrastructure.integration.search;

import com.bank.eip.domain.search.SearchResult;
import com.bank.eip.domain.search.SearchSourceAdapter;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class DocumentSearchAdapter implements SearchSourceAdapter {

    @Override
    public String sourceType() {
        return "DOCUMENT";
    }

    @Override
    public List<SearchResult> search(String keyword, String employeeId, List<String> roles) {
        // Stub adapter: returns empty list; real integration would call document service
        return List.of();
    }
}
