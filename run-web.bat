@echo off
setlocal
cd /d "%~dp0"

set "JAVA_CMD=java"
if exist ".\.tools\jdk-17\bin\java.exe" (
    set "JAVA_CMD=.\.tools\jdk-17\bin\java.exe"
)

set "CP=CampusCare.jar;bin;lib\*"

echo ========================================================
echo   CampusCare (BBS-UTECH) Web Server
echo   Opening on: http://localhost:8080
echo   To view on Mobile, open: http://192.168.100.158:8080
echo ========================================================

"%JAVA_CMD%" -cp "%CP%" com.campuscare.web.WebServer
pause
