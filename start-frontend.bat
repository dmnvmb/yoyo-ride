@echo off
setlocal
title netcar frontend - port 5173
echo ============================================
echo   netcar frontend starting
echo   open http://localhost:5173 after ready
echo ============================================

rem ---- pick a Node runtime >= 18 (Vite 5 requirement) ----
set "NODEDIR="
if exist "%~dp0node-runtime\node.exe" set "NODEDIR=%~dp0node-runtime"
if not defined NODEDIR if exist "%USERPROFILE%\nodejs-22\node.exe" set "NODEDIR=%USERPROFILE%\nodejs-22"
if not defined NODEDIR if exist "C:\nodejs-22\node.exe" set "NODEDIR=C:\nodejs-22"
if defined NODEDIR set "PATH=%NODEDIR%;%PATH%"

where node >nul 2>nul
if errorlevel 1 goto nonode

for /f "tokens=1 delims=v." %%v in ('node -v') do set "MAJOR=%%v"
if not defined MAJOR goto nonode
if %MAJOR% LSS 18 goto oldnode

echo [node]
node -v

cd /d "%~dp0frontend"
where npm >nul 2>nul
if errorlevel 1 goto nonpm

rem node_modules may exist but be incomplete (interrupted install), so check vite itself
if not exist "node_modules\.bin\vite.cmd" goto install
if not exist "node_modules\vite\package.json" goto install
goto rundev

:install
echo [1/2] installing dependencies, this may take a few minutes ...
call npm install --registry=https://registry.npmmirror.com --no-audit --no-fund
if errorlevel 1 (
  echo [ERROR] npm install failed. Check network or Node.js version.
  pause
  exit /b 1
)
if not exist "node_modules\.bin\vite.cmd" (
  echo [ERROR] vite still missing after install. Delete the node_modules
  echo         folder and run this file again.
  pause
  exit /b 1
)

:rundev
echo [2/2] starting dev server ...
call npm run dev
echo.
echo [frontend stopped]
pause
exit /b 0

:nonode
echo [ERROR] Node.js not found.
echo         Install Node.js 18 or newer from https://nodejs.org
echo         or unzip a portable Node into %USERPROFILE%\nodejs-22
pause
exit /b 1

:oldnode
echo [ERROR] Node.js is too old:
node -v
echo         Vite 5 requires Node 18 or newer.
echo         Install Node.js 18+ from https://nodejs.org
echo         or unzip a portable Node into %USERPROFILE%\nodejs-22
pause
exit /b 1

:nonpm
echo [ERROR] npm not found in the selected Node runtime.
pause
exit /b 1
