import { useEffect, useRef } from 'react';
import { useAuthStore } from './store';
import { notifyLogout } from './session';
import { trackEvent } from '../telemetry/audit';

const ACTIVITY_EVENTS: Array<keyof WindowEventMap> = [
  'mousemove',
  'mousedown',
  'keydown',
  'scroll',
  'touchstart',
];

export function useIdleTimeout() {
  const isAuthenticated = useAuthStore((state) => state.isAuthenticated);
  const timeoutMinutes = useAuthStore((state) => state.idleTimeoutMinutes);
  const logout = useAuthStore((state) => state.logout);
  const timeoutId = useRef<number | undefined>(undefined);

  useEffect(() => {
    if (!isAuthenticated) {
      return;
    }

    const reset = () => {
      if (timeoutId.current) {
        window.clearTimeout(timeoutId.current);
      }
      timeoutId.current = window.setTimeout(
        () => {
          void (async () => {
            try {
              await notifyLogout();
              trackEvent('session.logout', { trigger: 'idle-timeout' });
            } catch {
              trackEvent('session.logout_failed', { trigger: 'idle-timeout' });
            } finally {
              logout();
            }
          })();
        },
        timeoutMinutes * 60 * 1000
      );
    };

    ACTIVITY_EVENTS.forEach((eventName) => window.addEventListener(eventName, reset));
    reset();

    return () => {
      if (timeoutId.current) {
        window.clearTimeout(timeoutId.current);
      }
      ACTIVITY_EVENTS.forEach((eventName) => window.removeEventListener(eventName, reset));
    };
  }, [isAuthenticated, timeoutMinutes, logout]);
}
