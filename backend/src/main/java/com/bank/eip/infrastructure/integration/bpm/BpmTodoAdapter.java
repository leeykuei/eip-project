package com.bank.eip.infrastructure.integration.bpm;

import com.bank.eip.domain.todo.TodoItem;
import com.bank.eip.infrastructure.integration.todo.TodoSourceAdapter;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class BpmTodoAdapter implements TodoSourceAdapter {

    @Override
    public String sourceSystem() {
        return "BPM";
    }

    @Override
    public List<TodoItem> fetchTodos(String employeeId) {
        return List.of(new TodoItem(
            "BPM-" + employeeId + "-001",
            sourceSystem(),
            "BPM-REF-001",
            "BPM process review",
            "IN_PROGRESS",
            "MEDIUM",
            employeeId,
            null,
            OffsetDateTime.now(),
            "https://bpm.local/tasks/BPM-REF-001"
        ));
    }
}
