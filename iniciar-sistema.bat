@echo off
setlocal
cd /d "%~dp0"

net start MySQL57 >nul 2>&1

powershell -NoProfile -Command "if (-not (Test-NetConnection 127.0.0.1 -Port 8080 -InformationLevel Quiet -WarningAction SilentlyContinue)) { exit 1 }; exit 0" >nul 2>&1
if errorlevel 1 start "Sistema Escolar - Backend" /D "%~dp0backend" cmd /k java -jar target\sistema-escolar-backend-1.0.0.jar

powershell -NoProfile -Command "if (-not (Test-NetConnection 127.0.0.1 -Port 5173 -InformationLevel Quiet -WarningAction SilentlyContinue)) { exit 1 }; exit 0" >nul 2>&1
if errorlevel 1 start "Sistema Escolar - Frontend" /D "%~dp0frontend" cmd /k node node_modules\vite\bin\vite.js --host 0.0.0.0 --port 5173

start "" http://localhost:5173
endlocal
