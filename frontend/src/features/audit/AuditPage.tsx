import {
  Alert,
  Box,
  Button,
  MenuItem,
  Paper,
  Select,
  Stack,
  TextField,
  Typography,
} from '@mui/material';
import { useState } from 'react';
import { canQueryAuditEvents } from '../../modules/auth/permissions';
import { useAuthStore } from '../../modules/auth/store';
import { queryAuditEvents } from './api';
import type { AuditEvent, AuditQuery } from './types';

export function AuditPage() {
  const roles = useAuthStore((state) => state.roles);
  const [query, setQuery] = useState<AuditQuery>({ category: undefined });
  const [items, setItems] = useState<AuditEvent[] | null>(null);
  const [error, setError] = useState<string | null>(null);

  if (!canQueryAuditEvents(roles)) {
    return <Alert severity="error">您沒有稽核查詢權限。</Alert>;
  }

  const handleSearch = async () => {
    setError(null);
    try {
      const response = await queryAuditEvents(query);
      setItems(response.items);
    } catch {
      setError('稽核事件查詢失敗，請稍後再試。');
    }
  };

  return (
    <Box sx={{ p: 3 }}>
      <Typography variant="h5" gutterBottom>
        稽核事件查詢
      </Typography>

      <Paper variant="outlined" sx={{ p: 2, mb: 2 }}>
        <Stack spacing={1.5}>
          <TextField
            size="small"
            label="employeeId"
            value={query.employeeId ?? ''}
            onChange={(e) => setQuery((q) => ({ ...q, employeeId: e.target.value || undefined }))}
          />
          <TextField
            size="small"
            label="eventType"
            value={query.eventType ?? ''}
            onChange={(e) => setQuery((q) => ({ ...q, eventType: e.target.value || undefined }))}
          />
          <Select
            size="small"
            displayEmpty
            value={query.category ?? ''}
            onChange={(e) =>
              setQuery((q) => ({
                ...q,
                category: (e.target.value as 'SECURITY' | 'OPERATIONAL') || undefined,
              }))
            }
          >
            <MenuItem value="">全部分類</MenuItem>
            <MenuItem value="SECURITY">SECURITY</MenuItem>
            <MenuItem value="OPERATIONAL">OPERATIONAL</MenuItem>
          </Select>
          <TextField
            size="small"
            type="datetime-local"
            label="from"
            InputLabelProps={{ shrink: true }}
            value={query.from ?? ''}
            onChange={(e) => setQuery((q) => ({ ...q, from: e.target.value || undefined }))}
          />
          <TextField
            size="small"
            type="datetime-local"
            label="to"
            InputLabelProps={{ shrink: true }}
            value={query.to ?? ''}
            onChange={(e) => setQuery((q) => ({ ...q, to: e.target.value || undefined }))}
          />
          <Button variant="contained" onClick={() => void handleSearch()}>
            查詢
          </Button>
        </Stack>
      </Paper>

      {error ? <Alert severity="error">{error}</Alert> : null}
      {items === null ? null : items.length === 0 ? (
        <Typography color="text.secondary">查無資料</Typography>
      ) : (
        <Stack spacing={1}>
          {items.map((item) => (
            <Paper key={item.auditEventId} variant="outlined" sx={{ p: 1.5 }}>
              <Typography variant="body2" fontWeight="bold">
                {item.eventType} / {item.category} / {item.result}
              </Typography>
              <Typography variant="caption" color="text.secondary">
                {item.employeeId} | {item.occurredAt}
              </Typography>
            </Paper>
          ))}
        </Stack>
      )}
    </Box>
  );
}
