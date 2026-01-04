@echo off
echo ========================================
echo Starting All MergeERP Microservices
echo Port Range: 9070-9089
echo Database: PostgreSQL
echo ========================================
echo.

echo Checking PostgreSQL connection...
pg_isready -h localhost -p 5432
if %errorlevel% neq 0 (
    echo ERROR: PostgreSQL is not running on localhost:5432
    echo Please start PostgreSQL before running services
    pause
    exit /b 1
)
echo PostgreSQL is ready!
echo.

echo ========================================
echo PHASE 1: Starting Core Services
echo ========================================

echo Starting Auth-Service on port 9070...
start "Auth-Service-9070" cmd /k "cd Auth-Service && mvn spring-boot:run"
timeout /t 15 /nobreak

echo Starting User-Service on port 9071...
start "User-Service-9071" cmd /k "cd User-Service-API && mvn spring-boot:run"
timeout /t 15 /nobreak

echo Starting School-Service on port 9072...
start "School-Service-9072" cmd /k "cd School-Service-API && mvn spring-boot:run"
timeout /t 15 /nobreak

echo ========================================
echo PHASE 2: Starting Academic Services
echo ========================================

echo Starting Teacher-Service on port 9073...
start "Teacher-Service-9073" cmd /k "cd Teacher-Service-API && mvn spring-boot:run"
timeout /t 10 /nobreak

echo Starting Student-Service on port 9074...
start "Student-Service-9074" cmd /k "cd Student-Service-API && mvn spring-boot:run"
timeout /t 10 /nobreak

echo Starting Parent-Service on port 9075...
start "Parent-Service-9075" cmd /k "cd Parent-Service-API && mvn spring-boot:run"
timeout /t 10 /nobreak

echo ========================================
echo PHASE 3: Starting Operational Services
echo ========================================

echo Starting Attendance-Service on port 9076...
start "Attendance-Service-9076" cmd /k "cd Attendance-Service-API && mvn spring-boot:run"
timeout /t 10 /nobreak

echo Starting Exam-Service on port 9077...
start "Exam-Service-9077" cmd /k "cd Exam-Service-API && mvn spring-boot:run"
timeout /t 10 /nobreak

echo Starting Grades-Service on port 9078...
start "Grades-Service-9078" cmd /k "cd Grades-Service-API && mvn spring-boot:run"
timeout /t 10 /nobreak

echo Starting Fee-Service on port 9079...
start "Fee-Service-9079" cmd /k "cd Fee-Service-API && mvn spring-boot:run"
timeout /t 10 /nobreak

echo ========================================
echo PHASE 4: Starting Support Services
echo ========================================

echo Starting Library-Service on port 9080...
start "Library-Service-9080" cmd /k "cd Library-Service-API && mvn spring-boot:run"
timeout /t 10 /nobreak

echo Starting Assignment-Service on port 9081...
start "Assignment-Service-9081" cmd /k "cd Assignment-Service-API && mvn spring-boot:run"
timeout /t 10 /nobreak

echo NOTE: Utils-Service (9082) is skipped as per configuration
timeout /t 2 /nobreak

echo Starting Transport-Service on port 9083...
start "Transport-Service-9083" cmd /k "cd Transport-Service-API && mvn spring-boot:run"
timeout /t 10 /nobreak

echo Starting Document-Service on port 9084...
start "Document-Service-9084" cmd /k "cd Document-Service-API && mvn spring-boot:run"
timeout /t 10 /nobreak

echo Starting Notification-Service on port 9085...
start "Notification-Service-9085" cmd /k "cd Notification-Service-API && mvn spring-boot:run"
timeout /t 10 /nobreak

echo.
echo ========================================
echo All services are starting!
echo ========================================
echo.
echo Services will be available at:
echo - Auth-Service:         http://localhost:9070/api/v1
echo - User-Service:         http://localhost:9071/api/v1
echo - School-Service:       http://localhost:9072/api/v1
echo - Teacher-Service:      http://localhost:9073/api/v1
echo - Student-Service:      http://localhost:9074/api/v1
echo - Parent-Service:       http://localhost:9075/api/v1
echo - Attendance-Service:   http://localhost:9076/api/v1
echo - Exam-Service:         http://localhost:9077/api/v1
echo - Grades-Service:       http://localhost:9078/api/v1
echo - Fee-Service:          http://localhost:9079/api/v1
echo - Library-Service:      http://localhost:9080/api/v1
echo - Assignment-Service:   http://localhost:9081/api/v1
echo - Transport-Service:    http://localhost:9083/api/v1
echo - Document-Service:     http://localhost:9084/api/v1
echo - Notification-Service: http://localhost:9085
echo.
echo Wait 2-3 minutes for all services to fully start
echo Then check health: curl http://localhost:9070/api/v1/actuator/health
echo.
pause
