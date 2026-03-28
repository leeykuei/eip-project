import {
  Alert,
  Box,
  Button,
  Chip,
  CircularProgress,
  Divider,
  Paper,
  Stack,
  Typography,
} from '@mui/material';
import { useState } from 'react';
import { trackEvent } from '../../modules/telemetry/audit';
import { useAuthStore } from '../../modules/auth/store';
import {
  approveAnnouncement,
  createAnnouncement,
  publishAnnouncement,
  submitForReview,
  withdrawAnnouncement,
} from './api';
import type { AnnouncementSummary, CreateAnnouncementRequest } from './types';
import { useAnnouncementsQuery } from './useAnnouncementsQuery';

const STATE_COLOR: Record<string, 'default' | 'warning' | 'info' | 'success' | 'error'> = {
  DRAFT: 'default',
  UNDER_REVIEW: 'warning',
  APPROVED: 'info',
  PUBLISHED: 'success',
  WITHDRAWN: 'error',
};

function AnnouncementCard({
  announcement,
  roles,
  onAction,
}: {
  announcement: AnnouncementSummary;
  roles: string[];
  onAction: () => void;
}) {
  const [busy, setBusy] = useState(false);
  const [message, setMessage] = useState<string | null>(null);

  const isAnnouncementManager = roles.includes('ANNOUNCEMENT_MANAGER');
  const isApprover = roles.some((r) => ['MANAGER', 'ADMIN'].includes(r));
  const isWithdrawAllowed = roles.some((r) => ['MANAGER', 'ADMIN', 'ANNOUNCEMENT_MANAGER'].includes(r));

  const doAction = async (action: () => Promise<unknown>, label: string) => {
    setBusy(true);
    try {
      await action();
      trackEvent('announcement_action', { action: label, id: announcement.announcementId });
      setMessage(`${label} 成功`);
      onAction();
    } catch {
      setMessage(`${label} 失敗`);
    } finally {
      setBusy(false);
    }
  };

  return (
    <Paper variant="outlined" sx={{ p: 2 }}>
      <Stack spacing={1}>
        <Stack direction="row" alignItems="center" spacing={1} justifyContent="space-between">
          <Typography variant="subtitle1" fontWeight="bold">
            {announcement.title}
          </Typography>
          <Chip
            label={announcement.workflowState}
            color={STATE_COLOR[announcement.workflowState] ?? 'default'}
            size="small"
          />
        </Stack>
        {announcement.summary ? (
          <Typography variant="body2" color="text.secondary">
            {announcement.summary}
          </Typography>
        ) : null}
        <Typography variant="caption" color="text.secondary">
          有效期：{announcement.effectiveFrom} ～ {announcement.effectiveTo}
        </Typography>
        {message ? <Alert severity="info" sx={{ py: 0 }}>{message}</Alert> : null}
        <Stack direction="row" spacing={1} flexWrap="wrap">
          {announcement.workflowState === 'DRAFT' && isAnnouncementManager && (
            <Button
              size="small"
              variant="outlined"
              disabled={busy}
              onClick={() =>
                doAction(() => submitForReview(announcement.announcementId), '送審')
              }
            >
              送審
            </Button>
          )}
          {announcement.workflowState === 'UNDER_REVIEW' && isApprover && (
            <Button
              size="small"
              variant="outlined"
              color="success"
              disabled={busy}
              onClick={() =>
                doAction(() => approveAnnouncement(announcement.announcementId), '核准')
              }
            >
              核准
            </Button>
          )}
          {announcement.workflowState === 'APPROVED' && isApprover && (
            <Button
              size="small"
              variant="contained"
              color="success"
              disabled={busy}
              onClick={() =>
                doAction(() => publishAnnouncement(announcement.announcementId), '發布')
              }
            >
              發布
            </Button>
          )}
          {announcement.workflowState === 'PUBLISHED' && isWithdrawAllowed && (
            <Button
              size="small"
              variant="outlined"
              color="error"
              disabled={busy}
              onClick={() =>
                doAction(() => withdrawAnnouncement(announcement.announcementId), '下架')
              }
            >
              下架
            </Button>
          )}
        </Stack>
      </Stack>
    </Paper>
  );
}

