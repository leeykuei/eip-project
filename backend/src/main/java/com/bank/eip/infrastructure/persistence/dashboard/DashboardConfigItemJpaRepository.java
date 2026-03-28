package com.bank.eip.infrastructure.persistence.dashboard;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DashboardConfigItemJpaRepository extends JpaRepository<DashboardConfigItemEntity, Long> {

    List<DashboardConfigItemEntity> findByEmployeeIdOrderByItemTypeAscSortOrderAsc(String employeeId);

    void deleteByEmployeeIdAndItemType(String employeeId, String itemType);
}
