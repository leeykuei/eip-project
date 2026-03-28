package com.bank.eip.infrastructure.persistence.identity;

import com.bank.eip.domain.identity.EmployeeIdentity;
import com.bank.eip.domain.identity.EmployeeIdentityRepository;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class EmployeeIdentityJpaAdapter implements EmployeeIdentityRepository {

    private final EmployeeIdentityJpaRepository repository;

    public EmployeeIdentityJpaAdapter(EmployeeIdentityJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<EmployeeIdentity> findById(String employeeId) {
        return repository.findById(employeeId)
            .map(entity -> new EmployeeIdentity(
                entity.getEmployeeId(),
                entity.getDisplayName(),
                entity.getDepartmentCode(),
                entity.getEmail(),
                entity.getStatus(),
                entity.getLastLoginAt()
            ));
    }
}
