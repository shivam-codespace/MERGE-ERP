# ✅ PostgreSQL and Port Configuration Complete

## Summary

All 16 microservices have been successfully configured to:
1. Use **PostgreSQL** instead of MySQL
2. Use ports in the **9070-9089** range
3. Use dedicated databases with naming convention: `merge_erp_[service_name]`
4. Have updated Feign client URLs to match the new port range

## Port Allocation (9070-9089)

| Service | Port | Database | Status |
|---------|------|----------|--------|
| Auth-Service | 9070 | merge_erp_auth | ✅ Updated |
| User-Service | 9071 | merge_erp_user | ✅ Updated |
| School-Service | 9072 | merge_erp_school | ✅ Updated |
| Teacher-Service | 9073 | merge_erp_teacher | ✅ Updated |
| Student-Service | 9074 | merge_erp_student | ✅ Updated |
| Parent-Service | 9075 | merge_erp_parent | ✅ Updated |
| Attendance-Service | 9076 | merge_erp_attendance | ✅ Updated |
| Exam-Service | 9077 | merge_erp_exam | ✅ Updated |
| Grades-Service | 9078 | merge_erp_grades | ✅ Updated |
| Fee-Service | 9079 | merge_erp_fee | ✅ Updated |
| Library-Service | 9080 | merge_erp_library | ✅ Updated |
| Assignment-Service | 9081 | merge_erp_assignment | ✅ Updated |
| Utils-Service | 9082 | merge_erp_utils | ⏭️ Skipped (per user request) |
| Transport-Service | 9083 | merge_erp_transport | ✅ Updated |
| Document-Service | 9084 | merge_erp_document | ✅ Updated |
| Notification-Service | 9085 | merge_erp_notification | ✅ Updated |

## Changes Made

### 1. Port Updates
- **Auth-Service**: 9081 → 9070
- **Assignment-Service**: 8088/3012 → 9081
- **Library-Service**: 9075 → 9080
- **Parent-Service**: 9077 → 9075
- **Grades-Service**: 8085 → 9078
- **Transport-Service**: 8089 → 9083
- All other services already had correct ports

