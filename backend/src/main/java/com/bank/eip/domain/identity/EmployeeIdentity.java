package com.bank.eip.domain.identity;

import java.time.OffsetDateTime;

public record EmployeeIdentity(
    String employeeId,
    String displayName,
    String departmentCode,
    String email,
    String status,
    OffsetDateTime lastLoginAt
) {
}
