@echo off
setlocal
chcp 65001 >nul

for %%I in ("%~dp0..") do set "ROOT_DIR=%%~fI"
set "SERVER_SCRIPT=%ROOT_DIR%\scripts\start-server-dev.bat"
set "ADMIN_SCRIPT=%ROOT_DIR%\scripts\start-admin-dev.bat"
set "MINI_SCRIPT=%ROOT_DIR%\scripts\start-mini-dev.bat"
set "MINI_DIST=%ROOT_DIR%\catch-doll-mini\dist\dev\mp-weixin"

echo Starting catch-doll acceptance environment...
echo.
echo Backend: http://127.0.0.1:8080
echo Admin:   http://127.0.0.1:3000
echo Mini:    %MINI_DIST%
echo.

if not exist "%SERVER_SCRIPT%" (
  echo Missing script: %SERVER_SCRIPT%
  exit /b 1
)
if not exist "%ADMIN_SCRIPT%" (
  echo Missing script: %ADMIN_SCRIPT%
  exit /b 1
)
if not exist "%MINI_SCRIPT%" (
  echo Missing script: %MINI_SCRIPT%
  exit /b 1
)

start "catch-doll-server" /min /D "%ROOT_DIR%" cmd /k call "%SERVER_SCRIPT%"
start "catch-doll-admin" /min /D "%ROOT_DIR%" cmd /k call "%ADMIN_SCRIPT%"
start "catch-doll-mini" /min /D "%ROOT_DIR%" cmd /k call "%MINI_SCRIPT%"

echo Started three windows. Wait for:
echo - Backend: Tomcat started on port 8080
echo - Admin: Local: http://127.0.0.1:3000/
echo - Mini: compile success
echo.
echo Then run:
echo scripts\check-acceptance.bat
