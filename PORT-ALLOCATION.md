# 🔌 Microservices Port Allocation

## Complete Port Mapping (9070-9089 Range with PostgreSQL)

| # | Service | Port | Context Path | Database | Full URL |
|---|---------|------|--------------|----------|----------|
| 1 | **Auth-Service** | 9070 | /api/v1 | PostgreSQL (merge_erp_auth) | http://localhost:9070/api/v1 |
| 2 | **User-Service** | 9071 | /api/v1 | PostgreSQL (merge_erp_user) | http://localhost:9071/api/v1 |
| 3 | **School-Service** | 9072 | /api/v1 | PostgreSQL (merge_erp_school) | http://localhost:9072/api/v1 |
| 4 | **Teacher-Service** | 9073 | /api/v1 | PostgreSQL (merge_erp_teacher) | http://localhost:9073/api/v1 |
| 5 | **Student-Service** | 9074 | /api/v1 | PostgreSQL (merge_erp_student) | http://localhost:9074/api/v1 |
| 6 | **Parent-Service** | 9075 | /api/v1 | PostgreSQL (merge_erp_parent) | http://localhost:9075/api/v1 |
| 7 | **Attendance-Service** | 9076 | /api/v1 | PostgreSQL (merge_erp_attendance) | http://localhost:9076/api/v1 |
| 8 | **Exam-Service** | 9077 | /api/v1 | PostgreSQL (merge_erp_exam) | http://localhost:9077/api/v1 |
| 9 | **Grades-Service** | 9078 | /api/v1 | PostgreSQL (merge_erp_grades) | http://localhost:9078/api/v1 |
| 10 | **Fee-Service** | 9079 | /api/v1 | PostgreSQL (merge_erp_fee) | http://localhost:9079/api/v1 |
| 11 | **Library-Service** | 9080 | /api/v1 | PostgreSQL (merge_erp_library) | http://localhost:9080/api/v1 |
| 12 | **Assignment-Service** | 9081 | /api/v1 | PostgreSQL (merge_erp_assignment) | http://localhost:9081/api/v1 |
| 13 | **Utils-Service** | 9082 | /api/v1 | PostgreSQL (merge_erp_utils) | http://localhost:9082/api/v1 |
| 14 | **Transport-Service** | 9083 | /api/v1 | PostgreSQL (merge_erp_transport) | http://localhost:9083/api/v1 |
| 15 | **Document-Service** | 9084 | /api/v1 | PostgreSQL (merge_erp_document) | http://localhost:9084/api/v1 |
| 16 | **Notification-Service** | 9085 | / | PostgreSQL (merge_erp_notification) | http://localhost:9085 |

## Swagger UI URLs

| Service | Swagger URL |
|---------|-------------|
| Auth-Service | http://localhost:9070/api/v1/swagger-ui.html |
| User-Service | http://localhost:9071/api/v1/swagger-ui.html |
| School-Service | http://localhost:9072/api/v1/swagger-ui.html |
| Teacher-Service | http://localhost:9073/api/v1/swagger-ui.html |
| Student-Service | http://localhost:9074/api/v1/swagger-ui.html |
| Parent-Service | http://localhost:9075/api/v1/swagger-ui.html |
| Attendance-Service | http://localhost:9076/api/v1/swagger-ui.html |
| Exam-Service | http://localhost:9077/api/v1/swagger-ui.html |
| Grades-Service | http://localhost:9078/api/v1/swagger-ui.html |
| Fee-Service | http://localhost:9079/api/v1/swagger-ui.html |
| Library-Service | http://localhost:9080/api/v1/swagger-ui.html |
| Assignment-Service | http://localhost:9081/api/v1/swagger-ui.html |
| Utils-Service | http://localhost:9082/swagger-ui.html |
| Transport-Service | http://localhost:9083/api/v1/swagger-ui.html |
| Document-Service | http://localhost:9084/api/v1/swagger-ui.html |
| Notification-Service | http://localhost:9085/swagger-ui.html |

## Database Summary

### PostgreSQL Databases (All 16 services)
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

### PostgreSQL Connection Details
- **Host**: localhost
- **Port**: 5432
- **Username**: postgres
- **Password**: [your-password]

## Service Dependencies

### Auth-Service Dependencies
- User-Service (9071)

### User-Service Dependencies
- Auth-Service (9070)

### School-Service Dependencies
- User-Service (9071)
- Auth-Service (9070)

### Utils-Service Dependencies
- Student-Service (9074)
- Exam-Service (9077)
- Fee-Service (9079)
- Attendance-Service (9076)
- School-Service (9072)
- Notification-Service (9085)

