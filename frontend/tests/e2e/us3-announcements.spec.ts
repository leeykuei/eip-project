import { expect, test } from '@playwright/test';

const PUBLISHED_ANNOUNCEMENT = {
  announcementId: 'ann-001',
  title: 'Employee Notice Q2',
  summary: 'Important quarterly notice',
  workflowState: 'PUBLISHED',
  effectiveFrom: '2026-04-01T00:00:00+08:00',
  effectiveTo: '2026-04-30T00:00:00+08:00',
};

const DRAFT_ANNOUNCEMENT = {
  announcementId: 'ann-002',
  title: 'Draft Announcement',
  summary: 'Pending review',
  workflowState: 'DRAFT',
  effectiveFrom: '2026-05-01T00:00:00+08:00',
  effectiveTo: '2026-05-31T00:00:00+08:00',
};

test('US3: employee sees only published announcements', async ({ page }) => {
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

  await page.route('**/api/v1/announcements**', async (route) => {
    await route.fulfill({
      status: 200,
      contentType: 'application/json',
      body: JSON.stringify({ items: [PUBLISHED_ANNOUNCEMENT] }),
    });
  });

  await page.goto('/');
  await page.goto('/announcements');

  await expect(page.getByText('Employee Notice Q2')).toBeVisible();
  await expect(page.getByText('Draft Announcement')).toHaveCount(0);
  await expect(page.getByText('新增公告草稿')).toHaveCount(0);
});

test('US3: announcement manager sees draft and can create announcement', async ({ page }) => {
  await page.route('**/api/v1/session/me', async (route) => {
    await route.fulfill({
      status: 200,
      contentType: 'application/json',
      body: JSON.stringify({
        employeeId: 'M100001',
        displayName: 'Announcement Manager',
        roles: ['ANNOUNCEMENT_MANAGER'],
        idleTimeoutMinutes: 30,
      }),
    });
  });

  await page.route('**/api/v1/announcements**', async (route) => {
    if (route.request().method() === 'GET') {
      await route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify({ items: [PUBLISHED_ANNOUNCEMENT, DRAFT_ANNOUNCEMENT] }),
      });
    } else {
      await route.fulfill({
        status: 201,
        contentType: 'application/json',
        body: JSON.stringify({
          ...DRAFT_ANNOUNCEMENT,
          announcementId: 'ann-new',
          workflowState: 'DRAFT',
        }),
      });
    }
  });

  await page.goto('/');
  await page.goto('/announcements');

  await expect(page.getByText('Employee Notice Q2')).toBeVisible();
  await expect(page.getByText('Draft Announcement')).toBeVisible();
  await expect(page.getByText('新增公告草稿')).toBeVisible();
  await expect(page.getByText('DRAFT')).toBeVisible();
});

test('US3: search returns results including restricted for employee', async ({ page }) => {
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

  await page.route('**/api/v1/search**', async (route) => {
    await route.fulfill({
      status: 200,
      contentType: 'application/json',
      body: JSON.stringify({
        items: [
          {
            resultId: 'ann-001',
            sourceType: 'ANNOUNCEMENT',
            sourceSystem: 'EIP',
            title: 'Employee Notice Q2',
            summary: 'Quarterly update for all employees',
            visibilityState: 'VISIBLE',
            targetUrl: '/announcements/ann-001',
          },
          {
            resultId: 'ann-003',
            sourceType: 'ANNOUNCEMENT',
            sourceSystem: 'EIP',
            title: 'Restricted Draft',
            summary: null,
            visibilityState: 'RESTRICTED',
            targetUrl: null,
          },
        ],
      }),
    });
  });

  await page.goto('/');
  await page.goto('/search');

  await page.getByPlaceholder('輸入關鍵字...').fill('notice');
  await page.getByRole('button', { name: '搜尋' }).click();

  await expect(page.getByText('Employee Notice Q2')).toBeVisible();
  await expect(page.getByText('您無權限查看此項目的詳細資訊。')).toBeVisible();
  await expect(page.getByText('受限')).toBeVisible();
});

test('US3: search page is accessible from dashboard card', async ({ page }) => {
  await page.route('**/api/v1/session/me', async (route) => {
    await route.fulfill({
      status: 200,
      contentType: 'application/json',
      body: JSON.stringify({
        employeeId: 'E123456',
        displayName: 'Test User',
        roles: ['EMPLOYEE'],
        idleTimeoutMinutes: 30,
      }),
    });
  });

  await page.goto('/');
  await page.getByText('Search').click();
  await expect(page).toHaveURL(/\/search/);
  await expect(page.getByText('跨系統搜尋')).toBeVisible();
});
