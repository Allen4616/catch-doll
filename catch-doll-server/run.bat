@echo off
setlocal
chcp 65001 >nul

set SERVER_DIR=%~dp0
set JAVA_HOME=C:\Program Files\Java\jdk-25.0.2
set MAVEN_HOME=%USERPROFILE%\.m2\apache-maven-3.9.6

if exist "%JAVA_HOME%\bin\java.exe" set PATH=%JAVA_HOME%\bin;%PATH%
if exist "%MAVEN_HOME%\bin\mvn.cmd" set PATH=%MAVEN_HOME%\bin;%PATH%

cd /d "%SERVER_DIR%"

if exist "%MAVEN_HOME%\bin\mvn.cmd" (
  echo 使用 Maven 启动后端...
  "%MAVEN_HOME%\bin\mvn.cmd" spring-boot:run
) else (
  echo 未找到 Maven，尝试直接运行已构建 JAR...
  "%JAVA_HOME%\bin\java.exe" -jar "%SERVER_DIR%target\catch-doll-server-1.0.0.jar"
)
