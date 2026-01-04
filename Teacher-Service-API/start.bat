@echo off
echo ========================================
echo   MERGE ERP - Teacher Service API
echo ========================================
echo.
echo Starting Teacher Service...
echo.

cd /d "%~dp0"

REM Set JAVA_HOME to Java 17
set JAVA_HOME=C:\Program Files\Java\jdk-17
set PATH=%JAVA_HOME%\bin;%PATH%

echo Using Java 17...
java -version
echo.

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
echo 🚀 Teacher Service will be available at:
echo    - API Base: http://localhost:3005/api/v1/teachers
echo    - Swagger UI: http://localhost:3005/api/v1/swagger-ui.html
echo    - API Docs: http://localhost:3005/api/v1/api-docs
echo    - 🔐 JWT Authentication enabled
echo.

call mvn spring-boot:run

pause
