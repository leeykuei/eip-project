package com.bank.eip.domain.identity;

import java.time.OffsetDateTime;

public record BusinessRoleAssignment(
    Long assignmentId,
    String employeeId,
    String roleCode,
    OffsetDateTime effectiveFrom,
    OffsetDateTime effectiveTo
) {
}
