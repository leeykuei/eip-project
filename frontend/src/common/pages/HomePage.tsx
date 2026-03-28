import { Alert, Card, CardContent, Chip, Grid, Paper, Stack, Typography } from '@mui/material';
import { useAnnouncementsQuery } from '../../features/announcements/useAnnouncementsQuery';
import { DashboardPlaceholder } from '../../features/dashboard/DashboardPlaceholder';
import { TodoPanel } from '../../features/todos/TodoPanel';
import { useTodosQuery } from '../../features/todos/useTodosQuery';

export function HomePage() {
  const todosQuery = useTodosQuery();
  const announcementsQuery = useAnnouncementsQuery('PUBLISHED');

  const todoCount = todosQuery.data?.items.length ?? 0;
  const staleCount = todosQuery.data?.syncStatuses.filter((item) => item.state !== 'FRESH').length ?? 0;
  const announcementCount = announcementsQuery.data?.items.length ?? 0;
  const latestAnnouncements = announcementsQuery.data?.items.slice(0, 3) ?? [];

  return (
    <Stack spacing={3}>
      <Typography variant="h4">Unified Entry Dashboard</Typography>
      <Typography variant="body1" color="text.secondary">
        今日工作、公告與入口都集中在這裡。這是目前本地開發環境可操作的 EIP 入口首頁。
      </Typography>

      <Grid container spacing={2}>
        <Grid item xs={12} md={4}>
          <Card variant="outlined">
            <CardContent>
              <Typography variant="overline" color="text.secondary">待辦總數</Typography>
              <Typography variant="h4">{todoCount}</Typography>
              <Typography variant="body2" color="text.secondary">整合 Workflow、BPM 與公文待辦</Typography>
            </CardContent>
          </Card>
        </Grid>
        <Grid item xs={12} md={4}>
          <Card variant="outlined">
            <CardContent>
              <Typography variant="overline" color="text.secondary">最新公告</Typography>
              <Typography variant="h4">{announcementCount}</Typography>
              <Typography variant="body2" color="text.secondary">目前對員工可見的已發布公告</Typography>
            </CardContent>
          </Card>
        </Grid>
        <Grid item xs={12} md={4}>
          <Card variant="outlined">
            <CardContent>
              <Typography variant="overline" color="text.secondary">同步狀態</Typography>
              <Typography variant="h4">{staleCount === 0 ? '正常' : `${staleCount} 延遲`}</Typography>
              <Typography variant="body2" color="text.secondary">來源異常時仍保留可讀資料與提示</Typography>
            </CardContent>
          </Card>
        </Grid>
      </Grid>

      <Paper variant="outlined" sx={{ p: 2 }}>
        <Stack spacing={1.5}>
          <Typography variant="h6">公告焦點</Typography>
          {announcementsQuery.isError ? <Alert severity="info">公告暫時無法載入。</Alert> : null}
          {!announcementsQuery.isError && latestAnnouncements.length === 0 ? (
            <Typography variant="body2" color="text.secondary">目前沒有已發布公告。</Typography>
          ) : null}
          {latestAnnouncements.map((item) => (
            <Stack key={item.announcementId} spacing={0.5} sx={{ py: 1, borderBottom: '1px solid', borderColor: 'divider' }}>
              <Stack direction="row" spacing={1} alignItems="center">
                <Typography variant="subtitle2">{item.title}</Typography>
                <Chip label={item.workflowState} size="small" color="success" />
              </Stack>
              {item.summary ? <Typography variant="body2" color="text.secondary">{item.summary}</Typography> : null}
              <Typography variant="caption" color="text.secondary">有效期：{item.effectiveFrom} 到 {item.effectiveTo}</Typography>
            </Stack>
          ))}
        </Stack>
      </Paper>

      <DashboardPlaceholder />
      <TodoPanel />
    </Stack>
  );
}
