package com.bank.eip.api.dashboard;

import com.bank.eip.application.audit.AuditLogService;
import com.bank.eip.application.dashboard.DashboardConfigView;
import com.bank.eip.application.dashboard.DashboardService;
import com.bank.eip.application.dashboard.DashboardView;
import com.bank.eip.domain.audit.AuditEvent;
import com.bank.eip.domain.audit.AuditEventType;
import com.bank.eip.domain.audit.AuditResult;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;
    private final AuditLogService auditLogService;
    private final ObjectMapper objectMapper;

    public DashboardController(
        DashboardService dashboardService,
        AuditLogService auditLogService,
        ObjectMapper objectMapper
    ) {
        this.dashboardService = dashboardService;
        this.auditLogService = auditLogService;
        this.objectMapper = objectMapper;
    }

    @GetMapping
    public DashboardResponse getDashboard(JwtAuthenticationToken authentication) {
        Jwt jwt = authentication.getToken();
        String employeeId = claimOrFallback(jwt, "employee_id", authentication.getName());
        List<String> roles = extractRoles(authentication);
        ensureBusinessRole(roles);

        DashboardView dashboard = dashboardService.getDashboard(employeeId, roles);
        return new DashboardResponse(
            dashboard.modules().stream()
                .map(module -> new DashboardModuleResponse(module.moduleCode(), module.order()))
                .toList(),
            dashboard.quickLinks().stream()
                .map(link -> new QuickLinkResponse(link.quickLinkId(), link.name(), link.targetUrl(), link.order()))
                .toList()
        );
    }

    @GetMapping("/config")
    public DashboardConfigResponse getDashboardConfig(JwtAuthenticationToken authentication) {
        Jwt jwt = authentication.getToken();
        String employeeId = claimOrFallback(jwt, "employee_id", authentication.getName());
        List<String> roles = extractRoles(authentication);
        ensureBusinessRole(roles);

        DashboardConfigView config = dashboardService.getDashboardConfig(employeeId, roles);
        return new DashboardConfigResponse(
            config.rolePresetCode(),
            config.moduleOrder(),
            config.quickLinkOrder(),
            config.updatedAt()
        );
    }

    @PutMapping("/config")
    public DashboardConfigResponse updateDashboardConfig(
        @Valid @RequestBody UpdateDashboardConfigRequest request,
        JwtAuthenticationToken authentication
    ) {
        Jwt jwt = authentication.getToken();
        String employeeId = claimOrFallback(jwt, "employee_id", authentication.getName());
        List<String> roles = extractRoles(authentication);
        ensureBusinessRole(roles);

        DashboardConfigView config = dashboardService.updateDashboardConfig(
            employeeId,
            roles,
            request.moduleOrder(),
            request.quickLinkOrder()
        );
        return new DashboardConfigResponse(
            config.rolePresetCode(),
            config.moduleOrder(),
            config.quickLinkOrder(),
            config.updatedAt()
        );
    }

    @PostMapping("/quick-links/{quickLinkId}/jump")
    @ResponseStatus(HttpStatus.OK)
    public Map<String, String> quickLinkJump(
        @PathVariable String quickLinkId,
        JwtAuthenticationToken authentication
    ) {
        List<String> roles = extractRoles(authentication);
        ensureBusinessRole(roles);

        String targetUrl = dashboardService.resolveQuickLinkTarget(quickLinkId, roles);
        Jwt jwt = authentication.getToken();
        String employeeId = claimOrFallback(jwt, "employee_id", authentication.getName());
        String sessionId = claimOrFallback(jwt, "sid", jwt.getId());

        auditLogService.log(new AuditEvent(
            AuditEventType.JUMP_TO_SYSTEM,
            employeeId,
            sessionId,
            "quick_link",
            quickLinkId,
            AuditResult.SUCCESS,
            OffsetDateTime.now(),
            toDetailsJson(targetUrl)
        ));

        return Map.of("targetUrl", targetUrl);
    }

    private List<String> extractRoles(JwtAuthenticationToken authentication) {
        return authentication.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .filter(authority -> authority.startsWith("ROLE_"))
            .map(authority -> authority.substring("ROLE_".length()))
            .toList();
    }

    private void ensureBusinessRole(List<String> roles) {
        if (roles.isEmpty()) {
            throw new AccessDeniedException("No business role assigned for dashboard access");
        }
    }

    private String claimOrFallback(Jwt jwt, String claimName, String fallback) {
        String value = jwt.getClaimAsString(claimName);
        if (value != null && !value.isBlank()) {
            return value;
        }
        return fallback;
    }

    private String toDetailsJson(String targetUrl) {
        try {
            return objectMapper.writeValueAsString(Map.of("targetUrl", targetUrl));
        } catch (JsonProcessingException ex) {
            return null;
        }
    }
}
