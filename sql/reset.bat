@echo off
setlocal
rem ============================================================
rem  Rebuild the netcar database (10 tables + demo data).
rem  Usage:  reset.bat [password]
rem          set MYSQL_PW=xxx  before running to pass the password
rem ============================================================

rem ---- locate mysql.exe (portable install first, then standard paths) ----
set "MYSQL="
if exist "D:\MYSQL\mysql-8.0.34-winx64\bin\mysql.exe" set "MYSQL=D:\MYSQL\mysql-8.0.34-winx64\bin\mysql.exe"
if not exist "%MYSQL%" if exist "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" set "MYSQL=C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
if not exist "%MYSQL%" if exist "C:\Program Files (x86)\MySQL\MySQL Server 5.5\bin\mysql.exe" set "MYSQL=C:\Program Files (x86)\MySQL\MySQL Server 5.5\bin\mysql.exe"
if not exist "%MYSQL%" set "MYSQL=mysql"

rem ---- password: arg > env > default of this machine ----
set "PW=%MYSQL_PW%"
if not "%~1"=="" set "PW=%~1"
if not defined PW set "PW=1234"

set "OPTS=-uroot --default-character-set=utf8mb4"
if not "%PW%"=="" set "OPTS=%OPTS% -p%PW%"

echo [mysql] %MYSQL%
echo [import] rebuilding database netcar ...
for %%f in (netcar.sql seed_data.sql extra_orders.sql tidy_demo.sql tidy2.sql) do (
  echo   - %%f
  "%MYSQL%" %OPTS% < "%~dp0%%f"
  if errorlevel 1 goto fail
)
echo.
echo [OK] Database netcar rebuilt: 10 tables + demo data.
pause
exit /b 0

:fail
echo.
echo [FAIL] Import error. Check password / MySQL service / root privileges.
echo        Try:  reset.bat YOUR_PASSWORD
pause
exit /b 1
