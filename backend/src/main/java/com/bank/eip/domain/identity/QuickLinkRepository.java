package com.bank.eip.domain.identity;

import java.util.List;
import java.util.Optional;

public interface QuickLinkRepository {

    List<QuickLink> findVisibleByRoles(List<String> roles);

    Optional<QuickLink> findById(String quickLinkId);
}
