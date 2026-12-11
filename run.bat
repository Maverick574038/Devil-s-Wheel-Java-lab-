@echo off
chcp 65001 >nul
cd /d "%~dp0"
if not exist "demon-roulette.jar" (
    echo Please run build.bat first.
    pause
    exit /b 1
)
if defined JAVA_HOME (
    start "" "%JAVA_HOME%\bin\javaw.exe" -jar "demon-roulette.jar"
) else (
    start "" javaw -jar "demon-roulette.jar"
)