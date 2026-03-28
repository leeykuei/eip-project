package com.bank.eip.api.session;

import java.util.List;

public record SessionContextResponse(
    String employeeId,
    String displayName,
    List<String> roles,
    int idleTimeoutMinutes
) {
}
