# Tasks: 銀行員工企業入口網站（EIP）統一入口

**Input**: Design documents from `/specs/001-bank-eip-portal/`
**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/backend-api.openapi.yaml

**Tests**: 本清單包含每個 user story 的獨立驗收測試任務，並包含成功指標量測任務。

**Organization**: Tasks are grouped by user story to enable independent implementation and testing of each story.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this belongs to (`SETUP`, `FOUND`, `US1`, `US2`, `US3`, `US4`, `POLISH`)
- Include exact file paths in descriptions

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: 建立前後端專案骨架與基本開發工具鏈

- [x] T001 [SETUP] Create project directory structure for `backend/` and `frontend/` per [plan.md](./plan.md)
- [x] T002 [P] [SETUP] Initialize Spring Boot project files in `backend/pom.xml`, `backend/src/main/java/com/bank/eip/`, and `backend/src/main/resources/`
- [x] T003 [P] [SETUP] Initialize React + TypeScript + Vite project files in `frontend/package.json`, `frontend/tsconfig.json`, `frontend/vite.config.ts`, and `frontend/src/`
- [x] T004 [P] [SETUP] Configure frontend quality tooling in `frontend/eslint.config.js`, `frontend/.prettierrc`, and `frontend/tests/`
- [x] T005 [P] [SETUP] Configure backend build and quality defaults in `backend/pom.xml`, `backend/src/main/resources/application.yml`, and `backend/src/test/`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: 建立所有 user stories 共用的底層能力

**⚠️ CRITICAL**: No user story work can begin until this phase is complete

- [x] T006 [FOUND] Create Flyway migration baseline in `backend/src/main/resources/db/migration/V001__baseline_schema.sql` for core tables from [data-model.md](./data-model.md)
- [x] T007 [P] [FOUND] Implement SQL Server local/prod profile configuration in `backend/src/main/resources/application-local.yml` and `backend/src/main/resources/application-prod.yml`
- [x] T008 [P] [FOUND] Implement Spring Security OAuth2 resource server foundation in `backend/src/main/java/com/bank/eip/infrastructure/security/`
- [x] T009 [P] [FOUND] Implement shared API error handling and validation in `backend/src/main/java/com/bank/eip/api/ApiExceptionHandler.java` and related response models
- [x] T010 [P] [FOUND] Implement audit logging foundation in `backend/src/main/java/com/bank/eip/domain/audit/`, `backend/src/main/java/com/bank/eip/application/audit/`, and `backend/src/main/java/com/bank/eip/infrastructure/persistence/audit/`
- [x] T011 [P] [FOUND] Implement frontend app shell, theme, and route skeleton using MUI in `frontend/src/app/`, `frontend/src/common/`, and `frontend/src/app/router/`
- [x] T012 [P] [FOUND] Implement frontend API client, auth store, and query provider in `frontend/src/modules/api/`, `frontend/src/modules/auth/`, and `frontend/src/app/providers/`
- [x] T013 [FOUND] Implement session timeout handling for 30-minute idle expiration in `backend/src/main/java/com/bank/eip/infrastructure/security/` and `frontend/src/modules/auth/`
- [x] T014 [FOUND] Implement source sync status and stale-data foundation in `backend/src/main/java/com/bank/eip/domain/sync/`, `backend/src/main/java/com/bank/eip/application/sync/`, and `frontend/src/modules/cache/`
- [x] T056 [FOUND] Update API contract baseline for todo time fields and dashboard personalization endpoints in `specs/001-bank-eip-portal/contracts/backend-api.openapi.yaml` (must complete before T024, T031, and T037)

**Checkpoint**: Foundation ready - user story implementation can now begin in parallel

---

## Phase 3: User Story 1 - 單一登入與統一入口 (Priority: P1) 🎯 MVP

**Goal**: 讓員工完成 SSO 登入並進入統一入口首頁，看到符合角色的首頁與快速入口

