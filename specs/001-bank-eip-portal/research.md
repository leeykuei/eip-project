# Research: 銀行員工企業入口網站（EIP）統一入口

## Decision 1: 前端採 React SPA with TypeScript + conservative enterprise stack

- Decision: 前端使用 React 18 + TypeScript 5.x，搭配 Vite、React Router、TanStack Query、Zustand 與 MUI，並以 feature-based 結構拆分 dashboard、todos、announcements、search、audit 等模組。
- Rationale: EIP 首頁同時包含多種資料來源、角色差異與個人化排序需求，前端需要清楚切割業務功能與共用模組。React Router 在企業團隊中的熟悉度與生態成熟度較高，可降低 onboarding 與維護成本；TanStack Query 適合處理多來源快取與 stale data 顯示，Zustand 適合維持較輕量的 session/state；MUI 在企業內部系統中成熟度高，主題系統完整，對表單、表格、導覽與權限型頁面有穩定支援。
- Alternatives considered: TanStack Router 雖然型別能力強，但對多數團隊的學習與維護成本較高，因此本案改採 React Router；Ant Design 元件完整，但預設視覺語言較強、二次品牌化成本較高，因此本案優先採 MUI；Next.js 因本案主要依賴獨立 Spring Boot API 且不需要 SSR 而未採用。

## Decision 2: 後端採單一 Spring Boot 平台 + adapter-based integration

- Decision: 後端使用單一 Spring Boot 平台，透過 controller / application / domain / infrastructure 分層，並在 infrastructure.integration 中實作 Workflow、BPM、公文與搜尋來源 adapter。
- Rationale: EIP 是整合入口與流程協調平台，主要複雜度在安全、聚合、流程狀態與審計，不在於需要大量獨立部署的微服務。單一平台便於統一權限、公告流程與 audit log 策略，同時用 adapter 隔離外部系統差異。
- Alternatives considered: 微服務拆分會增加部署、交易一致性與權限治理複雜度，因此未採用；單純同步直連外部系統則會造成故障傳播與可測性不佳，因此未採用。

## Decision 3: 多來源待辦與搜尋資料採 cache + stale metadata 降級策略

- Decision: 對整合來源資料採背景同步或受控查詢，並保存最近一次成功同步時間與同步狀態；當來源異常時回傳最近一次成功資料與 stale 標示。
- Rationale: 規格已明確要求首頁在來源異常時仍可運作，且需標示資料延遲。這要求後端回傳同步狀態，前端則以提示元件呈現最後成功同步時間，避免首頁因單一來源故障全站失效。
- Alternatives considered: 來源異常時直接隱藏區塊會損失資訊透明度；任一來源失敗即中止首頁載入則與 EIP 入口價值相衝突，因此未採用。

## Decision 4: 公告流程以明確狀態機與角色責任實作

- Decision: 公告功能以 EIP 原生流程實作，至少支援草稿、覆核、核准、發布、下架等狀態，並記錄每次狀態轉換的操作者、時間與結果。
- Rationale: 規格已確定公告不是單純展示，而是正式治理流程的一部分。狀態機可避免未核准即發布，並讓公告管理員、主管或核准角色的責任邊界可被稽核追蹤。
- Alternatives considered: 僅保留公告 CRUD 並以權限控制可見性，無法完整表達流程責任；直接整合外部公告系統則與本次規格的完整公告流程不符。

## Decision 5: 資安與登入採 OAuth2/OIDC SSO + 30 分鐘閒置逾時

- Decision: 後端作為 OAuth2 Resource Server，沿用既有企業 SSO；前端以 session-aware route guard 控制頁面，並在使用者閒置達 30 分鐘時強制重新登入。
- Rationale: 規格已固定 30 分鐘閒置逾時與單一登入前提。此設計能兼顧集中登入、角色授權與安全要求，同時保留後端對跨系統跳轉與審計事件的統一控制。
- Alternatives considered: 純前端 localStorage token 方案安全性不足；伺服器端傳統 session 雖可行，但對 SPA 與多來源整合的可擴展性較差，因此未作為首選。

## Decision 6: 資料庫採 SQL Server 共用 schema baseline，開發 Express、正式 Server

- Decision: 開發使用 MS SQL Express，正式使用 MS SQL Server，兩者共用同一份 Flyway migration 腳本與相容的 SQL Server 功能基線。
- Rationale: 使用相同 vendor 與 migration pipeline，可降低 schema 漂移風險。正式環境可額外啟用進階索引、稽核與維運能力，但 schema 與核心欄位定義必須維持 Express 相容。
- Alternatives considered: 開發改用 H2 或 SQLite 將造成型別、索引與 SQL 語法差異；維護兩套 schema 則會明顯提高風險與成本，因此未採用。

## Decision 7: 搜尋範圍以 federated search 結果聚合為主，不在第一階段自建全文索引平台

- Decision: 第一階段由後端聚合文件、通訊錄與公告三類來源結果，回傳統一搜尋結果模型；是否建立獨立全文索引平台延後至有明確負載證據後再評估。
- Rationale: 規格要求的是跨系統搜尋可用與權限正確，而非先行建置大型搜尋平台。先做 federated aggregation 可更快對齊來源權限與結果顯示邏輯。
- Alternatives considered: 直接導入 Elasticsearch 會拉高基礎設施與同步複雜度；完全依賴前端分散呼叫則難以做統一權限與稽核。

## Decision 8: 測試策略採前後端分層測試 + 關鍵流程 E2E

- Decision: 前端以 unit/integration/e2e 分層測試 UI、路由與 stale state，後端以 unit/integration/contract 測試 API、公告流程、權限與 adapter；關鍵流程再補 SSO、待辦聚合、公告發布、搜尋與逾時登出的 E2E 驗證。
- Rationale: 本案風險集中在多來源整合、角色權限、流程狀態與故障降級，單靠單元測試不足；但若全面依賴 E2E，成本與回饋速度又太差。
- Alternatives considered: 純單元測試無法驗證整合 adapter 與 session 行為；純 E2E 會導致回歸速度過慢，因此未採用。