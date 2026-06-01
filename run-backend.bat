@echo off
setlocal
chcp 65001 >nul

set "ROOT_DIR=%~dp0"
set "SERVER_DIR=%ROOT_DIR%catch-doll-server"
set "JAR_FILE=%SERVER_DIR%\target\catch-doll-server-1.0.0.jar"

if not exist "%JAR_FILE%" (
  echo Backend jar not found: %JAR_FILE%
  echo Build it first: cd catch-doll-server && mvn -DskipTests package
  exit /b 1
)

set "SPRING_PROFILES_ACTIVE=dev"
cd /d "%SERVER_DIR%"

echo Starting backend API on http://127.0.0.1:8080 ...
java -jar "%JAR_FILE%"
