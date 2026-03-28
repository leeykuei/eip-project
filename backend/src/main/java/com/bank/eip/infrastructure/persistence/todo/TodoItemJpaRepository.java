package com.bank.eip.infrastructure.persistence.todo;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TodoItemJpaRepository extends JpaRepository<TodoItemEntity, String> {

    List<TodoItemEntity> findByAssignedEmployeeId(String employeeId);

    List<TodoItemEntity> findByAssignedEmployeeIdAndSourceSystem(String employeeId, String sourceSystem);
}
