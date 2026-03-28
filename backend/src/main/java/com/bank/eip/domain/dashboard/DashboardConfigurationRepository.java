package com.bank.eip.domain.dashboard;

import java.util.Optional;

public interface DashboardConfigurationRepository {

    Optional<DashboardConfiguration> findByEmployeeId(String employeeId);

    DashboardConfiguration save(DashboardConfiguration configuration);
}
