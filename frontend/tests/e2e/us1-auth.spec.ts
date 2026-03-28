import { expect, test } from '@playwright/test';

test('US1: mock login should land on homepage', async ({ page }) => {
  await page.route('**/api/v1/session/me', async (route) => {
    await route.fulfill({ status: 401, body: '{}' });
  });

  await page.goto('/login');
  await expect(page.getByRole('heading', { name: 'Employee Sign In' })).toBeVisible();

  await page.getByRole('button', { name: 'Mock Login (Local)' }).click();
  await expect(page.getByText('Unified Entry Dashboard')).toBeVisible();
});

test('US1: role visibility should hide audit module for EMPLOYEE', async ({ page }) => {
  await page.route('**/api/v1/session/me', async (route) => {
    await route.fulfill({
      status: 200,
      contentType: 'application/json',
      body: JSON.stringify({
        employeeId: 'E123456',
        displayName: 'Employee User',
        roles: ['EMPLOYEE'],
        idleTimeoutMinutes: 30,
      }),
    });
  });

  await page.goto('/login');
  await page.goto('/');
  await expect(page.getByText('Unified Entry Dashboard')).toBeVisible();
  await expect(page.getByText('Audit')).toHaveCount(0);
});

test('US1: role visibility should show audit module for auditor role', async ({ page }) => {
  await page.route('**/api/v1/session/me', async (route) => {
    await route.fulfill({
      status: 200,
      contentType: 'application/json',
      body: JSON.stringify({
        employeeId: 'A123456',
        displayName: 'Audit User',
        roles: ['AUDITOR'],
        idleTimeoutMinutes: 30,
      }),
    });
  });

  await page.goto('/login');
  await page.goto('/');
  await expect(page.getByText('Unified Entry Dashboard')).toBeVisible();
  await expect(page.getByText('Audit')).toBeVisible();
});

test('US1: manual logout should call backend logout endpoint and redirect to login', async ({ page }) => {
  let logoutCalled = false;

  await page.route('**/api/v1/session/me', async (route) => {
    await route.fulfill({
      status: 200,
      contentType: 'application/json',
      body: JSON.stringify({
        employeeId: 'E123456',
        displayName: 'Employee User',
        roles: ['EMPLOYEE'],
        idleTimeoutMinutes: 30,
      }),
    });
  });

  await page.route('**/api/v1/session/logout', async (route) => {
    logoutCalled = true;
    await route.fulfill({ status: 204, body: '' });
  });

  await page.goto('/login');
  await page.goto('/');
  await expect(page.getByText('Unified Entry Dashboard')).toBeVisible();

  await page.getByRole('button', { name: 'Logout' }).click();
  await expect(page.getByRole('heading', { name: 'Employee Sign In' })).toBeVisible();
  expect(logoutCalled).toBeTruthy();
});

test('US1: idle timeout should force re-authentication', async ({ page }) => {
  await page.route('**/api/v1/session/me', async (route) => {
    await route.fulfill({
      status: 200,
      contentType: 'application/json',
      body: JSON.stringify({
        employeeId: 'E123456',
        displayName: 'Employee User',
        roles: ['EMPLOYEE'],
        idleTimeoutMinutes: 0.001,
      }),
    });
  });

  await page.route('**/api/v1/session/logout', async (route) => {
    await route.fulfill({ status: 204, body: '' });
  });

  await page.goto('/login');
  await page.goto('/');
  await expect(page.getByText('Unified Entry Dashboard')).toBeVisible();

  await expect(page.getByRole('heading', { name: 'Employee Sign In' })).toBeVisible({ timeout: 5000 });
});

// T054 - FR-019 failure-path: backend returns 401 mid-session, frontend must redirect to login
test('US1: backend 401 response during active session should redirect to login page', async ({ page }) => {
  let callCount = 0;

  await page.route('**/api/v1/session/me', async (route) => {
    callCount++;
    // First call succeeds (initial session bootstrap), subsequent calls simulate session expiry
    if (callCount === 1) {
      await route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify({
          employeeId: 'E123456',
          displayName: 'Employee User',
          roles: ['EMPLOYEE'],
          idleTimeoutMinutes: 30,
        }),
      });
    } else {
      await route.fulfill({ status: 401, body: '{"error":"token_expired"}' });
    }
  });

  await page.route('**/api/v1/dashboard/shell', async (route) => {
    await route.fulfill({ status: 401, body: '{"error":"token_expired"}' });
  });

  await page.goto('/login');
  await page.goto('/');
  // Trigger a navigation that hits the 401 endpoint
  await page.reload();
  await expect(page.getByRole('heading', { name: 'Employee Sign In' })).toBeVisible({ timeout: 5000 });
});

// T054 - FR-019 failure-path: direct navigation to protected route without session must be blocked
test('US1: unauthenticated direct navigation to protected route should redirect to login', async ({ page }) => {
  await page.route('**/api/v1/session/me', async (route) => {
    await route.fulfill({ status: 401, body: '{}' });
  });

  await page.goto('/');
  await expect(page.getByRole('heading', { name: 'Employee Sign In' })).toBeVisible();
});
