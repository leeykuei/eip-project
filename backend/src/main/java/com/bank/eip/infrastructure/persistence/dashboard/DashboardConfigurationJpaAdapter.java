package com.bank.eip.infrastructure.persistence.dashboard;

import com.bank.eip.domain.dashboard.DashboardConfiguration;
import com.bank.eip.domain.dashboard.DashboardConfigurationRepository;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DashboardConfigurationJpaAdapter implements DashboardConfigurationRepository {

    private static final String MODULE = "MODULE";
    private static final String QUICK_LINK = "QUICK_LINK";

    private final DashboardConfigItemJpaRepository repository;

    public DashboardConfigurationJpaAdapter(DashboardConfigItemJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<DashboardConfiguration> findByEmployeeId(String employeeId) {
        List<DashboardConfigItemEntity> items = repository.findByEmployeeIdOrderByItemTypeAscSortOrderAsc(employeeId);
        if (items.isEmpty()) {
            return Optional.empty();
        }

        List<String> moduleOrder = new ArrayList<>();
        List<String> quickLinkOrder = new ArrayList<>();
        OffsetDateTime updatedAt = null;
        for (DashboardConfigItemEntity item : items) {
            if (MODULE.equals(item.getItemType())) {
                moduleOrder.add(item.getItemCode());
            } else if (QUICK_LINK.equals(item.getItemType())) {
                quickLinkOrder.add(item.getItemCode());
            }
            if (updatedAt == null || item.getUpdatedAt().isAfter(updatedAt)) {
                updatedAt = item.getUpdatedAt();
            }
        }

        return Optional.of(new DashboardConfiguration(employeeId, "PERSONALIZED", moduleOrder, quickLinkOrder, updatedAt));
    }

    @Override
    @Transactional
    public DashboardConfiguration save(DashboardConfiguration configuration) {
        OffsetDateTime now = OffsetDateTime.now();
        repository.deleteByEmployeeIdAndItemType(configuration.employeeId(), MODULE);
        repository.deleteByEmployeeIdAndItemType(configuration.employeeId(), QUICK_LINK);

        saveItems(configuration.employeeId(), MODULE, configuration.moduleOrder(), now);
        saveItems(configuration.employeeId(), QUICK_LINK, configuration.quickLinkOrder(), now);

        return new DashboardConfiguration(
            configuration.employeeId(),
            configuration.rolePresetCode(),
            List.copyOf(configuration.moduleOrder()),
            List.copyOf(configuration.quickLinkOrder()),
            now
        );
    }

    private void saveItems(String employeeId, String itemType, List<String> itemCodes, OffsetDateTime updatedAt) {
        for (int i = 0; i < itemCodes.size(); i++) {
            DashboardConfigItemEntity entity = new DashboardConfigItemEntity();
            entity.setEmployeeId(employeeId);
            entity.setItemType(itemType);
            entity.setItemCode(itemCodes.get(i));
            entity.setSortOrder(i + 1);
            entity.setUpdatedAt(updatedAt);
            repository.save(entity);
        }
    }
}
