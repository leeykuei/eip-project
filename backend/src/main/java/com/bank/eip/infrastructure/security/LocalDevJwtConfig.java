package com.bank.eip.infrastructure.security;

import java.nio.charset.StandardCharsets;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

/**
 * Local dev-only JwtDecoder using a fixed HMAC-SHA256 secret.
 * Replaces the Keycloak OIDC-based decoder so protected APIs can be tested
 * without running a Keycloak instance.
 *
 * <p>Use {@code backend/dev-token.ps1} to generate compatible bearer tokens.
 *
 * <p><strong>NEVER use this configuration in production.</strong>
 */
@Configuration
@Profile("local")
class LocalDevJwtConfig {

    // 32-byte fixed secret — local dev only, never production
    static final String DEV_SECRET = "eip-local-dev-hmac-secret-key-32";

    @Bean
    JwtDecoder localDevJwtDecoder() {
        SecretKeySpec secretKey = new SecretKeySpec(
            DEV_SECRET.getBytes(StandardCharsets.UTF_8),
            "HmacSHA256"
        );
        return NimbusJwtDecoder.withSecretKey(secretKey)
            .macAlgorithm(MacAlgorithm.HS256)
            .build();
    }
}
