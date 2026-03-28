import { expect, test } from '@playwright/test';

test('US2: show multi-source todos and stale fallback message', async ({ page }) => {
  await page.route('**/api/v1/session/me', async (route) => {
    await route.fulfill({ status: 401, body: '{}' });
  });

  await page.route('**/api/v1/todos', async (route) => {
    await route.fulfill({
      status: 200,
      contentType: 'application/json',
      body: JSON.stringify({
        items: [
          {
            todoId: 'WF-E123456-001',
            sourceSystem: 'WORKFLOW',
            title: 'Workflow approval pending',
            status: 'OPEN',
            priority: 'HIGH',
            sourceUpdatedAt: '2026-03-26T08:00:00+08:00',
            dueAt: '2026-03-27T08:00:00+08:00',
            navigationUrl: 'https://workflow.local/tasks/WF-REF-001'
          },
          {
            todoId: 'BPM-E123456-001',
            sourceSystem: 'BPM',
            title: 'BPM process review',
            status: 'IN_PROGRESS',
            priority: 'MEDIUM',
            sourceUpdatedAt: '2026-03-26T07:30:00+08:00',
            dueAt: null,
            navigationUrl: 'https://bpm.local/tasks/BPM-REF-001'
          }
        ],
        syncStatuses: [
          {
            sourceSystem: 'WORKFLOW',
            state: 'FRESH',
            lastSuccessAt: '2026-03-26T08:00:00+08:00',
            lastAttemptAt: '2026-03-26T08:00:00+08:00',
            message: null
          },
          {
            sourceSystem: 'BPM',
            state: 'STALE',
            lastSuccessAt: '2026-03-26T07:00:00+08:00',
            lastAttemptAt: '2026-03-26T08:00:00+08:00',
            message: 'Source unavailable, using last successful snapshot'
          }
        ]
      })
    });
  });

  await page.goto('/login');
  await page.getByRole('button', { name: 'Mock Login (Local)' }).click();

  await expect(page.getByText('WORKFLOW')).toBeVisible();
  await expect(page.getByText('BPM')).toBeVisible();
  await expect(page.getByText('目前部分來源為延遲資料')).toBeVisible();
});
