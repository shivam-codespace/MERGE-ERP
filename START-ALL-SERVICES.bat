@echo off
REM ========================================
REM MergeERP Backend Services Startup Script
REM ========================================
REM This script starts all 16 microservices in the correct order
REM Author: Backend Team
REM Date: December 1, 2024
REM ========================================

echo.
echo ========================================
echo  MergeERP Backend Services Startup
echo ========================================
echo.

REM Check if Maven is installed
where mvn >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Maven is not installed or not in PATH
    echo Please install Maven and try again
    pause
    exit /b 1
)

REM Check if Java is installed
where java >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Java is not installed or not in PATH
    echo Please install Java 17 or higher and try again
    pause
    exit /b 1
)

echo [INFO] Maven and Java found
echo.

REM Create logs directory
if not exist "logs" mkdir logs

echo ========================================
echo  Phase 1: Starting Core Services
echo ========================================
echo.

echo [1/16] Starting Auth-Service on port 9081...
start "Auth-Service" cmd /k "cd Auth-Service && mvn spring-boot:run > ../logs/auth-service.log 2>&1"
timeout /t 15 /nobreak >nul

echo [2/16] Starting User-Service on port 3002...
start "User-Service" cmd /k "cd User-Service-API && mvn spring-boot:run > ../logs/user-service.log 2>&1"
timeout /t 15 /nobreak >nul

echo [3/16] Starting School-Service on port 3003...
start "School-Service" cmd /k "cd School-Service-API && mvn spring-boot:run > ../logs/school-service.log 2>&1"
timeout /t 15 /nobreak >nul

echo.
echo ========================================
echo  Phase 2: Starting Academic Services
echo ========================================
echo.

echo [4/16] Starting Teacher-Service on port 3004...
start "Teacher-Service" cmd /k "cd Teacher-Service-API && mvn spring-boot:run > ../logs/teacher-service.log 2>&1"
timeout /t 10 /nobreak >nul

echo [5/16] Starting Student-Service on port 3005...
start "Student-Service" cmd /k "cd Student-Service-API && mvn spring-boot:run > ../logs/student-service.log 2>&1"
timeout /t 10 /nobreak >nul

echo [6/16] Starting Parent-Service on port 3006...
start "Parent-Service" cmd /k "cd Parent-Service-API && mvn spring-boot:run > ../logs/parent-service.log 2>&1"
timeout /t 10 /nobreak >nul

echo.
echo ========================================
echo  Phase 3: Starting Operational Services
echo ========================================
echo.

echo [7/16] Starting Attendance-Service on port 3007...
start "Attendance-Service" cmd /k "cd Attendance-Service-API && mvn spring-boot:run > ../logs/attendance-service.log 2>&1"
timeout /t 10 /nobreak >nul

echo [8/16] Starting Exam-Service on port 3008...
start "Exam-Service" cmd /k "cd Exam-Service-API && mvn spring-boot:run > ../logs/exam-service.log 2>&1"
timeout /t 10 /nobreak >nul

echo [9/16] Starting Grades-Service on port 3009...
start "Grades-Service" cmd /k "cd Grades-Service-API && mvn spring-boot:run > ../logs/grades-service.log 2>&1"
timeout /t 10 /nobreak >nul

echo [10/16] Starting Fee-Service on port 3010...
start "Fee-Service" cmd /k "cd Fee-Service-API && mvn spring-boot:run > ../logs/fee-service.log 2>&1"
timeout /t 10 /nobreak >nul

echo.
echo ========================================
echo  Phase 4: Starting Support Services
echo ========================================
echo.

echo [11/16] Starting Library-Service on port 3011...
start "Library-Service" cmd /k "cd Library-Service-API && mvn spring-boot:run > ../logs/library-service.log 2>&1"
timeout /t 10 /nobreak >nul

echo [12/16] Starting Assignment-Service on port 3012...
start "Assignment-Service" cmd /k "cd Assignment-Service-API && mvn spring-boot:run > ../logs/assignment-service.log 2>&1"
timeout /t 10 /nobreak >nul

echo [13/16] Starting Utils-Service on port 3013...
start "Utils-Service" cmd /k "cd Utils-Service-API && mvn spring-boot:run > ../logs/utils-service.log 2>&1"
timeout /t 10 /nobreak >nul

echo [14/16] Starting Transport-Service on port 3014...
start "Transport-Service" cmd /k "cd Transport-Service-API && mvn spring-boot:run > ../logs/transport-service.log 2>&1"
timeout /t 10 /nobreak >nul

echo [15/16] Starting Document-Service on port 3015...
start "Document-Service" cmd /k "cd Document-Service-API && mvn spring-boot:run > ../logs/document-service.log 2>&1"
timeout /t 10 /nobreak >nul

echo [16/16] Starting Notification-Service on port 8087...
start "Notification-Service" cmd /k "cd Notification-Service-API && mvn spring-boot:run > ../logs/notification-service.log 2>&1"

echo.
echo ========================================
echo  All Services Started!
echo ========================================
echo.
echo Please wait 2-3 minutes for all services to fully initialize
echo.
echo Service URLs:
echo   Auth-Service:         http://localhost:9081/api/v1/swagger-ui.html
echo   User-Service:         http://localhost:3002/api/v1/swagger-ui.html
echo   School-Service:       http://localhost:3003/api/v1/swagger-ui.html
echo   Teacher-Service:      http://localhost:3004/api/v1/swagger-ui.html
echo   Student-Service:      http://localhost:3005/api/v1/swagger-ui.html
echo   Parent-Service:       http://localhost:3006/api/v1/swagger-ui.html
echo   Attendance-Service:   http://localhost:3007/api/v1/swagger-ui.html
echo   Exam-Service:         http://localhost:3008/api/v1/swagger-ui.html
echo   Grades-Service:       http://localhost:3009/api/v1/swagger-ui.html
echo   Fee-Service:          http://localhost:3010/api/v1/swagger-ui.html
echo   Library-Service:      http://localhost:3011/api/v1/swagger-ui.html
echo   Assignment-Service:   http://localhost:3012/api/v1/swagger-ui.html
echo   Utils-Service:        http://localhost:3013/swagger-ui.html
echo   Transport-Service:    http://localhost:3014/api/v1/swagger-ui.html
echo   Document-Service:     http://localhost:3015/api/v1/swagger-ui.html
echo   Notification-Service: http://localhost:8087/swagger-ui.html
echo.
echo Logs are available in the 'logs' directory
echo.
echo Press any key to exit...
pause >nul