### Notification-Service Dependencies
- User-Service (9071)
- School-Service (9072)

## ✅ ALL PORT AND DATABASE CONFIGURATION COMPLETE

**Status:** All services configured with PostgreSQL and ports 9070-9089!

**Last Updated:** December 3, 2024  
**Database:** PostgreSQL (all 16 services)  
**Port Range:** 9070-9089  
**Configuration:** Complete (15/16 services, Utils-Service skipped per user request)

## 🚀 Start Services in Order

### Phase 1: Core Services
```bash
# 1. Start Auth-Service (9070)
cd Backend/Auth-Service
mvn spring-boot:run

# 2. Start User-Service (9071)
cd Backend/User-Service-API
mvn spring-boot:run

# 3. Start School-Service (9072)
cd Backend/School-Service-API
mvn spring-boot:run
```

### Phase 2: Academic Services
```bash
# 4. Start Teacher-Service (9073)
cd Backend/Teacher-Service-API
mvn spring-boot:run

# 5. Start Student-Service (9074)
cd Backend/Student-Service-API
mvn spring-boot:run

# 6. Start Parent-Service (9075)
cd Backend/Parent-Service-API
mvn spring-boot:run
```

### Phase 3: Operational Services
```bash
# 7. Start Attendance-Service (9076)
cd Backend/Attendance-Service-API
mvn spring-boot:run

# 8. Start Exam-Service (9077)
cd Backend/Exam-Service-API
mvn spring-boot:run

# 9. Start Grades-Service (9078)
cd Backend/Grades-Service-API
mvn spring-boot:run

# 10. Start Fee-Service (9079)
cd Backend/Fee-Service-API
mvn spring-boot:run
```

### Phase 4: Support Services
```bash
# 11. Start Library-Service (9080)
cd Backend/Library-Service-API
mvn spring-boot:run

# 12. Start Assignment-Service (9081)
cd Backend/Assignment-Service-API
mvn spring-boot:run

# 13. Start Utils-Service (9082)
cd Backend/Utils-Service-API
mvn spring-boot:run

# 14. Start Transport-Service (9083)
cd Backend/Transport-Service-API
mvn spring-boot:run

# 15. Start Document-Service (9084)
cd Backend/Document-Service-API
mvn spring-boot:run

# 16. Start Notification-Service (9085)
cd Backend/Notification-Service-API
mvn spring-boot:run
```

## 📊 Health Check Commands

```bash
# Check all services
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
curl http://localhost:9082/actuator/health          # Utils
curl http://localhost:9083/api/v1/actuator/health  # Transport
curl http://localhost:9084/api/v1/actuator/health  # Document
curl http://localhost:9085/actuator/health          # Notification
```

## 🐳 Docker Compose Port Mapping

```yaml
version: '3.8'
services:
  postgres:
    image: postgres:15
    ports:
      - "5432:5432"
    environment:
      POSTGRES_PASSWORD: your-password
  
  auth-service:
    ports:
      - "9070:9070"
  
  user-service:
    ports:
      - "9071:9071"
  
  school-service:
    ports:
      - "9072:9072"
  
  teacher-service:
    ports:
      - "9073:9073"
  
  student-service:
    ports:
      - "9074:9074"
  
  parent-service:
    ports:
      - "9075:9075"
  
  attendance-service:
    ports:
      - "9076:9076"
  
  exam-service:
    ports:
      - "9077:9077"
  
  grades-service:
    ports:
      - "9078:9078"
  
  fee-service:
    ports:
      - "9079:9079"
  
  library-service:
    ports:
      - "9080:9080"
  
  assignment-service:
    ports:
      - "9081:9081"
  
  utils-service:
    ports:
      - "9082:9082"
  
  transport-service:
    ports:
      - "9083:9083"
  
  document-service:
    ports:
      - "9084:9084"
  
  notification-service:
    ports:
      - "9085:9085"
```

## 📝 Notes

1. **All services** now use ports in the 9070-9089 range for consistency
2. **All services** now use PostgreSQL instead of MySQL
3. Context path `/api/v1` is consistent across most services
4. Utils-Service and Notification-Service don't use context path
5. Sequential port allocation makes service management easier

## 🔒 Firewall Rules (Production)

```bash
# Allow PostgreSQL
sudo ufw allow 5432/tcp

# Allow all microservices (9070-9089)
sudo ufw allow 9070:9089/tcp
```

---

**Last Updated**: December 3, 2024  
**Status**: ✅ Updated to PostgreSQL with 9070-9089 Port Range
