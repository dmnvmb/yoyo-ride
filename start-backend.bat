@echo off
setlocal
title netcar backend - port 8899
echo ============================================
echo   netcar backend starting
echo   needs JDK 8+ (JDK 21 ok) + target\netcar.jar
echo ============================================
cd /d "%~dp0backend"
where java >nul 2>nul
if errorlevel 1 (
  echo [ERROR] java not found. Install JDK 1.8 and add it to PATH.
  pause
  exit /b 1
)
if not exist target\netcar.jar (
  echo [1/2] jar not found, building with Maven ...
  where mvn >nul 2>nul
  if errorlevel 1 (
    echo [ERROR] mvn not found. Install Maven and add it to PATH.
    pause
    exit /b 1
  )
  call mvn clean package -Dmaven.test.skip=true
  if errorlevel 1 (
    echo [ERROR] build failed. Check Maven / JDK / network.
    pause
    exit /b 1
  )
)
echo [2/2] starting on http://localhost:8899 ...
rem force the port so an env var like SERVER_PORT cannot hijack it
java -jar target\netcar.jar --server.port=8899
echo.
echo [backend stopped]
pause
