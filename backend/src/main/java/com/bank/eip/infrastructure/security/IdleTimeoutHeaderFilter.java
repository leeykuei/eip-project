package com.bank.eip.infrastructure.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class IdleTimeoutHeaderFilter extends OncePerRequestFilter {

    private final SecurityProperties securityProperties;

    public IdleTimeoutHeaderFilter(SecurityProperties securityProperties) {
        this.securityProperties = securityProperties;
    }

    @Override
    protected void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain filterChain
    ) throws ServletException, IOException {
        response.setHeader("X-Idle-Timeout-Minutes", String.valueOf(securityProperties.idleTimeoutMinutes()));
        filterChain.doFilter(request, response);
    }
}
