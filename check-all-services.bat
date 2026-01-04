@echo off
echo ========================================
echo   CHECKING ALL BACKEND SERVICES
echo ========================================
echo.

echo Checking PostgreSQL...
netstat -an | findstr :5432 >nul
if %errorlevel% == 0 (
    echo ✅ PostgreSQL is running on port 5432
) else (
    echo ❌ PostgreSQL is NOT running on port 5432
    echo Please start PostgreSQL first!
)
echo.

echo Checking all services...
echo.

echo [1/16] Auth-Service (9070)...
curl -s http://localhost:9070/api/v1/actuator/health >nul 2>&1
if %errorlevel% == 0 (
    echo ✅ Auth-Service is UP
) else (
    echo ❌ Auth-Service is DOWN
)

echo [2/16] User-Service (9071)...
curl -s http://localhost:9071/api/v1/actuator/health >nul 2>&1
if %errorlevel% == 0 (
    echo ✅ User-Service is UP
) else (
    echo ❌ User-Service is DOWN
)

echo [3/16] School-Service (9072)...
curl -s http://localhost:9072/api/v1/actuator/health >nul 2>&1
if %errorlevel% == 0 (
    echo ✅ School-Service is UP
) else (
    echo ❌ School-Service is DOWN
)

echo [4/16] Teacher-Service (9073)...
curl -s http://localhost:9073/api/v1/actuator/health >nul 2>&1
if %errorlevel% == 0 (
    echo ✅ Teacher-Service is UP
) else (
    echo ❌ Teacher-Service is DOWN
)

echo [5/16] Student-Service (9074)...
curl -s http://localhost:9074/api/v1/actuator/health >nul 2>&1
if %errorlevel% == 0 (
    echo ✅ Student-Service is UP
) else (
    echo ❌ Student-Service is DOWN
)

echo [6/16] Parent-Service (9075)...
curl -s http://localhost:9075/api/v1/actuator/health >nul 2>&1
if %errorlevel% == 0 (
    echo ✅ Parent-Service is UP
) else (
    echo ❌ Parent-Service is DOWN
)

echo [7/16] Attendance-Service (9076)...
curl -s http://localhost:9076/api/v1/actuator/health >nul 2>&1
if %errorlevel% == 0 (
    echo ✅ Attendance-Service is UP
) else (
    echo ❌ Attendance-Service is DOWN
)

echo [8/16] Exam-Service (9077)...
curl -s http://localhost:9077/api/v1/actuator/health >nul 2>&1
if %errorlevel% == 0 (
    echo ✅ Exam-Service is UP
) else (
    echo ❌ Exam-Service is DOWN
)

echo [9/16] Grades-Service (9078)...
curl -s http://localhost:9078/api/v1/actuator/health >nul 2>&1
if %errorlevel% == 0 (
    echo ✅ Grades-Service is UP
) else (
    echo ❌ Grades-Service is DOWN
)

echo [10/16] Fee-Service (9079)...
curl -s http://localhost:9079/api/v1/actuator/health >nul 2>&1
if %errorlevel% == 0 (
    echo ✅ Fee-Service is UP
) else (
    echo ❌ Fee-Service is DOWN
)

echo [11/16] Library-Service (9080)...
curl -s http://localhost:9080/api/v1/actuator/health >nul 2>&1
if %errorlevel% == 0 (
    echo ✅ Library-Service is UP
) else (
    echo ❌ Library-Service is DOWN
)

echo [12/16] Assignment-Service (9081)...
curl -s http://localhost:9081/api/v1/actuator/health >nul 2>&1
if %errorlevel% == 0 (
    echo ✅ Assignment-Service is UP
) else (
    echo ❌ Assignment-Service is DOWN
)

echo [13/16] Utils-Service (9082)...
curl -s http://localhost:9082/actuator/health >nul 2>&1
if %errorlevel% == 0 (
    echo ✅ Utils-Service is UP
) else (
    echo ❌ Utils-Service is DOWN
)

echo [14/16] Transport-Service (9083)...
curl -s http://localhost:9083/api/v1/actuator/health >nul 2>&1
if %errorlevel% == 0 (
    echo ✅ Transport-Service is UP
) else (
    echo ❌ Transport-Service is DOWN
)

echo [15/16] Document-Service (9084)...
curl -s http://localhost:9084/api/v1/actuator/health >nul 2>&1
if %errorlevel% == 0 (
    echo ✅ Document-Service is UP
) else (
    echo ❌ Document-Service is DOWN
)

echo [16/16] Notification-Service (9085)...
curl -s http://localhost:9085/actuator/health >nul 2>&1
if %errorlevel% == 0 (
    echo ✅ Notification-Service is UP
) else (
    echo ❌ Notification-Service is DOWN
)

echo.
echo ========================================
echo   HEALTH CHECK COMPLETE
echo ========================================
echo.
echo Swagger UI Links:
echo Auth:         http://localhost:9070/api/v1/swagger-ui.html
echo User:         http://localhost:9071/api/v1/swagger-ui.html
echo School:       http://localhost:9072/api/v1/swagger-ui.html
echo Teacher:      http://localhost:9073/api/v1/swagger-ui.html
echo Student:      http://localhost:9074/api/v1/swagger-ui.html
echo Parent:       http://localhost:9075/api/v1/swagger-ui.html
echo Attendance:   http://localhost:9076/api/v1/swagger-ui.html
echo Exam:         http://localhost:9077/api/v1/swagger-ui.html
echo Grades:       http://localhost:9078/api/v1/swagger-ui.html
echo Fee:          http://localhost:9079/api/v1/swagger-ui.html
echo Library:      http://localhost:9080/api/v1/swagger-ui.html
echo Assignment:   http://localhost:9081/api/v1/swagger-ui.html
echo Utils:        http://localhost:9082/swagger-ui.html
echo Transport:    http://localhost:9083/api/v1/swagger-ui.html
echo Document:     http://localhost:9084/api/v1/swagger-ui.html
echo Notification: http://localhost:9085/swagger-ui.html
echo.
pause
