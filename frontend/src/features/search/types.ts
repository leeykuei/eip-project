export type SearchSourceType = 'DOCUMENT' | 'CONTACT' | 'ANNOUNCEMENT';
export type SearchVisibility = 'VISIBLE' | 'RESTRICTED';

export interface SearchResult {
  resultId: string;
  sourceType: SearchSourceType;
  sourceSystem?: string;
  title: string;
  summary?: string;
  visibilityState: SearchVisibility;
  targetUrl?: string | null;
}

export interface SearchResponse {
  items: SearchResult[];
}
