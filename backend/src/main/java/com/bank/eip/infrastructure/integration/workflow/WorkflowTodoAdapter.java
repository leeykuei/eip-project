package com.bank.eip.infrastructure.integration.workflow;

import com.bank.eip.domain.todo.TodoItem;
import com.bank.eip.infrastructure.integration.todo.TodoSourceAdapter;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class WorkflowTodoAdapter implements TodoSourceAdapter {

    @Override
    public String sourceSystem() {
        return "WORKFLOW";
    }

    @Override
    public List<TodoItem> fetchTodos(String employeeId) {
        return List.of(new TodoItem(
            "WF-" + employeeId + "-001",
            sourceSystem(),
            "WF-REF-001",
            "Workflow approval pending",
            "OPEN",
            "HIGH",
            employeeId,
            OffsetDateTime.now().plusDays(1),
            OffsetDateTime.now(),
            "https://workflow.local/tasks/WF-REF-001"
        ));
    }
}
