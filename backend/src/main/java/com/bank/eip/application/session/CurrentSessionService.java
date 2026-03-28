package com.bank.eip.application.session;

import com.bank.eip.infrastructure.security.SecurityProperties;
import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

@Service
public class CurrentSessionService {

    private final SecurityProperties securityProperties;

    public CurrentSessionService(SecurityProperties securityProperties) {
        this.securityProperties = securityProperties;
    }

    public SessionContext buildContext(Jwt jwt, Collection<? extends GrantedAuthority> authorities) {
        String employeeId = claimOrDefault(jwt, "employee_id", jwt.getSubject(), "UNKNOWN");
        String displayName = claimOrDefault(jwt, "display_name", employeeId, employeeId);

        List<String> roles = authorities.stream()
            .map(GrantedAuthority::getAuthority)
            .filter(name -> name.startsWith("ROLE_"))
            .map(name -> name.substring("ROLE_".length()))
            .distinct()
            .toList();

        return new SessionContext(employeeId, displayName, roles, securityProperties.idleTimeoutMinutes());
    }

    private String claimOrDefault(Jwt jwt, String key, String fallback, String finalFallback) {
        String value = jwt.getClaimAsString(key);
        if (value != null && !value.isBlank()) {
            return value;
        }
        if (fallback != null && !fallback.isBlank()) {
            return fallback;
        }
        return finalFallback;
    }
}
