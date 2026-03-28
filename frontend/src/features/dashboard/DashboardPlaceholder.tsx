import {
  Alert,
  Box,
  Button,
  Card,
  CardActionArea,
  CardContent,
  Grid,
  Paper,
  Skeleton,
  Stack,
  Typography,
} from '@mui/material';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuthStore } from '../../modules/auth/store';
import { canViewModule } from '../../modules/auth/permissions';
import { fetchDashboard, fetchDashboardConfig, updateDashboardConfig } from './api';
import type { DashboardConfigResponse } from './types';

const MODULE_PATH_MAP: Record<string, string | undefined> = {
  DASHBOARD: '/',
  TODOS: '/',
  ANNOUNCEMENTS: '/announcements',
  SEARCH: '/search',
  AUDIT: '/audit',
};

function moveItem(values: string[], index: number, delta: -1 | 1): string[] {
  const target = index + delta;
  if (target < 0 || target >= values.length) {
    return values;
  }
  const next = [...values];
  const [current] = next.splice(index, 1);
  next.splice(target, 0, current);
  return next;
}

function PersonalizationList({
  title,
  values,
  onChange,
}: {
  title: string;
  values: string[];
  onChange: (values: string[]) => void;
}) {
  return (
    <Paper variant="outlined" sx={{ p: 2 }}>
      <Typography variant="subtitle1" gutterBottom>
        {title}
      </Typography>
      <Stack spacing={1}>
        {values.map((item, index) => (
          <Stack key={item} direction="row" justifyContent="space-between" alignItems="center">
            <Typography variant="body2">{item}</Typography>
            <Stack direction="row" spacing={1}>
              <Button
                size="small"
                variant="outlined"
                onClick={() => onChange(moveItem(values, index, -1))}
                disabled={index === 0}
              >
                上移
              </Button>
              <Button
                size="small"
                variant="outlined"
                onClick={() => onChange(moveItem(values, index, 1))}
                disabled={index === values.length - 1}
              >
                下移
              </Button>
            </Stack>
          </Stack>
        ))}
      </Stack>
    </Paper>
  );
}

export function DashboardPlaceholder() {
  const roles = useAuthStore((state) => state.roles);
  const navigate = useNavigate();
  const queryClient = useQueryClient();

  const dashboardQuery = useQuery({
    queryKey: ['dashboard-data'],
    queryFn: fetchDashboard,
    staleTime: 30_000, // T045: reuse cached dashboard data for 30s to reduce initial loading
  });
  const configQuery = useQuery({
    queryKey: ['dashboard-config'],
    queryFn: fetchDashboardConfig,
    staleTime: 60_000, // T045: config changes infrequently; cache for 60s
  });

  const visibleModules = useMemo(
    () =>
      (dashboardQuery.data?.modules ?? [])
        .filter((m) => canViewModule(m.moduleCode, roles))
        .map((m) => m.moduleCode),
    [dashboardQuery.data?.modules, roles]
  );
  const visibleQuickLinks = useMemo(
    () => (dashboardQuery.data?.quickLinks ?? []).map((q) => q.quickLinkId),
    [dashboardQuery.data?.quickLinks]
  );

  const [moduleOrder, setModuleOrder] = useState<string[] | null>(null);
  const [quickLinkOrder, setQuickLinkOrder] = useState<string[] | null>(null);

  const activeConfig = configQuery.data;
  const effectiveModuleOrder = moduleOrder ?? activeConfig?.moduleOrder ?? visibleModules;
  const effectiveQuickLinkOrder = quickLinkOrder ?? activeConfig?.quickLinkOrder ?? visibleQuickLinks;

  const saveMutation = useMutation({
    mutationFn: updateDashboardConfig,
    onSuccess: (saved: DashboardConfigResponse) => {
      setModuleOrder(saved.moduleOrder);
      setQuickLinkOrder(saved.quickLinkOrder);
      queryClient.setQueryData(['dashboard-config'], saved);
      void queryClient.invalidateQueries({ queryKey: ['dashboard-data'] });
    },
  });

  if (dashboardQuery.isLoading || configQuery.isLoading) {
    return (
      <Stack spacing={2}>
        <Skeleton variant="rectangular" height={48} />
        <Grid container spacing={2}>
          {[1, 2, 3].map((i) => (
            <Grid item xs={12} sm={6} md={4} key={i}>
              <Skeleton variant="rectangular" height={96} />
            </Grid>
          ))}
        </Grid>
        <Skeleton variant="rectangular" height={80} />
      </Stack>
    );
  }

  if (dashboardQuery.isError || configQuery.isError || !dashboardQuery.data || !configQuery.data) {
    return <Alert severity="warning">無法載入 Dashboard，請稍後再試。</Alert>;
  }

  const quickLinkById = new Map(
    dashboardQuery.data.quickLinks.map((link) => [link.quickLinkId, link] as const)
  );
  const orderedQuickLinks = effectiveQuickLinkOrder
    .map((id) => quickLinkById.get(id))
    .filter((value): value is NonNullable<typeof value> => Boolean(value));

  return (
    <Stack spacing={2}>
      <Box>
        <Typography variant="subtitle1" gutterBottom>
          Dashboard 模組
        </Typography>
        <Grid container spacing={2}>
          {effectiveModuleOrder.map((moduleCode, index) => {
            const path = MODULE_PATH_MAP[moduleCode];
            return (
              <Grid item xs={12} sm={6} md={4} key={moduleCode}>
                <Card>
                  <CardActionArea onClick={() => path && navigate(path)} disabled={!path}>
                    <CardContent>
                      <Typography variant="subtitle2" color="text.secondary">
                        Module #{index + 1}
                      </Typography>
                      <Typography variant="h6">{moduleCode}</Typography>
                      <Typography variant="body2" color="text.secondary">
                        {path ? `前往 ${moduleCode}` : '未設定導覽路徑'}
                      </Typography>
                    </CardContent>
                  </CardActionArea>
                </Card>
              </Grid>
            );
          })}
        </Grid>
      </Box>

      <Paper variant="outlined" sx={{ p: 2 }}>
        <Typography variant="subtitle1" gutterBottom>
          快速入口
        </Typography>
        <Stack spacing={1}>
          {orderedQuickLinks.map((link) => (
            <Button key={link.quickLinkId} variant="text" onClick={() => window.open(link.targetUrl, '_blank')}>
              {link.name}
            </Button>
          ))}
        </Stack>
      </Paper>

      <Typography variant="h6">個人化排序（最小可用）</Typography>
      <PersonalizationList
        title="模組排序"
        values={effectiveModuleOrder}
        onChange={(values) => setModuleOrder(values)}
      />
      <PersonalizationList
        title="快速入口排序"
        values={effectiveQuickLinkOrder}
        onChange={(values) => setQuickLinkOrder(values)}
      />

      {saveMutation.isError ? <Alert severity="error">儲存排序失敗，請稍後再試。</Alert> : null}
      {saveMutation.isSuccess ? <Alert severity="success">排序已儲存。</Alert> : null}

      <Button
        variant="contained"
        onClick={() =>
          saveMutation.mutate({
            moduleOrder: effectiveModuleOrder,
            quickLinkOrder: effectiveQuickLinkOrder,
          })
        }
        disabled={saveMutation.isPending}
      >
        儲存 Dashboard 排序
      </Button>
    </Stack>
  );
}
