import { createBrowserRouter } from 'react-router-dom';
import { AppShell } from '../../common/layout/AppShell';
import { HomePage } from '../../common/pages/HomePage';
import { LoginPage } from '../../common/pages/LoginPage';
import { NotFoundPage } from '../../common/pages/NotFoundPage';
import { UnauthorizedPage } from '../../common/pages/UnauthorizedPage';
import { AnnouncementsPage } from '../../features/announcements/AnnouncementsPage';
import { AuditPage } from '../../features/audit/AuditPage';
import { SearchPage } from '../../features/search/SearchPage';
import { ProtectedRoute } from './ProtectedRoute';

export const appRouter = createBrowserRouter([
  {
    path: '/login',
    element: <LoginPage />,
  },
  {
    element: <ProtectedRoute />,
    children: [
      {
        path: '/',
        element: (
          <AppShell>
            <HomePage />
          </AppShell>
        ),
      },
      {
        path: '/announcements',
        element: (
          <AppShell>
            <AnnouncementsPage />
          </AppShell>
        ),
      },
      {
        path: '/search',
        element: (
          <AppShell>
            <SearchPage />
          </AppShell>
        ),
      },
      {
        path: '/audit',
        element: (
          <AppShell>
            <AuditPage />
          </AppShell>
        ),
      },
      {
        path: '/unauthorized',
        element: (
          <AppShell>
            <UnauthorizedPage />
          </AppShell>
        ),
      },
    ],
  },
  {
    path: '*',
    element: <NotFoundPage />,
  },
]);
