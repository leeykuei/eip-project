package com.bank.eip.infrastructure.persistence.todo;

import com.bank.eip.domain.todo.TodoItem;
import com.bank.eip.domain.todo.TodoRepository;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class TodoJpaAdapter implements TodoRepository {

    private final TodoItemJpaRepository repository;

    public TodoJpaAdapter(TodoItemJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<TodoItem> findByAssignedEmployeeId(String employeeId) {
        return repository.findByAssignedEmployeeId(employeeId).stream().map(this::toDomain).toList();
    }

    @Override
    public List<TodoItem> findByAssignedEmployeeIdAndSourceSystem(String employeeId, String sourceSystem) {
        return repository.findByAssignedEmployeeIdAndSourceSystem(employeeId, sourceSystem).stream().map(this::toDomain).toList();
    }

    @Override
    public void upsertAll(List<TodoItem> items) {
        List<TodoItemEntity> entities = items.stream().map(this::toEntity).toList();
        repository.saveAll(entities);
    }

    private TodoItem toDomain(TodoItemEntity entity) {
        return new TodoItem(
            entity.getTodoId(),
            entity.getSourceSystem(),
            entity.getSourceReferenceId(),
            entity.getTitle(),
            entity.getStatus(),
            entity.getPriority(),
            entity.getAssignedEmployeeId(),
            entity.getDueAt(),
            entity.getSourceUpdatedAt(),
            entity.getNavigationUrl()
        );
    }

    private TodoItemEntity toEntity(TodoItem item) {
        TodoItemEntity entity = new TodoItemEntity();
        entity.setTodoId(item.todoId());
        entity.setSourceSystem(item.sourceSystem());
        entity.setSourceReferenceId(item.sourceReferenceId());
        entity.setTitle(item.title());
        entity.setStatus(item.status());
        entity.setPriority(item.priority());
        entity.setAssignedEmployeeId(item.assignedEmployeeId());
        entity.setDueAt(item.dueAt());
        entity.setSourceUpdatedAt(item.sourceUpdatedAt());
        entity.setNavigationUrl(item.navigationUrl());
        return entity;
    }
}
