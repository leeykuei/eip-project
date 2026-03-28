import { PropsWithChildren, useEffect } from 'react';
import { ThemeProvider } from '@mui/material/styles';
import { QueryProvider } from './QueryProvider';
import { appTheme } from '../theme';
import { useIdleTimeout } from '../../modules/auth/useIdleTimeout';
import { fetchSessionContext } from '../../modules/auth/session';
import { useAuthStore } from '../../modules/auth/store';

function IdleTimeoutBootstrap() {
  useIdleTimeout();
  return null;
}

function SessionBootstrap() {
  const setSession = useAuthStore((state) => state.setSession);
  const setBootstrapped = useAuthStore((state) => state.setBootstrapped);

  useEffect(() => {
    let isMounted = true;

    fetchSessionContext()
      .then((session) => {
        if (!isMounted) {
          return;
        }
        setSession(session);
      })
      .catch(() => {
        if (!isMounted) {
          return;
        }
        setBootstrapped();
      });

    return () => {
      isMounted = false;
    };
  }, [setSession, setBootstrapped]);

  return null;
}

export function AppProviders({ children }: PropsWithChildren) {
  return (
    <ThemeProvider theme={appTheme}>
      <QueryProvider>
        <SessionBootstrap />
        <IdleTimeoutBootstrap />
        {children}
      </QueryProvider>
    </ThemeProvider>
  );
}