**Independent Test**: 使用有效員工帳號登入，成功進入首頁；不同角色登入時僅看到其授權模組與快速入口；閒置 30 分鐘後需重新登入

### Implementation for User Story 1

- [x] T015 [P] [US1] Implement current session and user context endpoint in `backend/src/main/java/com/bank/eip/api/session/SessionController.java` and `backend/src/main/java/com/bank/eip/application/session/`
- [x] T016 [P] [US1] Implement employee identity, role assignment, and quick link persistence in `backend/src/main/java/com/bank/eip/domain/identity/` and `backend/src/main/java/com/bank/eip/infrastructure/persistence/identity/`
- [x] T017 [US1] Implement dashboard shell endpoint for role-based entry data in `backend/src/main/java/com/bank/eip/api/dashboard/DashboardController.java` and `backend/src/main/java/com/bank/eip/application/dashboard/`
- [x] T018 [P] [US1] Implement frontend login/session bootstrap flow in `frontend/src/modules/auth/`, `frontend/src/app/router/ProtectedRoute.tsx`, and `frontend/src/features/dashboard/`
- [x] T019 [P] [US1] Implement MUI-based unified homepage shell and quick links view in `frontend/src/features/dashboard/` and `frontend/src/common/components/navigation/`
- [x] T020 [US1] Add role-based visibility and unauthorized-state handling across `backend/src/main/java/com/bank/eip/infrastructure/security/` and `frontend/src/modules/auth/permissions.ts`
- [x] T021 [US1] Add audit events for login, logout, and quick-link jump in `backend/src/main/java/com/bank/eip/application/audit/` and `frontend/src/modules/telemetry/`
- [x] T048 [US1] Add independent acceptance test for SSO entry, role visibility, and idle re-auth in `backend/src/test/integration/` and `frontend/tests/e2e/`

**Checkpoint**: User Story 1 should be fully functional and testable independently

---

## Phase 4: User Story 2 - 跨系統待辦整合 (Priority: P1)

**Goal**: 在首頁整合呈現 Workflow、BPM、公文待辦，並支援 stale data 降級與跳轉處理

**Independent Test**: 員工登入後可看到多來源待辦；某一來源異常時仍可看到最近一次成功資料與延遲提示；點選待辦可前往來源系統

### Implementation for User Story 2

- [x] T022 [P] [US2] Implement todo and sync status entities plus repositories in `backend/src/main/java/com/bank/eip/domain/todo/`, `backend/src/main/java/com/bank/eip/domain/sync/`, and `backend/src/main/java/com/bank/eip/infrastructure/persistence/todo/`
- [x] T023 [P] [US2] Implement Workflow, BPM, and document adapters in `backend/src/main/java/com/bank/eip/infrastructure/integration/workflow/`, `.../bpm/`, and `.../document/`
- [x] T024 [US2] Implement aggregated todo application service and `/api/v1/todos` endpoint in `backend/src/main/java/com/bank/eip/application/todo/` and `backend/src/main/java/com/bank/eip/api/todo/TodoController.java`
- [x] T025 [US2] Implement scheduled sync or refresh orchestration with fallback metadata in `backend/src/main/java/com/bank/eip/infrastructure/scheduling/` and related Resilience4j configuration
- [x] T026 [P] [US2] Implement frontend todo query hooks, stale indicators, and source-grouped list UI in `frontend/src/features/todos/` and `frontend/src/modules/cache/`
- [x] T027 [US2] Implement todo navigation handling and source availability messaging in `frontend/src/features/todos/` and `frontend/src/common/components/feedback/`
- [x] T028 [US2] Add audit events for todo view and cross-system jump in `backend/src/main/java/com/bank/eip/application/audit/` and `frontend/src/modules/telemetry/`
- [x] T049 [US2] Add independent acceptance test for multi-source todos and stale fallback behavior in `backend/src/test/integration/` and `frontend/tests/e2e/`

**Checkpoint**: User Stories 1 and 2 should both work independently

---

## Phase 5: User Story 3 - 集中公告與跨系統搜尋 (Priority: P2)

