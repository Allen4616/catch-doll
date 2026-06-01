@echo off
setlocal
chcp 65001 >nul

for %%I in ("%~dp0..") do set "ROOT_DIR=%%~fI"
set "MINI_DIR=%ROOT_DIR%\catch-doll-mini"
set "NPM_CMD=D:\note js\npm.cmd"

if not exist "%NPM_CMD%" (
  echo npm.cmd not found: %NPM_CMD%
  exit /b 1
)

cd /d "%MINI_DIR%"
echo Building mini-program dev output for WeChat DevTools ...
echo Import directory after compile: %MINI_DIR%\dist\dev\mp-weixin
"%NPM_CMD%" run dev:mp-weixin
