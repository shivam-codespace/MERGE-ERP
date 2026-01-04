# PostgreSQL and Port Configuration Update Script

## Services Port Mapping (9070-9089)

| Service | Port | Database | Status |
|---------|------|----------|--------|
| Auth-Service | 9070 | merge_erp_auth | ⏳ Needs Update |
| User-Service | 9071 | merge_erp_user | ✅ Already Correct |
| School-Service | 9072 | merge_erp_school | ⏳ Needs Update |
| Teacher-Service | 9073 | merge_erp_teacher | ✅ Already Correct |
| Student-Service | 9074 | merge_erp_student | ⏳ Needs Update |
| Parent-Service | 9075 | merge_erp_parent | ❌ Wrong Port (9077) |
| Attendance-Service | 9076 | merge_erp_attendance | ⏳ Needs Update |
| Exam-Service | 9077 | merge_erp_exam | ⏳ Needs Update |
| Grades-Service | 9078 | merge_erp_grades | ⏳ Needs Update |
| Fee-Service | 9079 | merge_erp_fee | ⏳ Needs Update |
| Library-Service | 9080 | merge_erp_library | ❌ Wrong Port (9075) |
| Assignment-Service | 9081 | merge_erp_assignment | ❌ Wrong Port (8088) |
| Utils-Service | 9082 | merge_erp_utils | ⏳ Skip (User Request) |
| Transport-Service | 9083 | merge_erp_transport | ⏳ Needs Update |
| Document-Service | 9084 | merge_erp_document | ✅ Already Correct |
| Notification-Service | 9085 | merge_erp_notification | ✅ Already Correct |

## Configuration Changes Required

### 1. Database Configuration (All Services)
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/merge_erp_[service_name]
    username: postgres
    password: 0000
    driver-class-name: org.postgresql.Driver
  
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
        format_sql: true
```

### 2. Port Configuration
Each service needs its specific port from the mapping above.

### 3. Feign Client URLs Update
All Feign client URLs need to be updated to use the new port range:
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

## PostgreSQL Database Creation Script

```sql
-- Create all databases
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

-- Grant privileges (optional, if using specific user)
GRANT ALL PRIVILEGES ON DATABASE merge_erp_auth TO postgres;
GRANT ALL PRIVILEGES ON DATABASE merge_erp_user TO postgres;
GRANT ALL PRIVILEGES ON DATABASE merge_erp_school TO postgres;
GRANT ALL PRIVILEGES ON DATABASE merge_erp_teacher TO postgres;
GRANT ALL PRIVILEGES ON DATABASE merge_erp_student TO postgres;
GRANT ALL PRIVILEGES ON DATABASE merge_erp_parent TO postgres;
GRANT ALL PRIVILEGES ON DATABASE merge_erp_attendance TO postgres;
GRANT ALL PRIVILEGES ON DATABASE merge_erp_exam TO postgres;
GRANT ALL PRIVILEGES ON DATABASE merge_erp_grades TO postgres;
GRANT ALL PRIVILEGES ON DATABASE merge_erp_fee TO postgres;
GRANT ALL PRIVILEGES ON DATABASE merge_erp_library TO postgres;
GRANT ALL PRIVILEGES ON DATABASE merge_erp_assignment TO postgres;
GRANT ALL PRIVILEGES ON DATABASE merge_erp_utils TO postgres;
GRANT ALL PRIVILEGES ON DATABASE merge_erp_transport TO postgres;
GRANT ALL PRIVILEGES ON DATABASE merge_erp_document TO postgres;
GRANT ALL PRIVILEGES ON DATABASE merge_erp_notification TO postgres;
```

## Update Progress

- [ ] Auth-Service (9070)
- [x] User-Service (9071) - Already configured
- [ ] School-Service (9072)
- [x] Teacher-Service (9073) - Already configured
- [ ] Student-Service (9074)
- [ ] Parent-Service (9075) - Fix port from 9077
- [ ] Attendance-Service (9076)
- [ ] Exam-Service (9077)
- [ ] Grades-Service (9078)
- [ ] Fee-Service (9079)
- [ ] Library-Service (9080) - Fix port from 9075
- [ ] Assignment-Service (9081) - Fix port from 8088
- [ ] Utils-Service (9082) - SKIP per user request
- [ ] Transport-Service (9083)
- [x] Document-Service (9084) - Already configured
- [x] Notification-Service (9085) - Already configured

## Notes
- Utils-Service will NOT be modified per user request
- All services will use PostgreSQL instead of MySQL
- Port range: 9070-9089 (16 services)
- Database naming convention: merge_erp_[service_name]
