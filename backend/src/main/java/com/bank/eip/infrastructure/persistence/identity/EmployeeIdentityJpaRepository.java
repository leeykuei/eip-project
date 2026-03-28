package com.bank.eip.infrastructure.persistence.identity;

import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeIdentityJpaRepository extends JpaRepository<EmployeeIdentityEntity, String> {
}
