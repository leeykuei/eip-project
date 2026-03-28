package com.bank.eip.application.dashboard;

import com.bank.eip.domain.dashboard.DashboardConfiguration;
import com.bank.eip.domain.dashboard.DashboardConfigurationRepository;
import com.bank.eip.domain.identity.QuickLink;
import com.bank.eip.domain.identity.QuickLinkRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    private static final List<String> DEFAULT_MODULES = List.of("DASHBOARD", "TODOS", "ANNOUNCEMENTS", "SEARCH");
    private static final Set<String> AUDIT_ROLES = Set.of("AUDITOR", "SECURITY_AUDITOR", "ADMIN");

    private final QuickLinkRepository quickLinkRepository;
    private final DashboardConfigurationRepository dashboardConfigurationRepository;

    public DashboardService(
        QuickLinkRepository quickLinkRepository,
        DashboardConfigurationRepository dashboardConfigurationRepository
    ) {
        this.quickLinkRepository = quickLinkRepository;
        this.dashboardConfigurationRepository = dashboardConfigurationRepository;
    }

    public DashboardView getDashboard(String employeeId, List<String> roles) {
        List<DashboardModuleView> modules = new ArrayList<>();
        List<String> visibleModules = resolveVisibleModules(roles);

        List<QuickLink> links = quickLinkRepository.findVisibleByRoles(roles);
        if (links.isEmpty()) {
            links = fallbackQuickLinks();
        }

        DashboardConfiguration configuration = dashboardConfigurationRepository.findByEmployeeId(employeeId)
            .orElse(defaultConfiguration(employeeId, roles, visibleModules, links));

        List<String> moduleOrder = applyPreferredOrder(visibleModules, configuration.moduleOrder());
        for (int i = 0; i < moduleOrder.size(); i++) {
            modules.add(new DashboardModuleView(moduleOrder.get(i), i + 1));
        }

        List<String> defaultQuickLinkOrder = links.stream()
            .sorted(Comparator.comparingInt(QuickLink::defaultOrder))
            .map(QuickLink::quickLinkId)
            .toList();
        List<String> preferredQuickLinkOrder = applyPreferredOrder(defaultQuickLinkOrder, configuration.quickLinkOrder());

        Map<String, QuickLink> quickLinkById = links.stream()
            .collect(java.util.stream.Collectors.toMap(QuickLink::quickLinkId, link -> link));

        List<QuickLinkView> quickLinks = new ArrayList<>();
        for (int i = 0; i < preferredQuickLinkOrder.size(); i++) {
            QuickLink link = quickLinkById.get(preferredQuickLinkOrder.get(i));
            if (link != null) {
                quickLinks.add(new QuickLinkView(link.quickLinkId(), link.name(), link.targetUrl(), i + 1));
            }
        }

        return new DashboardView(modules, quickLinks);
    }

    public DashboardConfigView getDashboardConfig(String employeeId, List<String> roles) {
        List<String> visibleModules = resolveVisibleModules(roles);
        List<QuickLink> links = quickLinkRepository.findVisibleByRoles(roles);
        if (links.isEmpty()) {
            links = fallbackQuickLinks();
        }

        DashboardConfiguration configuration = dashboardConfigurationRepository.findByEmployeeId(employeeId)
            .orElse(defaultConfiguration(employeeId, roles, visibleModules, links));

        return new DashboardConfigView(
            configuration.rolePresetCode(),
            applyPreferredOrder(visibleModules, configuration.moduleOrder()),
            applyPreferredOrder(
                links.stream().sorted(Comparator.comparingInt(QuickLink::defaultOrder)).map(QuickLink::quickLinkId).toList(),
                configuration.quickLinkOrder()
            ),
            configuration.updatedAt()
        );
    }

    public DashboardConfigView updateDashboardConfig(
        String employeeId,
        List<String> roles,
        List<String> moduleOrder,
        List<String> quickLinkOrder
    ) {
        List<String> visibleModules = resolveVisibleModules(roles);
        List<QuickLink> links = quickLinkRepository.findVisibleByRoles(roles);
        if (links.isEmpty()) {
            links = fallbackQuickLinks();
        }
        List<String> visibleQuickLinkIds = links.stream().map(QuickLink::quickLinkId).toList();

        validateOrder("moduleOrder", moduleOrder, visibleModules);
        validateOrder("quickLinkOrder", quickLinkOrder, visibleQuickLinkIds);

        DashboardConfiguration saved = dashboardConfigurationRepository.save(new DashboardConfiguration(
            employeeId,
            resolveRolePresetCode(roles),
            moduleOrder,
            quickLinkOrder,
            null
        ));

        return new DashboardConfigView(
            saved.rolePresetCode(),
            saved.moduleOrder(),
            saved.quickLinkOrder(),
            saved.updatedAt()
        );
    }

    public String resolveQuickLinkTarget(String quickLinkId, List<String> roles) {
        return quickLinkRepository.findById(quickLinkId)
            .filter(link -> link.roleVisibility().isEmpty() || hasIntersection(link.roleVisibility(), roles))
            .map(QuickLink::targetUrl)
            .orElse("/");
    }

    private boolean hasIntersection(Set<String> visibility, List<String> roles) {
        return roles.stream().anyMatch(visibility::contains);
    }

    private List<String> resolveVisibleModules(List<String> roles) {
        List<String> modules = new ArrayList<>(DEFAULT_MODULES);
        if (roles.stream().anyMatch(AUDIT_ROLES::contains)) {
            modules.add("AUDIT");
        }
        return modules;
    }

    private DashboardConfiguration defaultConfiguration(
        String employeeId,
        List<String> roles,
        List<String> visibleModules,
        List<QuickLink> links
    ) {
        List<String> quickLinkOrder = links.stream()
            .sorted(Comparator.comparingInt(QuickLink::defaultOrder))
            .map(QuickLink::quickLinkId)
            .toList();
        return new DashboardConfiguration(
            employeeId,
            resolveRolePresetCode(roles),
            visibleModules,
            quickLinkOrder,
            java.time.OffsetDateTime.now()
        );
    }

    private String resolveRolePresetCode(List<String> roles) {
        if (roles.contains("ADMIN")) {
            return "ADMIN";
        }
        if (roles.contains("SECURITY_AUDITOR")) {
            return "SECURITY_AUDITOR";
        }
        if (roles.contains("AUDITOR")) {
            return "AUDITOR";
        }
        if (roles.contains("MANAGER")) {
            return "MANAGER";
        }
        if (roles.contains("ANNOUNCEMENT_MANAGER")) {
            return "ANNOUNCEMENT_MANAGER";
        }
        return "EMPLOYEE";
    }

    private List<String> applyPreferredOrder(List<String> visibleValues, List<String> preferredOrder) {
        List<String> ordered = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (String item : preferredOrder) {
            if (visibleValues.contains(item) && seen.add(item)) {
                ordered.add(item);
            }
        }
        for (String item : visibleValues) {
            if (seen.add(item)) {
                ordered.add(item);
            }
        }
        return ordered;
    }

    private void validateOrder(String fieldName, List<String> order, List<String> allowedValues) {
        if (order == null || order.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be empty");
        }
        Set<String> expected = new HashSet<>(allowedValues);
        Set<String> actual = new HashSet<>(order);
        if (order.size() != actual.size()) {
            throw new IllegalArgumentException(fieldName + " contains duplicate values");
        }
        if (!expected.equals(actual)) {
            throw new IllegalArgumentException(fieldName + " must include all visible values");
        }
    }

    private List<QuickLink> fallbackQuickLinks() {
        return List.of(
            new QuickLink("workflow", "Workflow", "https://workflow.local/tasks", 1, Set.of("EMPLOYEE", "MANAGER", "ADMIN")),
            new QuickLink("bpm", "BPM", "https://bpm.local/tasks", 2, Set.of("EMPLOYEE", "MANAGER", "ADMIN")),
            new QuickLink("doc", "Document", "https://doc.local/inbox", 3, Set.of("EMPLOYEE", "MANAGER", "ADMIN")),
            new QuickLink("audit", "Audit Console", "https://audit.local/events", 4, AUDIT_ROLES)
        );
    }
}
