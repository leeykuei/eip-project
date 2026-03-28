package com.bank.eip.infrastructure.integration.todo;

import com.bank.eip.domain.todo.TodoItem;
import java.util.List;

public interface TodoSourceAdapter {

    String sourceSystem();

    List<TodoItem> fetchTodos(String employeeId);
}
