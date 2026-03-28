import { Alert, Button, Card, CardContent, Chip, CircularProgress, Skeleton, Stack, Typography } from '@mui/material';
import { useMemo, useState } from 'react';
import { summarizeStaleData } from '../../modules/cache';
import { trackEvent } from '../../modules/telemetry/audit';
import { jumpToTodo } from './api';
import { useTodosQuery } from './useTodosQuery';

function TodoSkeleton() {
  return (
    <Stack spacing={2}>
      {[1, 2, 3].map((i) => (
        <Card key={i} variant="outlined">
          <CardContent>
            <Stack spacing={1}>
              <Skeleton variant="text" width="30%" height={28} />
              <Skeleton variant="rectangular" height={40} />
              <Skeleton variant="rectangular" height={40} />
            </Stack>
          </CardContent>
        </Card>
      ))}
    </Stack>
  );
}

export function TodoPanel() {
  const { data, isLoading, isError, refetch } = useTodosQuery();
  const [actionMessage, setActionMessage] = useState<string | null>(null);

  const staleSummary = useMemo(() => {
    if (!data) {
      return { hasStaleData: false, staleSourceSystems: [], latestSuccessAt: null };
    }
    return summarizeStaleData(data.syncStatuses);
  }, [data]);

  if (isLoading) {
    return <TodoSkeleton />;
  }

  if (isError || !data) {
    return (
      <Alert severity="warning" action={<Button onClick={() => refetch()}>Retry</Button>}>
        無法載入待辦資料，請稍後重試。
      </Alert>
    );
  }

  const onJump = async (todoId: string) => {
    try {
      const targetUrl = await jumpToTodo(todoId);
      trackEvent('todo_jump', { todoId, targetUrl });
      setActionMessage(`已準備導向：${targetUrl}`);
    } catch {
      setActionMessage('待辦導向失敗，請稍後再試。');
    }
  };

  const bySource = data.items.reduce<Record<string, typeof data.items>>((acc, item) => {
    acc[item.sourceSystem] = [...(acc[item.sourceSystem] ?? []), item];
    return acc;
  }, {});

  return (
    <Stack spacing={2}>
      {staleSummary.hasStaleData ? (
        <Alert severity="info">
          目前部分來源為延遲資料：{staleSummary.staleSourceSystems.join(', ')}
          {staleSummary.latestSuccessAt ? `（最近成功同步：${staleSummary.latestSuccessAt}）` : ''}
        </Alert>
      ) : null}

      {actionMessage ? <Alert severity="success">{actionMessage}</Alert> : null}

      {Object.entries(bySource).map(([source, items]) => (
        <Card key={source} variant="outlined">
          <CardContent>
            <Stack spacing={1.5}>
              <Typography variant="h6">{source}</Typography>
              {items.map((item) => (
                <Stack key={item.todoId} direction="row" spacing={1} alignItems="center" justifyContent="space-between">
                  <Stack>
                    <Typography variant="subtitle2">{item.title}</Typography>
                    <Typography variant="caption" color="text.secondary">
                      {item.status} · 更新時間 {item.sourceUpdatedAt}
                    </Typography>
                  </Stack>
                  <Stack direction="row" spacing={1} alignItems="center">
                    <Chip label={item.priority} size="small" />
                    <Button size="small" variant="outlined" onClick={() => onJump(item.todoId)}>
                      前往處理
                    </Button>
                  </Stack>
                </Stack>
              ))}
            </Stack>
          </CardContent>
        </Card>
      ))}
    </Stack>
  );
}
