@echo off
setlocal
chcp 65001 >nul

for %%I in ("%~dp0..") do set "ROOT_DIR=%%~fI"
set "ADMIN_DIR=%ROOT_DIR%\catch-doll-admin"
set "NPM_CMD=D:\note js\npm.cmd"

if not exist "%NPM_CMD%" (
  echo npm.cmd not found: %NPM_CMD%
  exit /b 1
)

cd /d "%ADMIN_DIR%"
echo Starting admin UI on http://127.0.0.1:3000 ...
"%NPM_CMD%" run dev -- --host 127.0.0.1
