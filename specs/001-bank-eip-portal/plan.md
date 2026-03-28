# Implementation Plan: 銀行員工企業入口網站（EIP）統一入口

**Branch**: `001-bank-eip-portal` | **Date**: 2026-03-26 | **Spec**: `/specs/001-bank-eip-portal/spec.md`
**Input**: Feature specification from `/specs/001-bank-eip-portal/spec.md`

## Summary

建立以 SSO 為入口的銀行 EIP Web 應用，整合跨系統待辦、公告流程、跨來源搜尋、個人化 Dashboard 與稽核追蹤。技術上採用 React + Spring Boot + SQL Server，並以 contract-first、role-explicit 與 degraded-but-usable 策略確保可追溯性與可用性。

## Technical Context

**Language/Version**: Frontend TypeScript 5.x (React 18)；Backend Java 25 (Spring Boot 3.5.x)  
**Primary Dependencies**: React Router、TanStack Query、Zustand、MUI、Spring Security OAuth2 Resource Server、Spring Data JPA、Flyway、SQL Server Driver  
**Storage**: MS SQL Express (dev) / MS SQL Server (prod) with shared Flyway migrations  
**Testing**: Frontend Vitest + Playwright；Backend JUnit/Spring Boot integration tests  
**Target Platform**: Internal web platform (desktop-first browsers) + Linux/Windows application runtime
**Project Type**: Web application (frontend + backend)  
**Performance Goals**: 對齊 SC-001~SC-008；首頁主要資料區塊需在可用來源下快速載入並提供 stale 提示  
**Constraints**: 閒置 30 分鐘必須重新驗證；所有關鍵行為需可稽核；單一來源失敗不得拖垮首頁可用性  
**Scale/Scope**: 銀行內部員工入口，涵蓋五大角色、四條核心 user stories、多來源資料整合

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

### Pre-Design Gate Check

- Principle I Security and Audit First: PASS。spec 已定義 FR-016/FR-017，且規劃要求登入、登出、查詢、跳轉與安全異常可追溯。
- Principle II Contract-First Integration: PASS。已建立 `contracts/backend-api.openapi.yaml` 作為後端接口基準。
- Principle III Role-Explicit Behavior: PASS。spec 定義五類角色，並具角色可見性/授權情境。
- Principle IV Degraded-But-Usable Availability: PASS。spec 定義來源故障時 stale data + last success 顯示。
- Principle V SQL Server Compatibility Baseline: PASS。規劃採 SQL Express/SQL Server 共用 migration。
- Quality Gates Coverage: PASS。user stories 具獨立驗證要求，且 idle timeout/security retrieval 有對應驗收方向。

### Post-Design Gate Check

- Research completeness: PASS。`research.md` 已完成關鍵技術決策與替代方案比較。
- Data model alignment: PASS。`data-model.md` 已涵蓋角色、session、公告流程、同步狀態、稽核事件等實體與狀態轉移。
- Contract alignment: PASS。`contracts/backend-api.openapi.yaml` 已覆蓋 session、dashboard、todo、announcement、search、audit 查詢接口。
- Quickstart operability: PASS。`quickstart.md` 已提供啟動與驗證流程。

## Project Structure

### Documentation (this feature)

```text
specs/001-bank-eip-portal/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   └── backend-api.openapi.yaml
└── tasks.md
```

### Source Code (repository root)

```text
backend/
├── src/
│   ├── main/
│   │   ├── java/com/bank/eip/
│   │   │   ├── api/
│   │   │   ├── application/
│   │   │   ├── domain/
│   │   │   └── infrastructure/
│   │   └── resources/
│   │       └── db/migration/
│   └── test/
│       ├── java/
│       └── integration/

frontend/
├── src/
│   ├── app/
│   ├── common/
│   ├── features/
│   └── modules/
└── tests/
    └── e2e/
```

**Structure Decision**: 採雙專案 Web 應用結構（frontend + backend）。前端以 feature/module 分層管理 UI 與跨頁狀態，後端以 API/Application/Domain/Infrastructure 分層管理整合與業務規則，並集中於 `specs/001-bank-eip-portal` 保存設計與契約工件。

## Phase Outputs

- Phase 0 (Research): 完成 `research.md`，已解決技術選型、整合模式、降級策略、安全模型與測試策略。
- Phase 1 (Design & Contracts): 完成 `data-model.md`、`contracts/backend-api.openapi.yaml`、`quickstart.md`。
- Phase 1 (Agent Context): 已規劃執行 update-agent-context 腳本更新 Copilot context。

## Complexity Tracking

無需憲章違規豁免，無額外複雜度例外申請。
