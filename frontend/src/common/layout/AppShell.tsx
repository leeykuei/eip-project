import { AppBar, Box, Button, Container, Toolbar, Typography } from '@mui/material';
import { PropsWithChildren } from 'react';
import { useAuthStore } from '../../modules/auth/store';
import { notifyLogout } from '../../modules/auth/session';
import { trackEvent } from '../../modules/telemetry/audit';

export function AppShell({ children }: PropsWithChildren) {
  const employeeId = useAuthStore((state) => state.employeeId);
  const logout = useAuthStore((state) => state.logout);

  const handleLogout = async () => {
    try {
      await notifyLogout();
      trackEvent('session.logout', { trigger: 'manual' });
    } catch {
      trackEvent('session.logout_failed', { trigger: 'manual' });
    } finally {
      logout();
    }
  };

  return (
    <Box sx={{ minHeight: '100vh', backgroundColor: 'background.default' }}>
      <AppBar position="static" color="primary" elevation={0}>
        <Toolbar>
          <Typography variant="h6" sx={{ flexGrow: 1 }}>
            Bank EIP Portal
          </Typography>
          {employeeId ? (
            <>
              <Typography variant="body2" sx={{ mr: 2 }}>
                {employeeId}
              </Typography>
              <Button color="inherit" onClick={handleLogout}>
                Logout
              </Button>
            </>
          ) : null}
        </Toolbar>
      </AppBar>
      <Container maxWidth="lg" sx={{ py: 4 }}>
        {children}
      </Container>
    </Box>
  );
}
