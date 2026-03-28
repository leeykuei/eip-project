import { apiClient } from '../../modules/api/client';
import type { SearchResponse, SearchSourceType } from './types';

export async function searchAll(
  keyword: string,
  sourceType?: SearchSourceType
): Promise<SearchResponse> {
  const { data } = await apiClient.get<SearchResponse>('/search', {
    params: {
      keyword,
      ...(sourceType ? { sourceType } : {}),
    },
  });
  return data;
}
