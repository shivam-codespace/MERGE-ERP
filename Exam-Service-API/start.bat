@echo off
echo ========================================
echo   MERGE ERP - Exam Service API
echo ========================================
echo.
echo Starting Exam Service...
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
echo 🚀 Exam Service will be available at:
echo    - API Base: http://localhost:3007/api/v1
echo    - Swagger UI: http://localhost:3007/api/v1/swagger-ui.html
echo    - API Docs: http://localhost:3007/api/v1/api-docs
echo    - 🔐 JWT Authentication enabled
echo.

call mvn spring-boot:run

pause
