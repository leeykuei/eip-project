package com.bank.eip.infrastructure.persistence.audit;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AuditEventRepository extends JpaRepository<AuditEventEntity, Long> {

	@Query("""
		SELECT e FROM AuditEventEntity e
		WHERE (:employeeId IS NULL OR e.employeeId = :employeeId)
		  AND (:eventType IS NULL OR e.eventType = :eventType)
		  AND (:category IS NULL OR e.category = :category)
		  AND (:fromTime IS NULL OR e.occurredAt >= :fromTime)
		  AND (:toTime IS NULL OR e.occurredAt <= :toTime)
		ORDER BY e.occurredAt DESC
		""")
	List<AuditEventEntity> findByFilters(
		@Param("employeeId") String employeeId,
		@Param("eventType") String eventType,
		@Param("category") String category,
		@Param("fromTime") OffsetDateTime fromTime,
		@Param("toTime") OffsetDateTime toTime
	);
}
