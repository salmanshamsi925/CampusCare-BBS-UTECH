@echo off
setlocal
cd /d "%~dp0"

set "JAVA_CMD=javaw"

if exist ".\.tools\jdk-17\bin\javaw.exe" (
    set "JAVA_CMD=.\.tools\jdk-17\bin\javaw.exe"
)

set "CP=CampusCare.jar;bin;lib\flatlaf-3.4.jar;lib\sqlite-jdbc-3.45.1.0.jar;lib\slf4j-api-1.7.36.jar;lib\slf4j-nop-1.7.36.jar"

start "" "%JAVA_CMD%" -cp "%CP%" com.campuscare.Main %*

if errorlevel 1 (
    echo [ERROR] Failed to start CampusCare.
    pause
)
