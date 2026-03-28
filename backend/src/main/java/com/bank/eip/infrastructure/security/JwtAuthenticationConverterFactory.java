package com.bank.eip.infrastructure.security;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

public final class JwtAuthenticationConverterFactory {

    private JwtAuthenticationConverterFactory() {
    }

    public static Converter<Jwt, AbstractAuthenticationToken> create() {
        return jwt -> {
            Collection<String> roles = jwt.getClaimAsStringList("roles");
            if (roles == null) {
                roles = List.of();
            }
            List<GrantedAuthority> authorities = roles.stream()
                .map(role -> "ROLE_" + role)
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());

            String principal = jwt.getClaimAsString("employee_id");
            if (principal == null || principal.isBlank()) {
                principal = jwt.getSubject();
            }
            return new JwtAuthenticationToken(jwt, authorities, principal);
        };
    }
}
