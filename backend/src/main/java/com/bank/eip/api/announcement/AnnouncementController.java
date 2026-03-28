package com.bank.eip.api.announcement;

import com.bank.eip.application.announcement.AnnouncementService;
import com.bank.eip.domain.announcement.Announcement;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/announcements")
public class AnnouncementController {

    private static final List<String> ANNOUNCEMENT_CREATOR_ROLES = List.of("ANNOUNCEMENT_MANAGER");
    private static final List<String> APPROVER_ROLES = List.of("MANAGER", "ADMIN");
    private static final List<String> WITHDRAW_ROLES = List.of("MANAGER", "ADMIN", "ANNOUNCEMENT_MANAGER");

    private final AnnouncementService announcementService;

    public AnnouncementController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    @GetMapping
    public AnnouncementListResponse getAnnouncements(
        @RequestParam(name = "state", required = false) String state,
        JwtAuthenticationToken authentication
    ) {
        Jwt jwt = authentication.getToken();
        String employeeId = claimOrFallback(jwt, "employee_id", authentication.getName());
        String sessionId = claimOrFallback(jwt, "sid", jwt.getId());
        List<String> roles = getRoles(jwt);

        List<Announcement> announcements = announcementService.getAnnouncements(employeeId, sessionId, roles, state);
        List<AnnouncementSummaryResponse> items = announcements.stream()
            .map(this::toSummaryResponse)
            .toList();
        return new AnnouncementListResponse(items);
    }

    @GetMapping("/{announcementId}")
    public AnnouncementDetailResponse getAnnouncementById(
        @PathVariable String announcementId,
        JwtAuthenticationToken authentication
    ) {
        Jwt jwt = authentication.getToken();
        String employeeId = claimOrFallback(jwt, "employee_id", authentication.getName());
        String sessionId = claimOrFallback(jwt, "sid", jwt.getId());
        List<String> roles = getRoles(jwt);

        Announcement announcement = announcementService.getById(announcementId, employeeId, sessionId, roles);
        return toDetailResponse(announcement);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AnnouncementDetailResponse createAnnouncement(
        @Valid @RequestBody CreateAnnouncementRequest request,
        JwtAuthenticationToken authentication
    ) {
        Jwt jwt = authentication.getToken();
        String employeeId = claimOrFallback(jwt, "employee_id", authentication.getName());
        String sessionId = claimOrFallback(jwt, "sid", jwt.getId());
        List<String> roles = getRoles(jwt);

        requireAnyRole(roles, ANNOUNCEMENT_CREATOR_ROLES,
            "Only ANNOUNCEMENT_MANAGER can create announcements");

        Announcement announcement = announcementService.createDraft(
            employeeId,
            sessionId,
            request.title(),
            request.summary(),
            request.content(),
            request.targetAudience(),
            request.effectiveFrom(),
            request.effectiveTo()
        );
        return toDetailResponse(announcement);
    }

    @PostMapping("/{announcementId}/review")
    public AnnouncementDetailResponse submitForReview(
        @PathVariable String announcementId,
        JwtAuthenticationToken authentication
    ) {
        Jwt jwt = authentication.getToken();
        String employeeId = claimOrFallback(jwt, "employee_id", authentication.getName());
        String sessionId = claimOrFallback(jwt, "sid", jwt.getId());
        List<String> roles = getRoles(jwt);

        requireAnyRole(roles, ANNOUNCEMENT_CREATOR_ROLES,
            "Only ANNOUNCEMENT_MANAGER can submit for review");

        return toDetailResponse(announcementService.submitForReview(employeeId, sessionId, announcementId));
    }

    @PostMapping("/{announcementId}/approve")
    public AnnouncementDetailResponse approve(
        @PathVariable String announcementId,
        JwtAuthenticationToken authentication
    ) {
        Jwt jwt = authentication.getToken();
        String employeeId = claimOrFallback(jwt, "employee_id", authentication.getName());
        String sessionId = claimOrFallback(jwt, "sid", jwt.getId());
        List<String> roles = getRoles(jwt);

        requireAnyRole(roles, APPROVER_ROLES, "Only MANAGER or ADMIN can approve announcements");

        return toDetailResponse(announcementService.approve(employeeId, sessionId, announcementId));
    }

    @PostMapping("/{announcementId}/publish")
    public AnnouncementDetailResponse publish(
        @PathVariable String announcementId,
        JwtAuthenticationToken authentication
    ) {
        Jwt jwt = authentication.getToken();
        String employeeId = claimOrFallback(jwt, "employee_id", authentication.getName());
        String sessionId = claimOrFallback(jwt, "sid", jwt.getId());
        List<String> roles = getRoles(jwt);

        requireAnyRole(roles, APPROVER_ROLES, "Only MANAGER or ADMIN can publish announcements");

        return toDetailResponse(announcementService.publish(employeeId, sessionId, announcementId));
    }

    @PostMapping("/{announcementId}/withdraw")
    public AnnouncementDetailResponse withdraw(
        @PathVariable String announcementId,
        JwtAuthenticationToken authentication
    ) {
        Jwt jwt = authentication.getToken();
        String employeeId = claimOrFallback(jwt, "employee_id", authentication.getName());
        String sessionId = claimOrFallback(jwt, "sid", jwt.getId());
        List<String> roles = getRoles(jwt);

        requireAnyRole(roles, WITHDRAW_ROLES, "Only MANAGER, ADMIN, or ANNOUNCEMENT_MANAGER can withdraw");

        return toDetailResponse(announcementService.withdraw(employeeId, sessionId, announcementId));
    }

    private void requireAnyRole(List<String> userRoles, List<String> requiredRoles, String message) {
        boolean hasRole = userRoles.stream().anyMatch(requiredRoles::contains);
        if (!hasRole) {
            throw new AccessDeniedException(message);
        }
    }

    private AnnouncementSummaryResponse toSummaryResponse(Announcement a) {
        return new AnnouncementSummaryResponse(
            a.announcementId(),
            a.title(),
            a.summary(),
            a.workflowState().name(),
            a.effectiveFrom(),
            a.effectiveTo()
        );
    }

    private AnnouncementDetailResponse toDetailResponse(Announcement a) {
        return new AnnouncementDetailResponse(
            a.announcementId(),
            a.title(),
            a.summary(),
            a.content(),
            a.targetAudience(),
            a.workflowState().name(),
            a.effectiveFrom(),
            a.effectiveTo()
        );
    }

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
