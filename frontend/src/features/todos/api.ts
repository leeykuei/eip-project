import { apiClient } from '../../modules/api/client';
import type { TodoListResponse } from './types';

export async function fetchTodos(status?: string): Promise<TodoListResponse> {
  const { data } = await apiClient.get<TodoListResponse>('/todos', {
    params: status ? { status } : undefined,
  });
  return data;
}

export async function jumpToTodo(todoId: string): Promise<string> {
  const { data } = await apiClient.post<{ targetUrl: string }>(`/todos/${todoId}/jump`);
  return data.targetUrl;
}
