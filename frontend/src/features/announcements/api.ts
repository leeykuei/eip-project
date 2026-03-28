import { apiClient } from '../../modules/api/client';
import type {
  AnnouncementDetail,
  AnnouncementListResponse,
  AnnouncementWorkflowState,
  CreateAnnouncementRequest,
} from './types';

export async function fetchAnnouncements(
  state?: AnnouncementWorkflowState
): Promise<AnnouncementListResponse> {
  const { data } = await apiClient.get<AnnouncementListResponse>('/announcements', {
    params: state ? { state } : undefined,
  });
  return data;
}

export async function createAnnouncement(
  request: CreateAnnouncementRequest
): Promise<AnnouncementDetail> {
  const { data } = await apiClient.post<AnnouncementDetail>('/announcements', request);
  return data;
}

export async function submitForReview(announcementId: string): Promise<AnnouncementDetail> {
  const { data } = await apiClient.post<AnnouncementDetail>(
    `/announcements/${announcementId}/review`
  );
  return data;
}

export async function approveAnnouncement(announcementId: string): Promise<AnnouncementDetail> {
  const { data } = await apiClient.post<AnnouncementDetail>(
    `/announcements/${announcementId}/approve`
  );
  return data;
}

export async function publishAnnouncement(announcementId: string): Promise<AnnouncementDetail> {
  const { data } = await apiClient.post<AnnouncementDetail>(
    `/announcements/${announcementId}/publish`
  );
  return data;
}

export async function withdrawAnnouncement(announcementId: string): Promise<AnnouncementDetail> {
  const { data } = await apiClient.post<AnnouncementDetail>(
    `/announcements/${announcementId}/withdraw`
  );
  return data;
}
