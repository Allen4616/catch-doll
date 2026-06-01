@echo off
setlocal
chcp 65001 >nul

set "BACKEND_URL=http://127.0.0.1:8080/api/category/tree"
set "ADMIN_URL=http://127.0.0.1:3000"
for %%I in ("%~dp0..") do set "ROOT_DIR=%%~fI"
set "MINI_DIST=%ROOT_DIR%\catch-doll-mini\dist\dev\mp-weixin"
set "MINI_APP=%MINI_DIST%\app.json"

echo Checking acceptance environment...
echo.

powershell -NoProfile -ExecutionPolicy Bypass -Command ^
  "try { $r = Invoke-WebRequest -Uri '%BACKEND_URL%' -UseBasicParsing -TimeoutSec 8; if ($r.StatusCode -eq 200) { Write-Host '[OK] Backend API %BACKEND_URL%' } else { Write-Host '[FAIL] Backend returned' $r.StatusCode; exit 1 } } catch { Write-Host '[FAIL] Backend API %BACKEND_URL%'; Write-Host $_.Exception.Message; exit 1 }"
if errorlevel 1 goto failed

powershell -NoProfile -ExecutionPolicy Bypass -Command ^
  "try { $r = Invoke-WebRequest -Uri '%ADMIN_URL%' -UseBasicParsing -TimeoutSec 8; if ($r.StatusCode -eq 200) { Write-Host '[OK] Admin UI %ADMIN_URL%' } else { Write-Host '[FAIL] Admin returned' $r.StatusCode; exit 1 } } catch { Write-Host '[FAIL] Admin UI %ADMIN_URL%'; Write-Host $_.Exception.Message; exit 1 }"
if errorlevel 1 goto failed

if exist "%MINI_APP%" (
  echo [OK] Mini app.json %MINI_APP%
) else (
  echo [FAIL] Mini app.json not found: %MINI_APP%
  goto failed
)

echo.
echo Acceptance environment is reachable.
echo Admin: http://127.0.0.1:3000
echo WeChat DevTools import: %MINI_DIST%
exit /b 0

:failed
echo.
echo Check the three startup windows:
echo - catch-doll-server: backend API and java -jar output
echo - catch-doll-admin: Vite dev server output
echo - catch-doll-mini: UniApp mp-weixin compile output
exit /b 1
