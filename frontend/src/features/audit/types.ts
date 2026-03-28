export type AuditEvent = {
  auditEventId: number;
  eventType: string;
  category: 'SECURITY' | 'OPERATIONAL';
  employeeId: string;
  resourceType?: string;
  resourceId?: string;
  result: string;
  occurredAt: string;
};

export type AuditEventListResponse = {
  items: AuditEvent[];
};

export type AuditQuery = {
  employeeId?: string;
  eventType?: string;
  category?: 'SECURITY' | 'OPERATIONAL';
  from?: string;
  to?: string;
};
