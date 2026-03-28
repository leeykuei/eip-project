package com.bank.eip.domain.identity;

import java.util.List;

public interface BusinessRoleAssignmentRepository {

    List<BusinessRoleAssignment> findActiveByEmployeeId(String employeeId);
}
