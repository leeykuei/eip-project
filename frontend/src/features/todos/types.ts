export interface TodoItem {
  todoId: string;
  sourceSystem: string;
  title: string;
  status: string;
  priority: string;
  sourceUpdatedAt: string;
  dueAt?: string | null;
  navigationUrl: string;
}

export interface SyncStatus {
  sourceSystem: string;
  state: 'FRESH' | 'STALE' | 'ERROR';
  lastSuccessAt: string;
  lastAttemptAt?: string | null;
  message?: string;
}

export interface TodoListResponse {
  items: TodoItem[];
  syncStatuses: SyncStatus[];
}
