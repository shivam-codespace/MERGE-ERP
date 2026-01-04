@echo off
echo ========================================
echo   MERGE ERP - School Service API
echo ========================================
echo.
echo Starting School Service...
echo.

cd /d "%~dp0"

echo Cleaning and building project...
call mvn clean install -DskipTests

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ❌ Build failed! Please check the errors above.
    pause
    exit /b 1
)

echo.
echo ✅ Build successful!
echo.
echo Starting Spring Boot application...
echo.
echo 🚀 School Service will be available at:
echo    - API Base: http://localhost:3003/api/v1/schools
echo    - Swagger UI: http://localhost:3003/api/v1/swagger-ui.html
echo    - API Docs: http://localhost:3003/api/v1/api-docs
echo    - 🔐 JWT Authentication enabled
echo.

call mvn spring-boot:run

pause
