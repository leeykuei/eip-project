import { Button, Card, CardContent, Stack, Typography } from '@mui/material';
import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuthStore } from '../../modules/auth/store';
import { redirectToLogin } from '../../modules/auth/session';

const DEV_SECRET = 'eip-local-dev-hmac-secret-key-32';

function toBase64Url(input: ArrayBuffer | Uint8Array): string {
  const bytes = input instanceof Uint8Array ? input : new Uint8Array(input);
  let binary = '';
  bytes.forEach((b) => {
    binary += String.fromCharCode(b);
  });
  return btoa(binary).replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/g, '');
}

async function createLocalDevToken(employeeId: string, role: string): Promise<string> {
  const header = { alg: 'HS256', typ: 'JWT' };
  const now = Math.floor(Date.now() / 1000);
  const payload = {
    sub: employeeId,
    employee_id: employeeId,
    roles: [role],
    iat: now,
    exp: now + 8 * 60 * 60,
  };

  const headerPart = toBase64Url(new TextEncoder().encode(JSON.stringify(header)));
  const payloadPart = toBase64Url(new TextEncoder().encode(JSON.stringify(payload)));
  const signingInput = `${headerPart}.${payloadPart}`;

  const key = await crypto.subtle.importKey(
    'raw',
    new TextEncoder().encode(DEV_SECRET),
    { name: 'HMAC', hash: 'SHA-256' },
    false,
    ['sign']
  );
  const signature = await crypto.subtle.sign('HMAC', key, new TextEncoder().encode(signingInput));
  return `${signingInput}.${toBase64Url(signature)}`;
}

export function LoginPage() {
  const login = useAuthStore((state) => state.login);
  const navigate = useNavigate();
  const [isSigningIn, setIsSigningIn] = useState(false);

  const handleLocalDevLogin = async () => {
    setIsSigningIn(true);
    try {
      const token = await createLocalDevToken('E123456', 'EMPLOYEE');
      localStorage.setItem('eip_access_token', token);
      login('E123456');
      navigate('/');
    } catch {
      window.alert('無法建立本地登入 token，請改用 SSO Login 或稍後再試。');
    } finally {
      setIsSigningIn(false);
    }
  };

  return (
    <Card sx={{ maxWidth: 480, mx: 'auto', mt: 8 }}>
      <CardContent>
        <Stack spacing={2}>
          <Typography variant="h5">Employee Sign In</Typography>
          <Typography variant="body2" color="text.secondary">
            Local 開發模式可直接一鍵登入（自動產生開發用 JWT）。
          </Typography>
          <Button variant="contained" onClick={handleLocalDevLogin} disabled={isSigningIn}>
            {isSigningIn ? 'Signing in...' : 'Local Dev Login'}
          </Button>
          <Button variant="outlined" onClick={redirectToLogin}>
            SSO Login
          </Button>
        </Stack>
      </CardContent>
    </Card>
  );
}
