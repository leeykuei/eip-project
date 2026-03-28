# EIP Project Constitution

## Core Principles

### I. Security and Audit First

All features that touch identity, authorization, session, announcement workflow, search, or cross-system navigation MUST produce auditable events with actor, timestamp, action, and result. Security controls are mandatory requirements, not optional polish items.

### II. Contract-First Integration

External and frontend/backend interfaces MUST be defined in versioned contracts before implementation completion. Any contract change MUST be reflected in design artifacts and task plans before code merge.

### III. Role-Explicit Behavior

Business behavior MUST be role-explicit. Visibility and permitted operations for employee, supervisor, announcement manager, audit/security staff, and system administrator MUST be traceable from spec to plan to tasks.

### IV. Degraded-But-Usable Availability

When an upstream source is unavailable, the portal MUST remain usable with clearly marked stale data and last successful sync time. A single upstream failure MUST NOT make the portal home unusable.

### V. SQL Server Compatibility Baseline

Development (MS SQL Express) and production (MS SQL Server) MUST share a single migration baseline. Schema and migration choices MUST avoid environment-specific drift unless explicitly documented with fallback behavior.

## Quality Gates

- Every user story MUST include at least one explicit independent validation task.
- Performance and reliability success criteria in spec MUST map to measurable validation tasks.
- Authentication and idle timeout rules MUST be validated for success and failure paths.
- Security incident categories and retrieval path MUST be testable through API contracts and tasks.

## Delivery Workflow

- Apply incremental delivery in priority order unless documented dependency requires otherwise.
- Preserve traceability from FR items to implementation tasks.
- Keep terminology aligned across spec, data model, contracts, and tasks.

## Governance

This constitution supersedes conflicting planning conventions. Amendments require:

1. Documented change rationale.
2. Update to impacted templates or artifacts.
3. Re-check of active feature plans against updated principles.

**Version**: 1.0.0 | **Ratified**: 2026-03-26 | **Last Amended**: 2026-03-26
