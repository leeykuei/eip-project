package com.bank.eip.integration;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bank.eip.api.search.SearchController;
import com.bank.eip.application.audit.AuditLogService;
import com.bank.eip.application.search.SearchAggregationService;
import com.bank.eip.domain.audit.AuditEventType;
import com.bank.eip.domain.audit.AuditResult;
import com.bank.eip.domain.search.SearchResult;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(SearchController.class)
class SearchControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SearchAggregationService searchAggregationService;

    @MockBean
    private AuditLogService auditLogService;

    private SearchResult visibleResult() {
        return new SearchResult(
            "result-001",
            "ANNOUNCEMENT",
            "eip-internal",
            "Board Policy Update",
            "Summary of the policy changes.",
            "VISIBLE",
            "http://eip.bank.local/announcements/ann-001"
        );
    }

    private SearchResult restrictedResult() {
        return new SearchResult(
            "result-002",
            "DOCUMENT",
            "dms-system",
            "Classified Document",
            "Restricted content.",
            "RESTRICTED",
            "http://dms.bank.local/docs/classified-001"
        );
    }

    @Test
    void shouldReturnSearchResultsForAuthenticatedEmployee() throws Exception {
        when(searchAggregationService.search(anyString(), isNull(), anyString(), any(), anyList()))
            .thenReturn(List.of(visibleResult()));

        mockMvc.perform(get("/api/v1/search")
                .param("keyword", "policy")
                .with(jwt().jwt(jwt -> jwt
                    .claim("employee_id", "E123456")
                    .claim("roles", List.of("EMPLOYEE"))
                    .claim("sid", "sid-search-001")
                )))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.items[0].resultId").value("result-001"))
            .andExpect(jsonPath("$.items[0].title").value("Board Policy Update"))
            .andExpect(jsonPath("$.items[0].visibilityState").value("VISIBLE"))
            .andExpect(jsonPath("$.items[0].targetUrl").value("http://eip.bank.local/announcements/ann-001"));

        verify(auditLogService).log(argThat(e ->
            e.eventType() == AuditEventType.SEARCH_EXECUTE && e.result() == AuditResult.SUCCESS));
    }

    @Test
    void restrictedResultsShouldHaveNullTargetUrl() throws Exception {
        when(searchAggregationService.search(anyString(), isNull(), anyString(), any(), anyList()))
            .thenReturn(List.of(restrictedResult()));

        mockMvc.perform(get("/api/v1/search")
                .param("keyword", "classified")
                .with(jwt().jwt(jwt -> jwt
                    .claim("employee_id", "E123456")
                    .claim("roles", List.of("EMPLOYEE"))
                    .claim("sid", "sid-search-002")
                )))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.items[0].visibilityState").value("RESTRICTED"))
            .andExpect(jsonPath("$.items[0].targetUrl").doesNotExist());

        verify(auditLogService).log(argThat(e -> e.eventType() == AuditEventType.SEARCH_EXECUTE));
    }

    @Test
    void mixedResultsShouldPreserveVisibleTargetUrlAndNullifyRestricted() throws Exception {
        when(searchAggregationService.search(anyString(), isNull(), anyString(), any(), anyList()))
            .thenReturn(List.of(visibleResult(), restrictedResult()));

        mockMvc.perform(get("/api/v1/search")
                .param("keyword", "bank")
                .with(jwt().jwt(jwt -> jwt
                    .claim("employee_id", "E123456")
                    .claim("roles", List.of("EMPLOYEE"))
                    .claim("sid", "sid-search-003")
                )))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.items[0].targetUrl").value("http://eip.bank.local/announcements/ann-001"))
            .andExpect(jsonPath("$.items[1].targetUrl").doesNotExist());
    }

    @Test
    void searchWithSourceTypeFilterShouldPassItToService() throws Exception {
        when(searchAggregationService.search(anyString(), anyString(), anyString(), any(), anyList()))
            .thenReturn(List.of(visibleResult()));

        mockMvc.perform(get("/api/v1/search")
                .param("keyword", "policy")
                .param("sourceType", "ANNOUNCEMENT")
                .with(jwt().jwt(jwt -> jwt
                    .claim("employee_id", "E123456")
                    .claim("roles", List.of("EMPLOYEE"))
                    .claim("sid", "sid-search-004")
                )))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.items[0].sourceType").value("ANNOUNCEMENT"));

        verify(searchAggregationService).search(
            anyString(),
            argThat(s -> "ANNOUNCEMENT".equals(s)),
            anyString(),
            any(),
            anyList()
        );
    }
}
