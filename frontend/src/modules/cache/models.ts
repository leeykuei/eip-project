export type SyncState = 'FRESH' | 'STALE' | 'ERROR';

export interface SourceSyncStatus {
  sourceSystem: string;
  state: SyncState;
  lastSuccessAt: string;
  lastAttemptAt?: string | null;
  message?: string;
}

export interface StaleDataSummary {
  hasStaleData: boolean;
  staleSourceSystems: string[];
  latestSuccessAt: string | null;
}
