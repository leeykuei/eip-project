package com.bank.eip.infrastructure.persistence.identity;

import org.springframework.data.jpa.repository.JpaRepository;

public interface QuickLinkJpaRepository extends JpaRepository<QuickLinkEntity, String> {
}
