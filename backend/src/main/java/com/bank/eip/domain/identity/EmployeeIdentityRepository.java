package com.bank.eip.domain.identity;

import java.util.Optional;

public interface EmployeeIdentityRepository {

    Optional<EmployeeIdentity> findById(String employeeId);
}
