package com.bank.eip.application.session;

import java.util.List;

public record SessionContext(
    String employeeId,
    String displayName,
    List<String> roles,
    int idleTimeoutMinutes
) {
}