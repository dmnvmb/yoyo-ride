@echo off
setlocal
title netcar launcher
cd /d "%~dp0"

echo ============================================
echo   netcar one-click launcher
echo   backend  : http://localhost:8899
echo   frontend : http://localhost:5173
echo ============================================
echo.

netstat -an | findstr /C:":8899" | findstr /C:"LISTENING" >nul
if errorlevel 1 (
  echo [1/3] starting backend ...
  start "netcar backend :8899" /D "%~dp0" cmd /k start-backend.bat
  ping -n 9 127.0.0.1 >nul
) else (
  echo [1/3] backend already running on 8899, skipped
)

netstat -an | findstr /C:":5173" | findstr /C:"LISTENING" >nul
if errorlevel 1 (
  echo [2/3] starting frontend ...
  start "netcar frontend :5173" /D "%~dp0" cmd /k start-frontend.bat
  ping -n 9 127.0.0.1 >nul
) else (
  echo [2/3] frontend already running on 5173, skipped
)

echo [3/3] opening browser ...
start "" http://localhost:5173

echo.
echo Done. Keep the service windows open while you demo.
echo If the page shows a network error, wait until the backend window
echo prints "Started NetcarApplication", then refresh the browser.
echo.
ping -n 5 127.0.0.1 >nul
exit /b 0
