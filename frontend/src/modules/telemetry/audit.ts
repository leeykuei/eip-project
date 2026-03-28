export function trackEvent(eventType: string, payload?: Record<string, unknown>) {
  // Placeholder telemetry sink for future integration.
  // eslint-disable-next-line no-console
  console.info('[telemetry]', eventType, payload ?? {});
}
