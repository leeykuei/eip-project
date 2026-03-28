import { apiClient } from '../api/client';

const LOGIN_URL = import.meta.env.VITE_SSO_LOGIN_URL ?? 'http://localhost:8080/oauth2/authorization/eip';

export type SessionContext = {
  employeeId: string;
  displayName: string;
  roles: string[];
  idleTimeoutMinutes: number;
};

export async function fetchSessionContext(): Promise<SessionContext> {
  const { data } = await apiClient.get<SessionContext>('/session/me');
  return data;
}

export async function notifyLogout(): Promise<void> {
  await apiClient.post('/session/logout');
}

export async function notifyQuickLinkJump(quickLinkId: string): Promise<void> {
  await apiClient.post(`/dashboard/quick-links/${quickLinkId}/jump`);
}

export function redirectToLogin() {
  window.location.href = LOGIN_URL;
}
