const AUDIT_ROLES = new Set(['AUDITOR', 'SECURITY_AUDITOR', 'ADMIN']);
const ANNOUNCEMENT_MANAGE_ROLES = new Set(['ANNOUNCEMENT_MANAGER', 'MANAGER', 'ADMIN']);

export function canViewModule(moduleCode: string, roles: string[]): boolean {
  if (moduleCode === 'AUDIT') {
    return roles.some((role) => AUDIT_ROLES.has(role));
  }
  return true;
}

export function canViewQuickLink(targetUrl: string, roles: string[]): boolean {
  const isAuditLink = targetUrl.includes('audit');
  if (!isAuditLink) {
    return true;
  }
  return roles.some((role) => AUDIT_ROLES.has(role));
}

export function canManageAnnouncements(roles: string[]): boolean {
  return roles.some((role) => ANNOUNCEMENT_MANAGE_ROLES.has(role));
}

export function canApproveAnnouncements(roles: string[]): boolean {
  return roles.some((r) => ['MANAGER', 'ADMIN'].includes(r));
}

export function canQueryAuditEvents(roles: string[]): boolean {
  return roles.some((role) => AUDIT_ROLES.has(role));
}

export function isAuditOnlyUser(roles: string[]): boolean {
  return canQueryAuditEvents(roles) && !canManageAnnouncements(roles);
}

