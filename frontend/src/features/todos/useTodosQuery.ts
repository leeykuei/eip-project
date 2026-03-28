import { useQuery } from '@tanstack/react-query';
import { fetchTodos } from './api';

export function useTodosQuery() {
  return useQuery({
    queryKey: ['todos'],
    queryFn: () => fetchTodos(),
    staleTime: 30_000,
  });
}
