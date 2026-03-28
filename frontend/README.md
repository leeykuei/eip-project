# EIP Frontend (React + TypeScript + Vite + MUI)

## Prerequisites

- Node.js 20+

## Install and run

```powershell
cd frontend
npm install
npm run dev
```

## Build / lint / test

```powershell
cd frontend
npm run typecheck
npm run lint
npm run build
npm run test      # Vitest unit tests
npm run e2e       # Playwright E2E tests
```

## Environment variables

| Variable | Default | Description |
|----------|---------|-------------|
| `VITE_API_BASE_URL` | `http://localhost:8080/api/v1` | Backend API base URL |
| `VITE_SSO_LOGIN_URL` | `http://localhost:8080/oauth2/authorization/eip` | SSO login redirect URL |

> **CORS note**: The backend CORS allowed origin defaults to `http://localhost:5173`. If you change the Vite port, set `APP_CORS_ORIGIN_1` in the backend process to match.

## Notes

- Protected routes are in `src/app/router/ProtectedRoute.tsx`.
- Idle timeout (30 mins) is in `src/modules/auth/useIdleTimeout.ts`.
- API client strips `Authorization` headers from error logs to prevent token leakage.
- E2E performance assertions for SC-001/SC-002/SC-003 are in `tests/e2e/sc-performance.spec.ts`.
- Auth failure-path E2E tests (T054) are in `tests/e2e/us1-auth.spec.ts`.
