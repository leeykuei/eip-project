package com.bank.eip.infrastructure.persistence.identity;

import com.bank.eip.domain.identity.QuickLink;
import com.bank.eip.domain.identity.QuickLinkRepository;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Component;

@Component
public class QuickLinkJpaAdapter implements QuickLinkRepository {

    private final QuickLinkJpaRepository repository;

    public QuickLinkJpaAdapter(QuickLinkJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<QuickLink> findVisibleByRoles(List<String> roles) {
        try {
            return repository.findAll().stream()
                .map(this::toDomain)
                .filter(link -> link.roleVisibility().isEmpty() || roles.stream().anyMatch(link.roleVisibility()::contains))
                .toList();
        } catch (DataAccessException exception) {
            return List.of();
        }
    }

    @Override
    public Optional<QuickLink> findById(String quickLinkId) {
        try {
            return repository.findById(quickLinkId).map(this::toDomain);
        } catch (DataAccessException exception) {
            return Optional.empty();
        }
    }

    private QuickLink toDomain(QuickLinkEntity entity) {
        Set<String> roles = parseRoles(entity.getRoleVisibility());
        return new QuickLink(
            entity.getQuickLinkId(),
            entity.getName(),
            entity.getTargetUrl(),
            entity.getDefaultOrder(),
            roles
        );
    }

    private Set<String> parseRoles(String serializedRoles) {
        if (serializedRoles == null || serializedRoles.isBlank()) {
            return Collections.emptySet();
        }

        return Arrays.stream(serializedRoles.split(","))
            .map(String::trim)
            .filter(value -> !value.isBlank())
            .collect(Collectors.toCollection(LinkedHashSet::new));
    }
}
