import { apiClient } from '../../modules/api/client';
import type {
  DashboardConfigResponse,
  DashboardResponse,
  UpdateDashboardConfigRequest,
} from './types';

export async function fetchDashboard(): Promise<DashboardResponse> {
  const { data } = await apiClient.get<DashboardResponse>('/dashboard');
  return data;
}

export async function fetchDashboardConfig(): Promise<DashboardConfigResponse> {
  const { data } = await apiClient.get<DashboardConfigResponse>('/dashboard/config');
  return data;
}

export async function updateDashboardConfig(
  request: UpdateDashboardConfigRequest
): Promise<DashboardConfigResponse> {
  const { data } = await apiClient.put<DashboardConfigResponse>('/dashboard/config', request);
  return data;
}
