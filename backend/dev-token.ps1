<#
.SYNOPSIS
    Generate a local dev JWT for EIP backend testing (profile=local only).

.DESCRIPTION
    Produces a HS256-signed JWT compatible with LocalDevJwtConfig.java.
    The token can be used in Authorization: Bearer <token> headers against
    http://localhost:8080 when running with spring profile=local.

.PARAMETER EmployeeId
    Employee ID to embed in sub and employee_id claims. Default: E123456

.PARAMETER Role
    Business role name. One of: EMPLOYEE, MANAGER, ANNOUNCEMENT_MANAGER,
    AUDIT_SECURITY, SYSTEM_ADMIN. Default: EMPLOYEE

.PARAMETER ExpiresInHours
    Token validity in hours. Default: 8

.EXAMPLE
    .\dev-token.ps1
    .\dev-token.ps1 -Role AUDIT_SECURITY
    .\dev-token.ps1 -EmployeeId E654321 -Role MANAGER -ExpiresInHours 2
#>
param(
    [string]$EmployeeId    = "E123456",
    [string]$Role          = "EMPLOYEE",
    [int]   $ExpiresInHours = 8
)

$secret      = "eip-local-dev-hmac-secret-key-32"
$secretBytes = [System.Text.Encoding]::UTF8.GetBytes($secret)

function ConvertTo-Base64Url([byte[]]$bytes) {
    [System.Convert]::ToBase64String($bytes) -replace '=+$', '' -replace '\+', '-' -replace '/', '_'
}

$headerJson  = '{"alg":"HS256","typ":"JWT"}'
$headerB64   = ConvertTo-Base64Url ([System.Text.Encoding]::UTF8.GetBytes($headerJson))

$now         = [DateTimeOffset]::UtcNow.ToUnixTimeSeconds()
$exp         = $now + ($ExpiresInHours * 3600)
$payloadJson = "{`"sub`":`"$EmployeeId`",`"employee_id`":`"$EmployeeId`",`"roles`":[`"$Role`"],`"iat`":$now,`"exp`":$exp}"
$payloadB64  = ConvertTo-Base64Url ([System.Text.Encoding]::UTF8.GetBytes($payloadJson))

$sigInput    = "$headerB64.$payloadB64"
$hmac        = [System.Security.Cryptography.HMACSHA256]::new($secretBytes)
$sigB64      = ConvertTo-Base64Url ($hmac.ComputeHash([System.Text.Encoding]::UTF8.GetBytes($sigInput)))
$hmac.Dispose()

$token = "$sigInput.$sigB64"

Write-Host ""
Write-Host "=== EIP Dev Token ===" -ForegroundColor Cyan
Write-Host "Employee : $EmployeeId"
Write-Host "Role     : $Role"
Write-Host "Expires  : $(([DateTimeOffset]::FromUnixTimeSeconds($exp)).LocalDateTime)"
Write-Host ""
Write-Host "Authorization: Bearer $token" -ForegroundColor Yellow
Write-Host ""
Write-Host "=== Quick Test (session/me) ===" -ForegroundColor Cyan
Write-Host "Invoke-WebRequest http://localhost:8080/api/v1/session/me -UseBasicParsing -Headers @{Authorization='Bearer $token'} | Select-Object -ExpandProperty Content"
Write-Host ""
