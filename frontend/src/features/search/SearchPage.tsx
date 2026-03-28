import {
  Alert,
  Box,
  Button,
  Chip,
  CircularProgress,
  InputAdornment,
  MenuItem,
  Paper,
  Select,
  Stack,
  TextField,
  Typography,
} from '@mui/material';
import SearchIcon from '@mui/icons-material/Search';
import { useState } from 'react';
import { trackEvent } from '../../modules/telemetry/audit';
import { searchAll } from './api';
import type { SearchResult, SearchSourceType } from './types';

const SOURCE_TYPES: { value: SearchSourceType | ''; label: string }[] = [
  { value: '', label: '全部來源' },
  { value: 'ANNOUNCEMENT', label: '公告' },
  { value: 'DOCUMENT', label: '文件' },
  { value: 'CONTACT', label: '通訊錄' },
];

function ResultCard({ result }: { result: SearchResult }) {
  const isRestricted = result.visibilityState === 'RESTRICTED';
  return (
    <Paper variant="outlined" sx={{ p: 2 }}>
      <Stack spacing={0.5}>
        <Stack direction="row" spacing={1} alignItems="center" justifyContent="space-between">
          <Typography variant="subtitle2">{result.title}</Typography>
          <Stack direction="row" spacing={0.5}>
            <Chip label={result.sourceType} size="small" variant="outlined" />
            {isRestricted && (
              <Chip label="受限" size="small" color="warning" />
            )}
          </Stack>
        </Stack>
        {result.summary ? (
          <Typography variant="body2" color="text.secondary">
            {result.summary}
          </Typography>
        ) : null}
        {!isRestricted && result.targetUrl ? (
          <Typography variant="caption">
            <a href={result.targetUrl} target="_blank" rel="noopener noreferrer">
              {result.targetUrl}
            </a>
          </Typography>
        ) : isRestricted ? (
          <Typography variant="caption" color="warning.main">
            您無權限查看此項目的詳細資訊。
          </Typography>
        ) : null}
      </Stack>
    </Paper>
  );
}

export function SearchPage() {
  const [keyword, setKeyword] = useState('');
  const [sourceType, setSourceType] = useState<SearchSourceType | ''>('');
  const [results, setResults] = useState<SearchResult[] | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const handleSearch = async () => {
    if (!keyword.trim()) return;
    setLoading(true);
    setError(null);
    try {
      const response = await searchAll(keyword.trim(), sourceType || undefined);
      setResults(response.items);
      trackEvent('search_execute', { keyword: keyword.trim(), sourceType });
    } catch {
      setError('搜尋失敗，請稍後再試。');
    } finally {
      setLoading(false);
    }
  };

  return (
    <Box sx={{ p: 3 }}>
      <Typography variant="h5" gutterBottom>
        跨系統搜尋
      </Typography>
      <Stack direction="row" spacing={1} mb={3} flexWrap="wrap">
        <TextField
          size="small"
          placeholder="輸入關鍵字..."
          value={keyword}
          onChange={(e) => setKeyword(e.target.value)}
          onKeyDown={(e) => e.key === 'Enter' && void handleSearch()}
          InputProps={{
            startAdornment: (
              <InputAdornment position="start">
                <SearchIcon />
              </InputAdornment>
            ),
          }}
          sx={{ minWidth: 260 }}
        />
        <Select
          size="small"
          value={sourceType}
          onChange={(e) => setSourceType(e.target.value as SearchSourceType | '')}
          sx={{ minWidth: 140 }}
        >
          {SOURCE_TYPES.map((t) => (
            <MenuItem key={t.value} value={t.value}>
              {t.label}
            </MenuItem>
          ))}
        </Select>
        <Button variant="contained" onClick={() => void handleSearch()} disabled={loading || !keyword.trim()}>
          搜尋
        </Button>
      </Stack>

      {loading ? (
        <CircularProgress size={24} />
      ) : error ? (
        <Alert severity="warning">{error}</Alert>
      ) : results === null ? null : results.length === 0 ? (
        <Typography color="text.secondary">沒有找到符合的結果。</Typography>
      ) : (
        <Stack spacing={1.5}>
          <Typography variant="body2" color="text.secondary">
            共 {results.length} 筆結果
          </Typography>
          {results.map((r) => (
            <ResultCard key={r.resultId} result={r} />
          ))}
        </Stack>
      )}
    </Box>
  );
}
