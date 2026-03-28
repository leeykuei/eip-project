package com.bank.eip.infrastructure.persistence.identity;

import com.bank.eip.domain.identity.BusinessRoleAssignment;
import com.bank.eip.domain.identity.BusinessRoleAssignmentRepository;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class BusinessRoleAssignmentJpaAdapter implements BusinessRoleAssignmentRepository {

    private final BusinessRoleAssignmentJpaRepository repository;

    public BusinessRoleAssignmentJpaAdapter(BusinessRoleAssignmentJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<BusinessRoleAssignment> findActiveByEmployeeId(String employeeId) {
        OffsetDateTime now = OffsetDateTime.now();
        List<BusinessRoleAssignmentEntity> entities = new ArrayList<>();
        entities.addAll(repository.findByEmployeeIdAndEffectiveFromLessThanEqualAndEffectiveToGreaterThanEqual(employeeId, now, now));
        entities.addAll(repository.findByEmployeeIdAndEffectiveFromLessThanEqualAndEffectiveToIsNull(employeeId, now));

        return entities.stream()
            .map(entity -> new BusinessRoleAssignment(
                entity.getAssignmentId(),
                entity.getEmployeeId(),
                entity.getRoleCode(),
                entity.getEffectiveFrom(),
                entity.getEffectiveTo()
            ))
            .distinct()
            .toList();
    }
}
