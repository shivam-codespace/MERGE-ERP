@echo off
echo ========================================
echo MergeERP Services Health Check
echo Port Range: 9070-9089
echo ========================================
echo.

echo Checking Auth-Service (9070)...
curl -s http://localhost:9070/api/v1/actuator/health
echo.

echo Checking User-Service (9071)...
curl -s http://localhost:9071/api/v1/actuator/health
echo.

echo Checking School-Service (9072)...
curl -s http://localhost:9072/api/v1/actuator/health
echo.

echo Checking Teacher-Service (9073)...
curl -s http://localhost:9073/api/v1/actuator/health
echo.

echo Checking Student-Service (9074)...
curl -s http://localhost:9074/api/v1/actuator/health
echo.

echo Checking Parent-Service (9075)...
curl -s http://localhost:9075/api/v1/actuator/health
echo.

echo Checking Attendance-Service (9076)...
curl -s http://localhost:9076/api/v1/actuator/health
echo.

echo Checking Exam-Service (9077)...
curl -s http://localhost:9077/api/v1/actuator/health
echo.

echo Checking Grades-Service (9078)...
curl -s http://localhost:9078/api/v1/actuator/health
echo.

echo Checking Fee-Service (9079)...
curl -s http://localhost:9079/api/v1/actuator/health
echo.

echo Checking Library-Service (9080)...
curl -s http://localhost:9080/api/v1/actuator/health
echo.

echo Checking Assignment-Service (9081)...
curl -s http://localhost:9081/api/v1/actuator/health
echo.

echo Utils-Service (9082) - Skipped
echo.

echo Checking Transport-Service (9083)...
curl -s http://localhost:9083/api/v1/actuator/health
echo.

echo Checking Document-Service (9084)...
curl -s http://localhost:9084/api/v1/actuator/health
echo.

echo Checking Notification-Service (9085)...
curl -s http://localhost:9085/actuator/health
echo.

echo ========================================
echo Health Check Complete
echo ========================================
pause
