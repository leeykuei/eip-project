package com.bank.eip.infrastructure.integration.document;

import com.bank.eip.domain.todo.TodoItem;
import com.bank.eip.infrastructure.integration.todo.TodoSourceAdapter;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class DocumentTodoAdapter implements TodoSourceAdapter {

    @Override
    public String sourceSystem() {
        return "DOCUMENT";
    }

    @Override
    public List<TodoItem> fetchTodos(String employeeId) {
        return List.of(new TodoItem(
            "DOC-" + employeeId + "-001",
            sourceSystem(),
            "DOC-REF-001",
            "Official document sign-off",
            "OPEN",
            "LOW",
            employeeId,
            OffsetDateTime.now().plusDays(2),
            OffsetDateTime.now(),
            "https://doc.local/inbox/DOC-REF-001"
        ));
    }
}
