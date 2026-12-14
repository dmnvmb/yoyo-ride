@echo off
setlocal enabledelayedexpansion
title netcar launcher (self-healing)
cd /d "%~dp0"

set "MYSQLBIN=D:\MYSQL\mysql-8.0.34-winx64\bin"
set "DATADIR=D:\MYSQL\mysql-8.0.34-winx64\data"
set "SQLMODE=STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION"

echo ============================================
echo   netcar one-click launcher
echo   backend  : http://localhost:8899
echo   frontend : http://localhost:5173
echo ============================================
echo.

rem ============ 1. MySQL ============
call :portcheck 3306
if "!LISTEN!"=="1" (
  echo [1/4] MySQL already running on 3306, skipped
) else (
  echo [1/4] starting MySQL ...
  if not exist "%MYSQLBIN%\mysqld.exe" (
    echo [ERROR] mysqld.exe not found at %MYSQLBIN%
    echo         edit MYSQLBIN at the top of this file
    pause
    exit /b 1
  )
  start "MySQL :3306" /MIN "%MYSQLBIN%\mysqld.exe" --console --datadir="%DATADIR%"
  call :waitport 3306 40
  if "!LISTEN!"=="0" (
    echo [ERROR] MySQL did not come up in 40s.
    echo         check the [MySQL :3306] window for the reason
    pause
    exit /b 1
  )
  echo       MySQL is up
)

rem ============ 2. sql_mode ============
rem ONLY_FULL_GROUP_BY breaks the driver-list query, and it resets on every
rem MySQL restart, so it has to be re-applied here each time.
echo [2/4] applying sql_mode ^(drop ONLY_FULL_GROUP_BY^) ...
if exist "%MYSQLBIN%\mysql.exe" (
  "%MYSQLBIN%\mysql.exe" -uroot -p1234 -e "SET GLOBAL sql_mode='%SQLMODE%';" >nul 2>nul
  if errorlevel 1 (
    echo [WARN] could not set sql_mode. The driver page may return 500.
  ) else (
    echo       sql_mode ok
  )
) else (
  echo [WARN] mysql.exe not found, skipped sql_mode fix
)

rem ============ 3. backend ============
call :portcheck 8899
if "!LISTEN!"=="1" (
  echo [3/4] backend already running on 8899, skipped
) else (
  echo [3/4] starting backend, waiting for it to answer on 8899 ...
  start "netcar backend :8899" cmd /k start-backend.bat
  call :waitport 8899 90
  if "!LISTEN!"=="0" (
    echo [ERROR] backend did not open 8899 in 90s.
    echo         check the [netcar backend :8899] window
    pause
    exit /b 1
  )
  echo       backend is up
)

rem ============ 4. frontend ============
call :portcheck 5173
if "!LISTEN!"=="1" (
  echo [4/4] frontend already running on 5173, skipped
) else (
  echo [4/4] starting frontend ...
  start "netcar frontend :5173" cmd /k start-frontend.bat
  call :waitport 5173 90
  if "!LISTEN!"=="0" (
    echo [ERROR] frontend did not open 5173 in 90s.
    echo         check the [netcar frontend :5173] window
    pause
    exit /b 1
  )
  echo       frontend is up
)

echo.
echo --------------------------------------------
echo   all services ready, opening browser
echo   keep the 3 service windows open
echo   test accounts (password 123456):
echo     passenger 13800000001
echo     driver    13700000001
echo     admin     admin
echo --------------------------------------------
start "" http://localhost:5173
ping -n 4 127.0.0.1 >nul
exit /b 0

rem ============ helpers ============
:portcheck
set "LISTEN=0"
for /f "delims=" %%L in ('netstat -an ^| findstr /C:":%1 " ^| findstr /C:"LISTENING"') do set "LISTEN=1"
goto :eof

:waitport
set /a _n=0
:waitloop
call :portcheck %1
if "!LISTEN!"=="1" goto :eof
set /a _n+=1
if !_n! GEQ %2 goto :eof
ping -n 2 127.0.0.1 >nul
goto waitloop
