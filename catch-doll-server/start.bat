@echo off
chcp 65001 >nul
echo ========================================
echo 抓娃娃商城后端启动脚本
echo ========================================

set JAVA_HOME=C:\Program Files\Java\jdk-25.0.2
set MAVEN_HOME=C:\Users\ALLEN\.m2\apache-maven-3.9.6
set PATH=%JAVA_HOME%\bin;%MAVEN_HOME%\bin;%PATH%

cd /d D:\ssy_project\catch-doll\catch-doll-server

echo.
echo 检查Java版本...
java -version

echo.
echo 检查Maven版本...
mvn -version

echo.
echo 启动后端服务...
mvn spring-boot:run