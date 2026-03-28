export type AnnouncementWorkflowState =
  | 'DRAFT'
  | 'UNDER_REVIEW'
  | 'APPROVED'
  | 'PUBLISHED'
  | 'WITHDRAWN';

export interface AnnouncementSummary {
  announcementId: string;
  title: string;
  summary?: string;
  workflowState: AnnouncementWorkflowState;
  effectiveFrom: string;
  effectiveTo: string;
}

export interface AnnouncementDetail extends AnnouncementSummary {
  content: string;
  targetAudience?: string;
}

export interface AnnouncementListResponse {
  items: AnnouncementSummary[];
}

export interface CreateAnnouncementRequest {
  title: string;
  summary: string;
  content: string;
  targetAudience: string;
  effectiveFrom: string;
  effectiveTo: string;
}
