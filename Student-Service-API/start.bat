@echo off
echo ========================================
echo   MERGE ERP - Student Service API
echo ========================================
echo.
echo Starting Student Service...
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
echo 🚀 Student Service will be available at:
echo    - API Base: http://localhost:3004/api/v1/students
echo    - Swagger UI: http://localhost:3004/api/v1/swagger-ui.html
echo    - API Docs: http://localhost:3004/api/v1/api-docs
echo.

call mvn spring-boot:run

pause
