@echo off
chcp 65001 >nul
cd /d "%~dp0"
if not exist "target\buckshot.jar" (
    powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0build.ps1"
    if errorlevel 1 (
        pause
        exit /b 1
    )
)
setlocal
set "JAVA_EXE=java"
if defined JAVA_HOME set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
"%JAVA_EXE%" -jar "target\buckshot.jar"
if errorlevel 1 (
    pause
    exit /b 1
)
