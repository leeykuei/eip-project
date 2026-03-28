package com.bank.eip.api.search;

import com.bank.eip.application.search.SearchAggregationService;
import com.bank.eip.domain.search.SearchResult;
import java.util.List;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/search")
public class SearchController {

    private final SearchAggregationService searchAggregationService;

    public SearchController(SearchAggregationService searchAggregationService) {
        this.searchAggregationService = searchAggregationService;
    }

    @GetMapping
    public SearchResponseWrapper search(
        @RequestParam("keyword") String keyword,
        @RequestParam(name = "sourceType", required = false) String sourceType,
        JwtAuthenticationToken authentication
    ) {
        Jwt jwt = authentication.getToken();
        String employeeId = claimOrFallback(jwt, "employee_id", authentication.getName());
        String sessionId = claimOrFallback(jwt, "sid", jwt.getId());
        List<String> roles = getRoles(jwt);

        List<SearchResult> results = searchAggregationService.search(keyword, sourceType, employeeId, sessionId, roles);
        List<SearchResultResponse> items = results.stream()
            .map(r -> new SearchResultResponse(
                r.resultId(),
                r.sourceType(),
                r.sourceSystem(),
                r.title(),
                r.summary(),
                r.visibilityState(),
                "RESTRICTED".equals(r.visibilityState()) ? null : r.targetUrl()
            ))
            .toList();
        return new SearchResponseWrapper(items);
    }

    @SuppressWarnings("unchecked")
    private List<String> getRoles(Jwt jwt) {
        Object rolesObj = jwt.getClaim("roles");
        if (rolesObj instanceof List<?> list) {
            return list.stream().map(Object::toString).toList();
        }
        return List.of();
    }

    private String claimOrFallback(Jwt jwt, String claim, String fallback) {
        String value = jwt.getClaimAsString(claim);
        return (value != null && !value.isBlank()) ? value : fallback;
    }
}
