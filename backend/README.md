# EIP Backend (Spring Boot 3.5.x, Java 25)

## Prerequisites

- Java 25
- Maven 3.9+
- SQL Server Express/Server

## Run locally

```powershell
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

## Build and test

```powershell
cd backend
mvn clean test
```

## Environment variables

| Variable | Default | Description |
|----------|---------|-------------|
| `DB_URL` | `jdbc:sqlserver://localhost\SQLEXPRESS;databaseName=eip_portal_dev;encrypt=false;trustServerCertificate=true` | JDBC connection URL |
| `DB_USERNAME` | `sa` | Database username |
| `DB_PASSWORD` | `YourStrong!Passw0rd` | Database password |
| `APP_SECURITY_ISSUER_URI` | `http://localhost:9000/realms/eip` | JWT issuer URI |
| `APP_CORS_ORIGIN_1` | `http://localhost:5173` | Allowed CORS origin (frontend URL) |

## Notes

- OAuth2 Resource Server is configured in `infrastructure/security/SecurityConfig.java`.
- Security headers (CSP, X-Frame-Options, Referrer-Policy) are enabled by default.
- CORS allowed origins are driven by `app.security.allowed-origins` (set via `APP_CORS_ORIGIN_1` env var).
- Flyway baseline migration is in `src/main/resources/db/migration/V001__baseline_schema.sql`.
- Production logging suppresses SQL parameter binding and Spring Security debug output to prevent sensitive data leakage.
