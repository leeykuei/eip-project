import { apiClient } from '../../modules/api/client';
import type { AuditEventListResponse, AuditQuery } from './types';

export async function queryAuditEvents(query: AuditQuery): Promise<AuditEventListResponse> {
  const { data } = await apiClient.get<AuditEventListResponse>('/audit/events', {
    params: query,
  });
  return data;
}
