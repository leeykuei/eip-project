package com.bank.eip.domain.audit;

public enum AuditCategory {
    SECURITY,
    OPERATIONAL;

    public static AuditCategory fromEventType(AuditEventType eventType) {
        return switch (eventType) {
            case LOGIN, LOGOUT, AUTHENTICATION_FAILED, SESSION_EXPIRED_ACCESS, ACCESS_DENIED -> SECURITY;
            default -> OPERATIONAL;
        };
    }
}