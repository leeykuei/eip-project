import type { SourceSyncStatus, StaleDataSummary } from './models';

export function isStaleState(status: SourceSyncStatus): boolean {
  return status.state === 'STALE' || status.state === 'ERROR';
}

export function summarizeStaleData(statuses: SourceSyncStatus[]): StaleDataSummary {
  const staleSourceSystems = statuses.filter(isStaleState).map((status) => status.sourceSystem);

  const latestSuccessAt = statuses
    .map((status) => status.lastSuccessAt)
    .filter((value): value is string => Boolean(value))
    .sort((a, b) => b.localeCompare(a))[0] ?? null;

  return {
    hasStaleData: staleSourceSystems.length > 0,
    staleSourceSystems,
    latestSuccessAt,
  };
}
