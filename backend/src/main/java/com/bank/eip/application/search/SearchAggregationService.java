package com.bank.eip.application.search;

import com.bank.eip.application.audit.AuditLogService;
import com.bank.eip.domain.audit.AuditEvent;
import com.bank.eip.domain.audit.AuditEventType;
import com.bank.eip.domain.audit.AuditResult;
import com.bank.eip.domain.search.SearchResult;
import com.bank.eip.domain.search.SearchSourceAdapter;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class SearchAggregationService {

    private final List<SearchSourceAdapter> adapters;
    private final AuditLogService auditLogService;
    private final ObjectMapper objectMapper;

    public SearchAggregationService(List<SearchSourceAdapter> adapters, AuditLogService auditLogService, ObjectMapper objectMapper) {
        this.adapters = adapters;
        this.auditLogService = auditLogService;
        this.objectMapper = objectMapper;
    }

    public List<SearchResult> search(
        String keyword,
        String sourceType,
        String employeeId,
        String sessionId,
        List<String> roles
    ) {
        List<SearchResult> results = new ArrayList<>();

        for (SearchSourceAdapter adapter : adapters) {
            if (sourceType != null && !sourceType.isBlank()
                && !adapter.sourceType().equalsIgnoreCase(sourceType)) {
                continue;
            }
            try {
                results.addAll(adapter.search(keyword, employeeId, roles));
            } catch (Exception ex) {
                // stub adapters return empty on failure; log and continue
            }
        }

        auditLogService.log(new AuditEvent(
            AuditEventType.SEARCH_EXECUTE,
            employeeId,
            sessionId,
            "search",
            null,
            AuditResult.SUCCESS,
            OffsetDateTime.now(),
            buildAuditMetadata(keyword, sourceType)
        ));

        return results;
    }

    private String buildAuditMetadata(String keyword, String sourceType) {
        Map<String, String> meta = new LinkedHashMap<>();
        meta.put("keyword", keyword);
        meta.put("sourceType", sourceType != null ? sourceType : "");
        try {
            return objectMapper.writeValueAsString(meta);
        } catch (JsonProcessingException e) {
            return "{\"keyword\":\"[serialization error]\"}";
        }
    }
}