### 2. Database Configuration
All services now use:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/merge_erp_[service_name]
spring.datasource.username=postgres
spring.datasource.password=0000
spring.datasource.driver-class-name=org.postgresql.Driver
```

### 3. Feign Client URLs Updated
All inter-service communication URLs updated to use the new port range:
- Auth-Service: http://localhost:9070/api/v1
- User-Service: http://localhost:9071/api/v1
- School-Service: http://localhost:9072/api/v1
- Teacher-Service: http://localhost:9073/api/v1
- Student-Service: http://localhost:9074/api/v1
- Parent-Service: http://localhost:9075/api/v1
- Attendance-Service: http://localhost:9076/api/v1
- Exam-Service: http://localhost:9077/api/v1
- Grades-Service: http://localhost:9078/api/v1
- Fee-Service: http://localhost:9079/api/v1
- Library-Service: http://localhost:9080/api/v1
- Assignment-Service: http://localhost:9081/api/v1
- Utils-Service: http://localhost:9082/api/v1
- Transport-Service: http://localhost:9083/api/v1
- Document-Service: http://localhost:9084/api/v1
- Notification-Service: http://localhost:9085

## Next Steps

### 1. Create PostgreSQL Databases
Run the SQL script to create all databases:
```bash
psql -U postgres -f Backend/CREATE-POSTGRESQL-DATABASES.sql
```

Or manually in psql:
```sql
CREATE DATABASE merge_erp_auth;
CREATE DATABASE merge_erp_user;
CREATE DATABASE merge_erp_school;
CREATE DATABASE merge_erp_teacher;
CREATE DATABASE merge_erp_student;
CREATE DATABASE merge_erp_parent;
CREATE DATABASE merge_erp_attendance;
CREATE DATABASE merge_erp_exam;
CREATE DATABASE merge_erp_grades;
CREATE DATABASE merge_erp_fee;
CREATE DATABASE merge_erp_library;
CREATE DATABASE merge_erp_assignment;
CREATE DATABASE merge_erp_utils;
CREATE DATABASE merge_erp_transport;
CREATE DATABASE merge_erp_document;
CREATE DATABASE merge_erp_notification;
```

### 2. Update PostgreSQL Password
If your PostgreSQL password is different from "0000", update it in each service's configuration file or set the environment variable:
```bash
export DB_PWD=your_password
```

### 3. Start Services
Start services in order (see PORT-ALLOCATION.md for detailed startup sequence):

**Phase 1: Core Services**
```bash
cd Backend/Auth-Service && mvn spring-boot:run
cd Backend/User-Service-API && mvn spring-boot:run
cd Backend/School-Service-API && mvn spring-boot:run
```

**Phase 2: Academic Services**
```bash
cd Backend/Teacher-Service-API && mvn spring-boot:run
cd Backend/Student-Service-API && mvn spring-boot:run
cd Backend/Parent-Service-API && mvn spring-boot:run
```

**Phase 3: Operational Services**
```bash
cd Backend/Attendance-Service-API && mvn spring-boot:run
cd Backend/Exam-Service-API && mvn spring-boot:run
cd Backend/Grades-Service-API && mvn spring-boot:run
cd Backend/Fee-Service-API && mvn spring-boot:run
```

**Phase 4: Support Services**
```bash
cd Backend/Library-Service-API && mvn spring-boot:run
cd Backend/Assignment-Service-API && mvn spring-boot:run
cd Backend/Transport-Service-API && mvn spring-boot:run
cd Backend/Document-Service-API && mvn spring-boot:run
cd Backend/Notification-Service-API && mvn spring-boot:run
```

### 4. Verify Services
Check health endpoints:
```bash
curl http://localhost:9070/api/v1/actuator/health  # Auth
curl http://localhost:9071/api/v1/actuator/health  # User
curl http://localhost:9072/api/v1/actuator/health  # School
curl http://localhost:9073/api/v1/actuator/health  # Teacher
curl http://localhost:9074/api/v1/actuator/health  # Student
curl http://localhost:9075/api/v1/actuator/health  # Parent
curl http://localhost:9076/api/v1/actuator/health  # Attendance
curl http://localhost:9077/api/v1/actuator/health  # Exam
curl http://localhost:9078/api/v1/actuator/health  # Grades
curl http://localhost:9079/api/v1/actuator/health  # Fee
curl http://localhost:9080/api/v1/actuator/health  # Library
curl http://localhost:9081/api/v1/actuator/health  # Assignment
curl http://localhost:9083/api/v1/actuator/health  # Transport
curl http://localhost:9084/api/v1/actuator/health  # Document
curl http://localhost:9085/actuator/health          # Notification
```

### 5. Access Swagger UI
All services have Swagger UI available:
- Auth: http://localhost:9070/api/v1/swagger-ui.html
- User: http://localhost:9071/api/v1/swagger-ui.html
- School: http://localhost:9072/api/v1/swagger-ui.html
- Teacher: http://localhost:9073/api/v1/swagger-ui.html
- Student: http://localhost:9074/api/v1/swagger-ui.html
- Parent: http://localhost:9075/api/v1/swagger-ui.html
- Attendance: http://localhost:9076/api/v1/swagger-ui.html
- Exam: http://localhost:9077/api/v1/swagger-ui.html
- Grades: http://localhost:9078/api/v1/swagger-ui.html
- Fee: http://localhost:9079/api/v1/swagger-ui.html
- Library: http://localhost:9080/api/v1/swagger-ui.html
- Assignment: http://localhost:9081/api/v1/swagger-ui.html
- Transport: http://localhost:9083/api/v1/swagger-ui.html
- Document: http://localhost:9084/api/v1/swagger-ui.html
- Notification: http://localhost:9085/swagger-ui.html

## Configuration Files Updated

### application.properties files:
- Backend/Auth-Service/src/main/resources/application.properties
- Backend/User-Service-API/src/main/resources/application.properties
- Backend/School-Service-API/src/main/resources/application.properties
- Backend/Teacher-Service-API/src/main/resources/application.properties
- Backend/Student-Service-API/src/main/resources/application.properties
- Backend/Parent-Service-API/src/main/resources/application.properties
- Backend/Attendance-Service-API/src/main/resources/application.properties
- Backend/Exam-Service-API/src/main/resources/application.properties
- Backend/Grades-Service-API/src/main/resources/application.properties
- Backend/Fee-Service-API/src/main/resources/application.properties
- Backend/Library-Service-API/src/main/resources/application.properties
- Backend/Assignment-Service-API/src/main/resources/application.properties
- Backend/Transport-Service-API/src/main/resources/application.properties
- Backend/Document-Service-API/src/main/resources/application.properties

### application.yml files:
- Backend/Assignment-Service-API/src/main/resources/application.yml
- Backend/Document-Service-API/src/main/resources/application.yml
- Backend/Library-Service-API/src/main/resources/application.yml
- Backend/Notification-Service-API/src/main/resources/application.yml
- Backend/Transport-Service-API/src/main/resources/application.yml

## Important Notes

1. **Utils-Service** was NOT modified as per your request
2. All services use context path `/api/v1` except Notification-Service
3. PostgreSQL must be running on localhost:5432
4. Default credentials: username=postgres, password=0000
5. All services use Hibernate DDL auto-update mode
6. JWT secret is consistent across all services

## Troubleshooting

### If a service fails to start:
1. Check PostgreSQL is running: `pg_isready`
2. Verify database exists: `psql -U postgres -l | grep merge_erp`
3. Check port is not in use: `netstat -ano | findstr :[PORT]`
4. Review service logs for specific errors

### Common Issues:
- **Port already in use**: Stop the conflicting process or change the port
- **Database connection failed**: Verify PostgreSQL credentials and database exists
- **Feign client errors**: Ensure dependent services are running

## Environment Variables

You can override default values using environment variables:
```bash
export DB_URL=jdbc:postgresql://localhost:5432/merge_erp_[service]
export DB_USER=postgres
export DB_PWD=your_password
export JWT_SECRET=your_secret_key
export SERVER_PORT=9070
```

---

**Configuration Date**: December 3, 2024  
**Status**: ✅ Complete (15/16 services updated, Utils-Service skipped)  
**Database**: PostgreSQL  
**Port Range**: 9070-9089
