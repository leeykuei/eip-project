# Quickstart: 銀行員工企業入口網站（EIP）統一入口

## 1. Prerequisites

- Node.js 20 LTS
- Java 25 LTS
- Maven 3.9+
- MS SQL Express（開發）
- Git

## 2. Planned Workspace Layout

```text
frontend/
backend/
specs/001-bank-eip-portal/
```

## 3. Database Setup

1. 在本機啟動 MS SQL Express。
2. 建立開發資料庫，例如 `eip_portal_dev`。
3. 設定 SQL Server 登入帳號，供 Spring Boot 本機連線。
4. 後端完成 scaffold 後，執行 Flyway migration 建立 schema。

建議的本機連線資訊：

- Host: `localhost\SQLEXPRESS`
- Database: `eip_portal_dev`
- Authentication: SQL Login 或 Windows Authentication，依團隊本機政策決定

## 4. Backend Bootstrap

目標技術：Spring Boot 3.5.x + Java 25

建議初始化依賴：

- Spring Web
- Spring Security
- OAuth2 Resource Server
- Spring Data JPA
- Validation
- Flyway Migration
- Resilience4j
- SQL Server Driver

預期本機設定檔：

```yaml
# backend/src/main/resources/application-local.yml
spring:
  datasource:
    url: jdbc:sqlserver://localhost\\SQLEXPRESS;databaseName=eip_portal_dev;encrypt=false;trustServerCertificate=true
    username: <local-user>
    password: <local-password>
  jpa:
    hibernate:
      ddl-auto: validate
  flyway:
    enabled: true
```

預期啟動方式：

```powershell
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

## 5. Frontend Bootstrap

目標技術：React 18 + TypeScript + Vite

建議初始化依賴：

- React
- TypeScript
- Vite
- React Router
- TanStack Query
- Zustand
- MUI
- Playwright
- Vitest
- React Testing Library

預期環境變數：

```env
VITE_API_BASE_URL=http://localhost:8080/api/v1
VITE_SSO_LOGIN_URL=http://localhost:8080/oauth2/authorization/eip
```

> **後端 CORS 設定**：後端預設允許 `http://localhost:5173`（由 `APP_CORS_ORIGIN_1` 環境變數控制）。若前端使用其他 port，需在啟動後端時設定：
> ```powershell
> $env:APP_CORS_ORIGIN_1 = "http://localhost:5174"
> ```

預期啟動方式：

```powershell
cd frontend
npm install
npm run dev
```

## 6. Local Verification Flow

1. 啟動 SQL Express。
2. 啟動 Spring Boot backend。
3. 啟動 React frontend。
4. 打開首頁並進行 SSO 登入。
5. 驗證首頁可載入角色預設 Dashboard。
6. 驗證待辦區可顯示來源資料或 stale 提示。
7. 驗證公告流程 API 與搜尋 API 可回應。
8. 驗證閒置 30 分鐘後需重新登入。

## 7. Test Commands

後端：

```powershell
cd backend
mvn test
```

前端：

```powershell
cd frontend
npm run test
npm run e2e
```

## 8. Production Alignment Notes

- 開發用 MS SQL Express 與正式用 MS SQL Server 必須共用同一套 migration。
- 不可在開發環境使用正式環境才有、但 Express 不支援的核心 schema 特性。
- 稽核與同步狀態欄位必須在兩個環境中都可正常建立與查詢。