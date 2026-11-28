@echo off
rem Builds CityScope, runs the tests, then starts the app on http://localhost:8080
rem Output is also saved to build-log.txt and run-log.txt in this folder.
cd /d "%~dp0"
echo ===== Building CityScope (first run can take a few minutes) =====
powershell -NoProfile -ExecutionPolicy Bypass -Command "& .\mvnw.cmd clean package 2>&1 | Tee-Object -FilePath build-log.txt; exit $LASTEXITCODE"
if errorlevel 1 (
  echo.
  echo ===== BUILD FAILED - see build-log.txt =====
  pause
  exit /b 1
)
echo.
echo ===== Build OK. Starting the app - open http://localhost:8080 =====
echo ===== Close this window to stop the app =====
powershell -NoProfile -ExecutionPolicy Bypass -Command "& .\mvnw.cmd spring-boot:run '-Dspring-boot.run.profiles=local' 2>&1 | Tee-Object -FilePath run-log.txt"
pause
