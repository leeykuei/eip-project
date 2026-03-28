package com.bank.eip.domain.todo;

import java.util.List;

public interface TodoRepository {

    List<TodoItem> findByAssignedEmployeeId(String employeeId);

    List<TodoItem> findByAssignedEmployeeIdAndSourceSystem(String employeeId, String sourceSystem);

    void upsertAll(List<TodoItem> items);
}
