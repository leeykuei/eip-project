package com.bank.eip.infrastructure.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.security")
public record SecurityProperties(
    String issuerUri,
    int idleTimeoutMinutes,
    java.util.List<String> allowedOrigins
) {
}
