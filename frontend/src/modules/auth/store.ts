import { create } from 'zustand';

type AuthState = {
  isAuthenticated: boolean;
  isBootstrapped: boolean;
  employeeId?: string;
  displayName?: string;
  roles: string[];
  idleTimeoutMinutes: number;
  login: (employeeId: string) => void;
  setSession: (session: {
    employeeId: string;
    displayName: string;
    roles: string[];
    idleTimeoutMinutes: number;
  }) => void;
  setBootstrapped: () => void;
  logout: () => void;
};

const DEFAULT_IDLE_TIMEOUT_MINUTES = 30;

export const useAuthStore = create<AuthState>((set) => ({
  isAuthenticated: false,
  isBootstrapped: false,
  employeeId: undefined,
  displayName: undefined,
  roles: [],
  idleTimeoutMinutes: DEFAULT_IDLE_TIMEOUT_MINUTES,
  login: (employeeId) =>
    set({
      isAuthenticated: true,
      isBootstrapped: true,
      employeeId,
      displayName: employeeId,
      roles: ['EMPLOYEE'],
      idleTimeoutMinutes: DEFAULT_IDLE_TIMEOUT_MINUTES,
    }),
  setSession: (session) =>
    set({
      isAuthenticated: true,
      isBootstrapped: true,
      employeeId: session.employeeId,
      displayName: session.displayName,
      roles: session.roles,
      idleTimeoutMinutes: session.idleTimeoutMinutes,
    }),
  setBootstrapped: () => set({ isBootstrapped: true }),
  logout: () => {
    localStorage.removeItem('eip_access_token');
    set({
      isAuthenticated: false,
      employeeId: undefined,
      displayName: undefined,
      roles: [],
      isBootstrapped: true,
    });
  },
}));
