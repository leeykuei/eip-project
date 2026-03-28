import { useQuery } from '@tanstack/react-query';
import { fetchAnnouncements } from './api';
import type { AnnouncementWorkflowState } from './types';

export function useAnnouncementsQuery(state?: AnnouncementWorkflowState) {
  return useQuery({
    queryKey: ['announcements', state],
    queryFn: () => fetchAnnouncements(state),
    staleTime: 60_000, // T045: announcements change infrequently; reuse cached data for 60s
  });
}