function CreateAnnouncementForm({ onCreated }: { onCreated: () => void }) {
  const [form, setForm] = useState<CreateAnnouncementRequest>({
    title: '',
    summary: '',
    content: '',
    targetAudience: 'ALL',
    effectiveFrom: '',
    effectiveTo: '',
  });
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const handleSubmit = async () => {
    setBusy(true);
    setError(null);
    try {
      await createAnnouncement(form);
      trackEvent('announcement_create', { title: form.title });
      onCreated();
    } catch {
      setError('建立失敗，請稍後再試');
    } finally {
      setBusy(false);
    }
  };

  return (
    <Paper variant="outlined" sx={{ p: 2 }}>
      <Typography variant="h6" gutterBottom>
        新增公告草稿
      </Typography>
      <Stack spacing={1.5}>
        <input
          placeholder="標題"
          value={form.title}
          onChange={(e) => setForm((f) => ({ ...f, title: e.target.value }))}
          style={{ padding: 8, width: '100%', boxSizing: 'border-box' }}
        />
        <input
          placeholder="摘要"
          value={form.summary}
          onChange={(e) => setForm((f) => ({ ...f, summary: e.target.value }))}
          style={{ padding: 8, width: '100%', boxSizing: 'border-box' }}
        />
        <textarea
          placeholder="內容"
          value={form.content}
          rows={4}
          onChange={(e) => setForm((f) => ({ ...f, content: e.target.value }))}
          style={{ padding: 8, width: '100%', boxSizing: 'border-box' }}
        />
        <input
          placeholder="適用對象"
          value={form.targetAudience}
          onChange={(e) => setForm((f) => ({ ...f, targetAudience: e.target.value }))}
          style={{ padding: 8, width: '100%', boxSizing: 'border-box' }}
        />
        <input
          type="datetime-local"
          value={form.effectiveFrom}
          onChange={(e) => setForm((f) => ({ ...f, effectiveFrom: e.target.value }))}
          style={{ padding: 8, width: '100%', boxSizing: 'border-box' }}
        />
        <input
          type="datetime-local"
          value={form.effectiveTo}
          onChange={(e) => setForm((f) => ({ ...f, effectiveTo: e.target.value }))}
          style={{ padding: 8, width: '100%', boxSizing: 'border-box' }}
        />
        {error ? <Alert severity="error">{error}</Alert> : null}
        <Button variant="contained" disabled={busy || !form.title} onClick={handleSubmit}>
          建立草稿
        </Button>
      </Stack>
    </Paper>
  );
}

export function AnnouncementsPage() {
  const roles = useAuthStore((state) => state.roles);
  const isAnnouncementManager = roles.includes('ANNOUNCEMENT_MANAGER');
  const isPrivileged = roles.some((r) => ['MANAGER', 'ADMIN', 'ANNOUNCEMENT_MANAGER'].includes(r));

  const { data, isLoading, isError, refetch } = useAnnouncementsQuery(
    isPrivileged ? undefined : 'PUBLISHED'
  );

  return (
    <Box sx={{ p: 3 }}>
      <Typography variant="h5" gutterBottom>
        公告管理
      </Typography>
      {isAnnouncementManager && (
        <>
          <CreateAnnouncementForm onCreated={() => void refetch()} />
          <Divider sx={{ my: 2 }} />
        </>
      )}
      {isLoading ? (
        <CircularProgress size={24} />
      ) : isError || !data ? (
        <Alert severity="warning" action={<Button onClick={() => void refetch()}>重試</Button>}>
          無法載入公告資料，請稍後重試。
        </Alert>
      ) : data.items.length === 0 ? (
        <Typography color="text.secondary">目前沒有公告。</Typography>
      ) : (
        <Stack spacing={2}>
          {data.items.map((item) => (
            <AnnouncementCard
              key={item.announcementId}
              announcement={item}
              roles={roles}
              onAction={() => void refetch()}
            />
          ))}
        </Stack>
      )}
    </Box>
  );
}
