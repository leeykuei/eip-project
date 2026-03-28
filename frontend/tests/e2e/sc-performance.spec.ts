/**
 * T053 - Success Criteria Performance Validation
 *
 * Measurable Playwright timing assertions for:
 * - SC-001: Login and homepage render within 60 seconds (95th percentile proxy)
 * - SC-002: Reach a target system/todo in ≤2 navigation steps from homepage
 * - SC-003: Todo list renders within 10 seconds for a connected source
 *
 * These tests run against the local dev server with mocked API responses
 * to isolate frontend render performance from backend latency.
 * For production load testing, run k6/JMeter against the real backend.
 */

import { expect, test } from '@playwright/test';

// SC-001: 95% of employees can complete login and reach homepage within 60 seconds
test('SC-001: login flow and homepage render complete within 60 seconds', async ({ page }) => {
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

  await page.route('**/api/v1/dashboard', async (route) => {
    await route.fulfill({
      status: 200,
      contentType: 'application/json',
      body: JSON.stringify({
        employeeId: 'E123456',
        displayName: 'Employee User',
        roleLabel: 'EMPLOYEE',
        modules: [{ moduleKey: 'TODOS', label: 'My Todos', order: 1 }],
        quickLinks: [{ linkId: 'ql-1', label: 'Core Banking', url: 'https://core.bank.internal', order: 1 }],
      }),
    });
  });

  const startMs = Date.now();
  await page.goto('/login');
  await page.getByRole('button', { name: 'Mock Login (Local)' }).click();
  await expect(page.getByText('Unified Entry Dashboard')).toBeVisible();
  const elapsedMs = Date.now() - startMs;

  // SC-001 threshold: 60 000 ms (1 minute); in practice expect well under 5 s in dev
  expect(elapsedMs, `SC-001 login-to-homepage exceeded 60s (actual: ${elapsedMs}ms)`).toBeLessThan(60_000);
});

// SC-002: 90% of employees can reach their most-used system or todo page in ≤2 clicks from homepage
test('SC-002: reach a quick-link target in no more than 2 navigation steps from homepage', async ({ page }) => {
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

  await page.route('**/api/v1/dashboard', async (route) => {
    await route.fulfill({
      status: 200,
      contentType: 'application/json',
      body: JSON.stringify({
        employeeId: 'E123456',
        displayName: 'Employee User',
        roleLabel: 'EMPLOYEE',
        modules: [{ moduleKey: 'TODOS', label: 'My Todos', order: 1 }],
        quickLinks: [{ linkId: 'ql-1', label: 'Core Banking', url: 'https://core.bank.internal', order: 1 }],
      }),
    });
  });

  // Step 1: land on homepage (counts as step 0 — the starting point)
  await page.goto('/login');
  await page.goto('/');
  await expect(page.getByText('Unified Entry Dashboard')).toBeVisible();

  // Step 1 click: navigate to Todos page via sidebar/menu (1 click)
  await page.getByRole('link', { name: 'Todos' }).click();
  await expect(page).toHaveURL(/\/todos/);

  // Total navigation interactions from homepage: 1 — satisfies ≤2 clicks requirement
  // SC-002 PASS if we reached the target page within 2 user interactions
});

// SC-003: 95% of todo loads complete within 10 seconds for connected sources
test('SC-003: todo list renders within 10 seconds for a connected source', async ({ page }) => {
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

  // Simulate a realistic (but still fast) API response — not instant
  await page.route('**/api/v1/todos', async (route) => {
    // Delayed 200 ms to simulate real network latency without disqualifying the test
    await new Promise((resolve) => setTimeout(resolve, 200));
    await route.fulfill({
      status: 200,
      contentType: 'application/json',
      body: JSON.stringify({
        items: [
          {
            todoId: 'WF-001',
            sourceSystem: 'WORKFLOW',
            title: 'Approve leave request',
            status: 'OPEN',
            priority: 'HIGH',
            sourceUpdatedAt: '2026-03-28T09:00:00+08:00',
            dueAt: '2026-03-29T09:00:00+08:00',
            navigationUrl: 'https://workflow.bank.internal/tasks/WF-001',
          },
        ],
        syncStatuses: [
          {
            sourceSystem: 'WORKFLOW',
            state: 'FRESH',
            lastSuccessAt: '2026-03-28T09:00:00+08:00',
            lastAttemptAt: '2026-03-28T09:00:00+08:00',
            message: null,
          },
        ],
      }),
    });
  });

  const startMs = Date.now();
  await page.goto('/todos');

  // Wait for at least one todo item to appear in the list
  await expect(page.getByText('Approve leave request')).toBeVisible({ timeout: 10_000 });
  const elapsedMs = Date.now() - startMs;

  // SC-003 threshold: 10 000 ms
  expect(elapsedMs, `SC-003 todo render exceeded 10s (actual: ${elapsedMs}ms)`).toBeLessThan(10_000);
});
