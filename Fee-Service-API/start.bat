@echo off
echo ========================================
echo   MERGE ERP - Fee Service API
echo ========================================
echo.
echo Starting Fee Service...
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
echo 🚀 Fee Service will be available at:
echo    - API Base: http://localhost:9079/api/v1/fees
echo    - Swagger UI: http://localhost:9079/api/v1/swagger-ui.html
echo    - API Docs: http://localhost:9079/api/v1/v3/api-docs
echo    - 🔐 JWT Authentication enabled
echo.
echo 📊 Features:
echo    - Fee Structure Management
echo    - Invoice Generation
echo    - Payment Processing
echo    - Student Fee Dashboard
echo    - School Fee Dashboard
echo    - Partial Payment Support
echo    - Multiple Payment Modes
echo.

call mvn spring-boot:run

pause
