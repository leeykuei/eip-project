# Data Model: 銀行員工企業入口網站（EIP）統一入口

## Entity: EmployeeIdentity

- Purpose: 表示登入員工與其授權資訊。
- Fields:
- `employeeId`: 唯一識別。
- `displayName`: 顯示名稱。
- `departmentCode`: 所屬部門。
- `email`: 企業郵件。
- `status`: 啟用、停用。
- `lastLoginAt`: 最近成功登入時間。
- Relationships:
- 對多個 `BusinessRoleAssignment`。
- 對一個 `DashboardConfiguration`。
- 對多個 `AuditEvent`。
- Validation:
- `employeeId` 不可為空且全系統唯一。
- 停用身分不得建立新登入工作階段。

## Entity: BusinessRoleAssignment

- Purpose: 表示員工被授予的一個或多個業務角色。
- Fields:
- `assignmentId`: 唯一識別。
- `employeeId`: 對應員工。
- `roleCode`: 一般員工、主管、公告管理員、稽核資訊安全人員、系統管理員。
- `effectiveFrom`: 生效時間。
- `effectiveTo`: 失效時間，可為空。
- Validation:
- 同一員工同一角色在相同生效期間不得重複。
- 已失效角色不得參與權限判斷。

## Entity: UserSession

- Purpose: 表示 SSO 之後的入口網站工作階段。
- Fields:
- `sessionId`: 工作階段識別碼。
- `employeeId`: 對應員工。
- `issuedAt`: 建立時間。
- `lastActivityAt`: 最近活動時間。
- `expiresAt`: 到期時間。
- `status`: Active、Expired、LoggedOut。
- Validation:
- 閒置超過 30 分鐘後必須轉為 `Expired`。
- `LoggedOut` 或 `Expired` 工作階段不得再存取保護資源。

## Entity: TodoItem

- Purpose: 表示來自 Workflow、BPM、公文等來源系統的整合待辦。
- Fields:
- `todoId`: EIP 內部識別碼。
- `sourceSystem`: 來源系統代碼。
- `sourceReferenceId`: 來源系統原始識別。
- `title`: 主旨。
- `status`: Open、InProgress、Completed、Unavailable。
- `priority`: Low、Medium、High。
- `assignedEmployeeId`: 指派人。
- `dueAt`: 到期時間，可為空。
- `sourceUpdatedAt`: 來源最後更新時間。
- `navigationUrl`: 導向來源系統的位置。
- Relationships:
- 關聯一個 `SyncStatus`。
- 可產生多個 `AuditEvent`。
- Validation:
- `sourceSystem` + `sourceReferenceId` 必須唯一。
- 對員工顯示時須先通過其角色與授權檢查。

## Entity: SyncStatus

- Purpose: 表示各整合來源目前資料可用性與最近成功同步狀態。
- Fields:
- `syncStatusId`: 唯一識別。
- `sourceSystem`: 來源系統代碼。
- `lastSuccessAt`: 最近成功同步時間。
- `lastAttemptAt`: 最近同步嘗試時間。
- `state`: Fresh、Stale、Error。
- `message`: 提示訊息，可為空。
- Validation:
- 當 `state` 為 `Stale` 或 `Error` 時，`lastSuccessAt` 仍須保留最近一次成功值。
- 同一來源同一時刻僅有一筆目前有效狀態。

## Entity: Announcement

- Purpose: 表示 EIP 原生公告內容與流程狀態。
- Fields:
- `announcementId`: 唯一識別。
- `title`: 公告標題。
- `summary`: 摘要。
- `content`: 內容本文。
- `targetAudience`: 適用對象條件。
- `effectiveFrom`: 發布起始時間。
- `effectiveTo`: 發布結束時間。
- `workflowState`: Draft、UnderReview、Approved、Published、Withdrawn。
- `createdBy`: 建立者。
- `updatedBy`: 最近修改者。
- Relationships:
- 對多個 `AnnouncementWorkflowEvent`。
- 對多個 `AuditEvent`。
- Validation:
- `effectiveTo` 必須晚於 `effectiveFrom`。
- 未達 `Approved` 不得進入 `Published`。
- `Published` 且仍在有效期間內才可對一般員工顯示。

## Entity: AnnouncementWorkflowEvent

- Purpose: 記錄公告流程中的每一次狀態轉移。
- Fields:
- `eventId`: 唯一識別。
- `announcementId`: 對應公告。
- `fromState`: 原狀態。
- `toState`: 新狀態。
- `actedBy`: 操作者。
- `actedAt`: 操作時間。
- `comment`: 備註，可為空。
- Validation:
- 狀態轉移必須符合允許的流程路徑。
- 執行者必須具有對應角色權限。

## Entity: QuickLink

- Purpose: 表示首頁上的系統快速入口。
- Fields:
- `quickLinkId`: 唯一識別。
- `name`: 顯示名稱。
- `targetUrl`: 目標位置。
- `iconKey`: 圖示代碼。
- `roleVisibility`: 可見角色條件。
- `defaultOrder`: 預設排序。
- Validation:
- 只能顯示給授權角色。
- `defaultOrder` 在同一角色範圍內不得重複。

## Entity: DashboardConfiguration

- Purpose: 表示角色預設首頁與使用者個人調整後的 Dashboard 配置。
- Fields:
- `configurationId`: 唯一識別。
- `employeeId`: 對應員工。
- `rolePresetCode`: 套用的角色預設版型。
- `moduleOrder`: 模組順序集合。
- `quickLinkOrder`: 常用入口排序集合。
- `updatedAt`: 最近修改時間。
- Validation:
- 個人化設定不得加入角色原本不可見的模組。
- 模組順序不可重複且需涵蓋所有可見模組。

## Entity: SearchResult

- Purpose: 表示聚合後回傳給前端的統一搜尋結果。
- Fields:
- `resultId`: 結果識別。
- `sourceType`: 文件、通訊錄、公告。
- `sourceSystem`: 來源系統。
- `title`: 標題。
- `summary`: 摘要。
- `targetUrl`: 導向位置。
- `visibilityState`: Visible、Restricted。
- Validation:
- 僅可回傳使用者有權限查看的結果。
- `Restricted` 結果不得暴露可導向連結。

## Entity: AuditEvent

- Purpose: 表示需被追蹤與查詢的操作或安全事件。
- Fields:
- `auditEventId`: 唯一識別。
- `eventType`: Login、Logout、Search、TodoView、AnnouncementPublish、JumpToSystem 等。
- `employeeId`: 操作者。
- `sessionId`: 工作階段。
- `resourceType`: 目標資源類型。
- `resourceId`: 目標資源識別。
- `result`: Success、Denied、Error。
- `occurredAt`: 事件時間。
- `detailsJson`: 補充內容。
- Validation:
- 所有關鍵事件必須可追溯到操作者與時間。
- `detailsJson` 不得存放超出法規允許的敏感內容。

## State Transitions

### Announcement.workflowState

- `Draft -> UnderReview`
- `UnderReview -> Draft`
- `UnderReview -> Approved`
- `Approved -> Published`
- `Published -> Withdrawn`
- `Published -> Draft` 不允許
- `Draft -> Published` 不允許

### UserSession.status

- `Active -> Expired`：閒置達 30 分鐘或 token 過期
- `Active -> LoggedOut`：使用者主動登出
- `Expired -> Active`：不允許，需建立新 session

### SyncStatus.state

- `Fresh -> Stale`：超過可接受新鮮度門檻但仍有最近一次成功資料
- `Fresh -> Error`：最新同步失敗且本次無可用新資料
- `Error -> Fresh`：來源恢復並同步成功