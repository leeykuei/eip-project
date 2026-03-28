package com.bank.eip.infrastructure.persistence.identity;

import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BusinessRoleAssignmentJpaRepository extends JpaRepository<BusinessRoleAssignmentEntity, Long> {

    List<BusinessRoleAssignmentEntity> findByEmployeeIdAndEffectiveFromLessThanEqualAndEffectiveToGreaterThanEqual(
        String employeeId,
        OffsetDateTime effectiveFrom,
        OffsetDateTime effectiveTo
    );

    List<BusinessRoleAssignmentEntity> findByEmployeeIdAndEffectiveFromLessThanEqualAndEffectiveToIsNull(
        String employeeId,
        OffsetDateTime effectiveFrom
    );
}
