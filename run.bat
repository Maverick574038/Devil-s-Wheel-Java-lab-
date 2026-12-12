@echo off
setlocal
cd /d "%~dp0"
set "GAME=target\demon-roulette-records.jar"
if not exist "%GAME%" (
    powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0build.ps1"
    if errorlevel 1 (
        pause
        exit /b 1
    )
)
if defined JAVA_HOME (
    start "" "%JAVA_HOME%\bin\javaw.exe" -jar "%GAME%"
) else (
    start "" javaw -jar "%GAME%"
)
