import { expect, test } from '@playwright/test';

test('US4: employee can save dashboard personalization order', async ({ page }) => {
  let saveCalled = false;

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
        modules: [
          { moduleCode: 'DASHBOARD', order: 1 },
          { moduleCode: 'TODOS', order: 2 },
          { moduleCode: 'ANNOUNCEMENTS', order: 3 },
          { moduleCode: 'SEARCH', order: 4 },
        ],
        quickLinks: [
          { quickLinkId: 'workflow', name: 'Workflow', targetUrl: 'https://workflow.local/tasks', order: 1 },
          { quickLinkId: 'bpm', name: 'BPM', targetUrl: 'https://bpm.local/tasks', order: 2 },
          { quickLinkId: 'doc', name: 'Document', targetUrl: 'https://doc.local/inbox', order: 3 },
        ],
      }),
    });
  });

  await page.route('**/api/v1/dashboard/config', async (route) => {
    if (route.request().method() === 'GET') {
      await route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify({
          rolePresetCode: 'EMPLOYEE',
          moduleOrder: ['DASHBOARD', 'TODOS', 'ANNOUNCEMENTS', 'SEARCH'],
          quickLinkOrder: ['workflow', 'bpm', 'doc'],
          updatedAt: '2026-03-26T11:00:00+08:00',
        }),
      });
      return;
    }

    saveCalled = true;
    await route.fulfill({
      status: 200,
      contentType: 'application/json',
      body: JSON.stringify({
        rolePresetCode: 'EMPLOYEE',
        moduleOrder: ['TODOS', 'DASHBOARD', 'ANNOUNCEMENTS', 'SEARCH'],
        quickLinkOrder: ['doc', 'workflow', 'bpm'],
        updatedAt: '2026-03-26T11:05:00+08:00',
      }),
    });
  });

  await page.route('**/api/v1/todos', async (route) => {
    await route.fulfill({ status: 200, contentType: 'application/json', body: JSON.stringify({ items: [], syncStatuses: [] }) });
  });

  await page.goto('/');
  await expect(page.getByText('個人化排序（最小可用）')).toBeVisible();

  await page.getByRole('button', { name: '儲存 Dashboard 排序' }).click();
  await expect(page.getByText('排序已儲存。')).toBeVisible();
  expect(saveCalled).toBeTruthy();
});

test('US4: audit-only role can query audit events but cannot manage announcements', async ({ page }) => {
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

  await page.route('**/api/v1/dashboard', async (route) => {
    await route.fulfill({
      status: 200,
      contentType: 'application/json',
      body: JSON.stringify({
        modules: [
          { moduleCode: 'DASHBOARD', order: 1 },
          { moduleCode: 'AUDIT', order: 2 },
        ],
        quickLinks: [{ quickLinkId: 'audit', name: 'Audit Console', targetUrl: 'https://audit.local/events', order: 1 }],
      }),
    });
  });

  await page.route('**/api/v1/dashboard/config', async (route) => {
    await route.fulfill({
      status: 200,
      contentType: 'application/json',
      body: JSON.stringify({
        rolePresetCode: 'AUDITOR',
        moduleOrder: ['DASHBOARD', 'AUDIT'],
        quickLinkOrder: ['audit'],
        updatedAt: '2026-03-26T11:10:00+08:00',
      }),
    });
  });

  await page.route('**/api/v1/announcements**', async (route) => {
    await route.fulfill({ status: 200, contentType: 'application/json', body: JSON.stringify({ items: [] }) });
  });

  await page.route('**/api/v1/audit/events**', async (route) => {
    await route.fulfill({
      status: 200,
      contentType: 'application/json',
      body: JSON.stringify({
        items: [
          {
            auditEventId: 1,
            eventType: 'ACCESS_DENIED',
            category: 'SECURITY',
            employeeId: 'E123456',
            result: 'DENIED',
            occurredAt: '2026-03-26T10:00:00+08:00',
          },
        ],
      }),
    });
  });

  await page.route('**/api/v1/todos', async (route) => {
    await route.fulfill({ status: 200, contentType: 'application/json', body: JSON.stringify({ items: [], syncStatuses: [] }) });
  });

  await page.goto('/announcements');
  await expect(page.getByText('新增公告草稿')).toHaveCount(0);

  await page.goto('/audit');
  await expect(page.getByText('稽核事件查詢')).toBeVisible();
  await page.getByRole('button', { name: '查詢' }).click();
  await expect(page.getByText('ACCESS_DENIED / SECURITY / DENIED')).toBeVisible();
});
