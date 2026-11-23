@echo off
setlocal enabledelayedexpansion

echo ========================================================
echo   CampusCare - Building Smart University System
echo   BBS-UTECH Complaint Resolution System
echo ========================================================

set "JAVA_CMD=java"
set "JAVAC_CMD=javac"
set "JAR_CMD=jar"

if exist ".\.tools\jdk-17\bin\javac.exe" (
    set "JAVAC_CMD=.\.tools\jdk-17\bin\javac.exe"
    set "JAVA_CMD=.\.tools\jdk-17\bin\java.exe"
    set "JAR_CMD=.\.tools\jdk-17\bin\jar.exe"
)

if not exist "bin" mkdir "bin"

set "CP=lib\flatlaf-3.4.jar;lib\sqlite-jdbc-3.45.1.0.jar;lib\slf4j-api-1.7.36.jar;lib\slf4j-nop-1.7.36.jar"

echo [1/3] Compiling Java source files...
dir /s /b src\main\java\*.java > sources.txt
"%JAVAC_CMD%" -encoding UTF-8 -cp "%CP%" -d "bin" @sources.txt
if errorlevel 1 (
    echo [ERROR] Compilation failed!
    del sources.txt 2>nul
    pause
    exit /b 1
)
del sources.txt 2>nul
echo [OK] Compilation successful!

echo [2/3] Packaging CampusCare.jar...
"%JAR_CMD%" --create --file "CampusCare.jar" --main-class "com.campuscare.Main" -C "bin" .
echo [OK] Created CampusCare.jar

echo [3/3] Build finished successfully!
echo You can now launch the app with: run.bat
echo ========================================================
pause