**Goal**: 提供完整公告流程與跨系統搜尋，並確保權限與流程狀態正確

**Independent Test**: 公告管理員可建立公告並完成覆核、核准、發布、下架流程；一般員工只看到已發布公告；搜尋可整合文件、通訊錄、公告結果且不外洩無權限內容

### Implementation for User Story 3

- [x] T029 [P] [US3] Implement announcement and workflow-event entities plus repositories in `backend/src/main/java/com/bank/eip/domain/announcement/` and `backend/src/main/java/com/bank/eip/infrastructure/persistence/announcement/`
- [x] T030 [US3] Implement announcement workflow state machine and role checks in `backend/src/main/java/com/bank/eip/application/announcement/`
- [x] T031 [US3] Implement announcement API endpoints from [backend-api.openapi.yaml](./contracts/backend-api.openapi.yaml) in `backend/src/main/java/com/bank/eip/api/announcement/`
- [x] T032 [P] [US3] Implement search aggregation service and `/api/v1/search` endpoint in `backend/src/main/java/com/bank/eip/application/search/`, `backend/src/main/java/com/bank/eip/api/search/SearchController.java`, and source adapters
- [x] T033 [P] [US3] Implement frontend announcement management and announcement list views in `frontend/src/features/announcements/`
- [x] T034 [P] [US3] Implement frontend search page, filters, and restricted-result handling in `frontend/src/features/search/`
- [x] T035 [US3] Add audit events for announcement state transitions, announcement access, and search execution in `backend/src/main/java/com/bank/eip/application/audit/` and `frontend/src/modules/telemetry/`
- [x] T050 [US3] Add independent acceptance test for announcement workflow gating and restricted search results in `backend/src/test/integration/` and `frontend/tests/e2e/`

**Checkpoint**: User Stories 1, 2, and 3 should be independently functional

---

## Phase 6: User Story 4 - 個人化首頁與稽核追蹤 (Priority: P2)

**Goal**: 提供角色預設且可調整排序的 Dashboard，並讓稽核/資安人員查詢完整操作紀錄

**Independent Test**: 員工可調整模組順序與常用入口排序並於重新登入後保留；稽核人員可查詢關鍵事件但不能管理公告或系統設定

### Implementation for User Story 4

- [x] T036 [P] [US4] Implement dashboard configuration entity and persistence in `backend/src/main/java/com/bank/eip/domain/dashboard/` and `backend/src/main/java/com/bank/eip/infrastructure/persistence/dashboard/`
- [x] T037 [US4] Implement dashboard personalization APIs in `backend/src/main/java/com/bank/eip/api/dashboard/` and `backend/src/main/java/com/bank/eip/application/dashboard/`
- [x] T038 [P] [US4] Implement audit event query endpoint and authorization rules in `backend/src/main/java/com/bank/eip/api/audit/AuditController.java` and `backend/src/main/java/com/bank/eip/application/audit/`
- [x] T039 [P] [US4] Implement frontend dashboard personalization UI in `frontend/src/features/dashboard/` and `frontend/src/common/components/dashboard/`
- [x] T040 [P] [US4] Implement frontend audit query screens for authorized roles in `frontend/src/features/audit/`
- [x] T041 [US4] Persist module order and quick-link order end-to-end in `backend/src/main/java/com/bank/eip/application/dashboard/` and `frontend/src/features/dashboard/`
- [x] T042 [US4] Enforce role boundaries for audit-only users across backend and frontend permission layers in `backend/src/main/java/com/bank/eip/infrastructure/security/` and `frontend/src/modules/auth/permissions.ts`
- [x] T051 [US4] Add security incident classification and query support for FR-017 in `backend/src/main/java/com/bank/eip/domain/audit/`, `backend/src/main/java/com/bank/eip/api/audit/`, and `frontend/src/features/audit/`
- [x] T052 [US4] Add independent acceptance test for personalization persistence and audit-role boundary in `backend/src/test/integration/` and `frontend/tests/e2e/`

