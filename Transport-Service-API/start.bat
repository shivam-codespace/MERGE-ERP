@echo off
echo ========================================
echo   MERGE ERP - Transport Service API
echo ========================================
echo.
echo Starting Transport Service...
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
echo 🚀 Transport Service will be available at:
echo    - API Base: http://localhost:9083/api/v1/transport
echo    - Swagger UI: http://localhost:9083/api/v1/swagger-ui.html
echo    - API Docs: http://localhost:9083/api/v1/api-docs
echo    - 🔐 JWT Authentication enabled
echo.
echo 📊 Features:
echo    - Vehicle Management
echo    - Route Planning
echo    - Student Transport Assignment
echo    - Pick-up/Drop Point Management
echo.

call mvn spring-boot:run

pause