**Checkpoint**: All user stories should now be independently functional

---

## Phase 7: Polish & Cross-Cutting Concerns

**Purpose**: 收斂跨故事品質、文件與驗證工作

- [x] T043 [P] [POLISH] Align OpenAPI contract and implementation notes in `specs/001-bank-eip-portal/contracts/backend-api.openapi.yaml` and generated backend API docs
- [x] T044 [POLISH] Harden security headers, CORS, and sensitive logging rules in `backend/src/main/java/com/bank/eip/infrastructure/security/` and `frontend/src/modules/api/`
- [x] T045 [P] [POLISH] Optimize dashboard and todo loading experience across `frontend/src/features/dashboard/`, `frontend/src/features/todos/`, and backend aggregation services
- [x] T046 [POLISH] Validate [quickstart.md](./quickstart.md) against actual bootstrap commands and update discrepancies
- [x] T047 [POLISH] Finalize developer documentation and environment examples in `backend/README.md`, `frontend/README.md`, and `specs/001-bank-eip-portal/quickstart.md`
- [x] T053 [POLISH] Add measurable validation tasks for SC-001, SC-002, and SC-003 in `backend/src/test/integration/`, `frontend/tests/e2e/`, and performance-run notes
- [x] T054 [POLISH] Add explicit re-auth failure-path validation for FR-019 in `backend/src/test/integration/` and `frontend/tests/e2e/`

---

## Dependencies & Execution Order

### Phase Dependencies

- **Phase 1: Setup**: No dependencies - can start immediately
- **Phase 2: Foundational**: Depends on Setup completion - blocks all user stories
- **Phase 3: US1**: Depends on Foundational completion
- **Phase 4: US2**: Depends on Foundational completion; can proceed in parallel with US1 once shared auth and sync foundation exist
- **Phase 5: US3**: Depends on Foundational completion; can proceed after shared auth, audit, and persistence foundations exist
- **Phase 6: US4**: Depends on Foundational completion and benefits from US1 dashboard shell and audit foundation
- **Phase 7: Polish**: Depends on all desired user stories being complete

### User Story Dependencies

- **US1**: Independent MVP after foundational phase
- **US2**: Independent after foundational phase, but reuses auth/session and audit foundation
- **US3**: Independent after foundational phase, but reuses auth/session and audit foundation
- **US4**: Depends on dashboard shell from US1 and audit foundation from Phase 2

### Parallel Opportunities

- `T002`, `T003`, `T004`, and `T005` can run in parallel after `T001`
- `T007` to `T012` can run in parallel after initial setup
- `T016`, `T017`, `T019`, and `T020` can run in parallel within US1
- `T024`, `T025`, and `T028` can run in parallel within US2
- `T032`, `T035`, `T036`, and `T037` can run in parallel after US3 backend contract stabilization
- `T040` and `T042` can run in parallel within US4; `T043` and `T044` can run in parallel within Phase 7

## Implementation Strategy

### MVP First

1. Complete Phase 1 and Phase 2
2. Complete US1 to deliver secure unified entry
3. Complete US2 to deliver core EIP operational value through aggregated todos
4. Validate login, authorization, timeout, stale-data fallback, and cross-system navigation

### Incremental Delivery

1. Deliver US1 as secure entry MVP
2. Deliver US2 for day-to-day work efficiency
3. Deliver US3 for announcements and federated search
4. Deliver US4 for personalization and audit operations

### Parallel Team Strategy

1. One stream builds backend foundation while another builds frontend shell during Setup and Foundational phases
2. After foundation completion:
   - Stream A: US1 + US4 dashboard and permissions
   - Stream B: US2 source adapters and todo UI
   - Stream C: US3 announcements and search

## Notes

- `[P]` tasks affect different files and can be executed in parallel
- Each task description includes target paths for implementation traceability
- Keep user stories independently demonstrable at each checkpoint
- Any schema changes must remain compatible with both MS SQL Express and MS SQL Server