# 🚨 BACKEND CRITICAL FIXES REQUIRED

## Date: December 2, 2024
## Status: CRITICAL ISSUES IDENTIFIED

---

## 🔴 CRITICAL ISSUES FOUND

### Issue #1: PORT CONFLICTS (CRITICAL)
Multiple services configured with WRONG or CONFLICTING ports!

**Expected Port Allocation (from PORT-ALLOCATION.md):**
- Auth-Service: 9081 ✅
- User-Service: 3002 ✅
- School-Service: 3003 ✅
- Teacher-Service: 3004 ❌ (configured as 3005)
- Student-Service: 3005 ❌ (configured as 3004)
- Parent-Service: 3006 ✅
- Attendance-Service: 3007 ❌ (configured as 3006 - CONFLICT!)
- Exam-Service: 3008 ❌ (configured as 3007)
- Grades-Service: 3009 ❌ (configured as 8085)
- Fee-Service: 3010 ❓ (need to check)
- Library-Service: 3011 ❓ (need to check)
- Assignment-Service: 3012 ❓ (need to check)
- Utils-Service: 3013 ❓ (need to check)
- Transport-Service: 3014 ❓ (need to check)
- Document-Service: 3015 ❓ (need to check)
- Notification-Service: 8087 ❓ (need to check)

### Issue #2: DATABASE INCONSISTENCY (CRITICAL)
Services using DIFFERENT databases when they should use the SAME!

**Current State:**
- Auth-Service: PostgreSQL (erp_db) ❌
- User-Service: PostgreSQL (erp_db) ❌
- School-Service: PostgreSQL (erp_db) ❌
- Student-Service: PostgreSQL (erp_db) ❌
- Teacher-Service: PostgreSQL (erp_db) ❌
- Parent-Service: MySQL (merge_erp_parent) ✅
- Attendance-Service: PostgreSQL (erp_db) ❌
- Exam-Service: PostgreSQL (erp_db) ❌
- Grades-Service: PostgreSQL (erp_db) ❌

**Expected (from documentation):**
- Each service should have its OWN MySQL database
- Format: merge_erp_{service_name}
- Only Utils-Service and Notification-Service use PostgreSQL

### Issue #3: FEIGN CLIENT URL MISMATCHES (CRITICAL)
Services pointing to WRONG ports for inter-service communication!

**Examples:**
- Attendance-Service → Student-Service: http://localhost:3004 (WRONG! Should be 3005)
- Attendance-Service → Teacher-Service: http://localhost:3005 (WRONG! Should be 3004)
- Grades-Service → Student-Service: http://localhost:8081 (WRONG! Should be 3005)
- Grades-Service → Exam-Service: http://localhost:8084 (WRONG! Should be 3008)
- Grades-Service → Teacher-Service: http://localhost:8082 (WRONG! Should be 3004)

---

## 🛠️ FIXES TO APPLY

### FIX #1: Correct All Port Configurations

#### Teacher-Service
**File:** `Backend/Teacher-Service-API/src/main/resources/application.properties`
```properties
# CHANGE FROM:
server.port=3005

# CHANGE TO:
server.port=3004
```

#### Student-Service
**File:** `Backend/Student-Service-API/src/main/resources/application.properties`
```properties
# CHANGE FROM:
server.port=3004

# CHANGE TO:
server.port=3005
```

#### Attendance-Service
**File:** `Backend/Attendance-Service-API/src/main/resources/application.properties`
```properties
# CHANGE FROM:
server.port=3006

# CHANGE TO:
server.port=3007
```

#### Exam-Service
**File:** `Backend/Exam-Service-API/src/main/resources/application.properties`
```properties
# CHANGE FROM:
server.port=3007

# CHANGE TO:
server.port=3008
```

#### Grades-Service
**File:** `Backend/Grades-Service-API/src/main/resources/application.properties`
```properties
# CHANGE FROM:
server.port=8085

# CHANGE TO:
server.port=3009
```

---

### FIX #2: Standardize Database Configuration

All services (except Utils and Notification) should use MySQL with their own database.

#### Auth-Service
**File:** `Backend/Auth-Service/src/main/resources/application.properties`
```properties
# CHANGE FROM:
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/erp_db}
spring.datasource.username=${DB_USER:postgres}
spring.datasource.password=${DB_PWD:0000}
spring.datasource.driver-class-name=org.postgresql.Driver
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect

# CHANGE TO:
spring.datasource.url=jdbc:mysql://localhost:3306/merge_erp_auth?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=root
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
```

#### User-Service
**File:** `Backend/User-Service-API/src/main/resources/application.properties`
```properties
# CHANGE FROM:
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/erp_db}
spring.datasource.username= ${DB_USER:postgres}
spring.datasource.password=${DB_PWD:0000}
spring.datasource.driver-class-name=org.postgresql.Driver
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect

# CHANGE TO:
spring.datasource.url=jdbc:mysql://localhost:3306/merge_erp_user?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=root
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
```

#### School-Service
**File:** `Backend/School-Service-API/src/main/resources/application.properties`
```properties
# CHANGE FROM:
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/erp_db}
spring.datasource.username= ${DB_USER:postgres}
spring.datasource.password=${DB_PWD:0000}
spring.datasource.driver-class-name=org.postgresql.Driver
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect

# CHANGE TO:
spring.datasource.url=jdbc:mysql://localhost:3306/merge_erp_school?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=root
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
```

#### Student-Service
**File:** `Backend/Student-Service-API/src/main/resources/application.properties`
```properties
# CHANGE FROM:
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/erp_db}
spring.datasource.username= ${DB_USER:postgres}
spring.datasource.password=${DB_PWD:0000}
spring.datasource.driver-class-name=org.postgresql.Driver
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect

# CHANGE TO:
spring.datasource.url=jdbc:mysql://localhost:3306/merge_erp_student?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=root
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
```

#### Teacher-Service
**File:** `Backend/Teacher-Service-API/src/main/resources/application.properties`
```properties
# CHANGE FROM:
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/erp_db}
spring.datasource.username= ${DB_USER:postgres}
spring.datasource.password=${DB_PWD:0000}
spring.datasource.driver-class-name=org.postgresql.Driver
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect

# CHANGE TO:
spring.datasource.url=jdbc:mysql://localhost:3306/merge_erp_teacher?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=root
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
```

#### Attendance-Service
**File:** `Backend/Attendance-Service-API/src/main/resources/application.properties`
```properties
# CHANGE FROM:
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/erp_db}
spring.datasource.username=${DB_USER:postgres}
spring.datasource.password=${DB_PWD:0000}
spring.datasource.driver-class-name=org.postgresql.Driver
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect

# CHANGE TO:
spring.datasource.url=jdbc:mysql://localhost:3306/merge_erp_attendance?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=root
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
```

#### Exam-Service
**File:** `Backend/Exam-Service-API/src/main/resources/application.properties`
```properties
# CHANGE FROM:
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/erp_db}
spring.datasource.username=${DB_USER:postgres}
spring.datasource.password=${DB_PWD:0000}
spring.datasource.driver-class-name=org.postgresql.Driver
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect

# CHANGE TO:
spring.datasource.url=jdbc:mysql://localhost:3306/merge_erp_exam?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=root
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
```

#### Grades-Service
**File:** `Backend/Grades-Service-API/src/main/resources/application.properties`
```properties
# CHANGE FROM:
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/erp_db}
spring.datasource.username=${DB_USER:postgres}
spring.datasource.password=${DB_PWD:0000}
spring.datasource.driver-class-name=org.postgresql.Driver
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect

# CHANGE TO:
spring.datasource.url=jdbc:mysql://localhost:3306/merge_erp_grades?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=root
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
```

---

### FIX #3: Correct Feign Client URLs

#### Attendance-Service
**File:** `Backend/Attendance-Service-API/src/main/resources/application.properties`
```properties
# CHANGE FROM:
services.student.url=http://localhost:3004/api/v1
services.teacher.url=http://localhost:3005/api/v1

# CHANGE TO:
services.student.url=http://localhost:3005/api/v1
services.teacher.url=http://localhost:3004/api/v1
```

#### Exam-Service
**File:** `Backend/Exam-Service-API/src/main/resources/application.properties`
```properties
# CHANGE FROM:
services.student.url=http://localhost:3004/api/v1
services.teacher.url=http://localhost:3005/api/v1

# CHANGE TO:
services.student.url=http://localhost:3005/api/v1
services.teacher.url=http://localhost:3004/api/v1
```

#### Grades-Service
**File:** `Backend/Grades-Service-API/src/main/resources/application.properties`
```properties
# CHANGE FROM:
student.service.url=http://localhost:8081
exam.service.url=http://localhost:8084
teacher.service.url=http://localhost:8082

# CHANGE TO:
services.student.url=http://localhost:3005/api/v1
services.exam.url=http://localhost:3008/api/v1
services.teacher.url=http://localhost:3004/api/v1
```

---

## 📋 COMPLETE PORT ALLOCATION (CORRECTED)

| Service | Port | Database | Status |
|---------|------|----------|--------|
| Auth-Service | 9081 | merge_erp_auth (MySQL) | ✅ Port OK, ❌ DB Wrong |
| User-Service | 3002 | merge_erp_user (MySQL) | ✅ Port OK, ❌ DB Wrong |
| School-Service | 3003 | merge_erp_school (MySQL) | ✅ Port OK, ❌ DB Wrong |
| Teacher-Service | 3004 | merge_erp_teacher (MySQL) | ❌ Port Wrong (3005), ❌ DB Wrong |
| Student-Service | 3005 | merge_erp_student (MySQL) | ❌ Port Wrong (3004), ❌ DB Wrong |
| Parent-Service | 3006 | merge_erp_parent (MySQL) | ✅ All OK |
| Attendance-Service | 3007 | merge_erp_attendance (MySQL) | ❌ Port Wrong (3006), ❌ DB Wrong |
| Exam-Service | 3008 | merge_erp_exam (MySQL) | ❌ Port Wrong (3007), ❌ DB Wrong |
| Grades-Service | 3009 | merge_erp_grades (MySQL) | ❌ Port Wrong (8085), ❌ DB Wrong |
| Fee-Service | 3010 | merge_erp_fee (MySQL) | ❓ Need to check |
| Library-Service | 3011 | merge_erp_library (MySQL) | ❓ Need to check |
| Assignment-Service | 3012 | merge_erp_assignment (MySQL) | ❓ Need to check |
| Utils-Service | 3013 | utils_db (PostgreSQL) | ❓ Need to check |
| Transport-Service | 3014 | merge_erp_transport (MySQL) | ❓ Need to check |
| Document-Service | 3015 | merge_erp_document (MySQL) | ❓ Need to check |
| Notification-Service | 8087 | notification_db (PostgreSQL) | ❓ Need to check |

---

## ⚠️ IMPACT ANALYSIS

### Services That Cannot Start:
1. **Attendance-Service** - Port conflict with Parent-Service (both on 3006)
2. **Teacher-Service & Student-Service** - Ports swapped
3. **Grades-Service** - Wrong port (8085 instead of 3009)

### Services That Will Fail Inter-Service Communication:
1. **Attendance-Service** - Cannot reach Student/Teacher services
2. **Exam-Service** - Cannot reach Student/Teacher services
3. **Grades-Service** - Cannot reach Student/Exam/Teacher services

### Database Issues:
1. **9 services** using PostgreSQL instead of MySQL
2. **All using same database** (erp_db) instead of separate databases
3. **Data isolation broken** - violates microservice principles

---

## 🚀 EXECUTION PLAN

### Phase 1: Fix Ports (IMMEDIATE)
1. Fix Teacher-Service port: 3005 → 3004
2. Fix Student-Service port: 3004 → 3005
3. Fix Attendance-Service port: 3006 → 3007
4. Fix Exam-Service port: 3007 → 3008
5. Fix Grades-Service port: 8085 → 3009

### Phase 2: Fix Databases (IMMEDIATE)
1. Change 9 services from PostgreSQL to MySQL
2. Update database names to follow pattern: merge_erp_{service}
3. Update Hibernate dialect to MySQLDialect

### Phase 3: Fix Feign URLs (IMMEDIATE)
1. Update Attendance-Service Feign URLs
2. Update Exam-Service Feign URLs
3. Update Grades-Service Feign URLs

### Phase 4: Verify Remaining Services (HIGH PRIORITY)
1. Check Fee-Service configuration
2. Check Library-Service configuration
3. Check Assignment-Service configuration
4. Check Utils-Service configuration
5. Check Transport-Service configuration
6. Check Document-Service configuration
7. Check Notification-Service configuration

---

## ✅ SUCCESS CRITERIA

After fixes:
- ✅ All services have unique, correct ports
- ✅ All services (except Utils/Notification) use MySQL
- ✅ Each service has its own database
- ✅ All Feign client URLs point to correct ports
- ✅ No port conflicts
- ✅ Services can start without errors
- ✅ Inter-service communication works

---

**PRIORITY: CRITICAL**  
**ACTION REQUIRED: IMMEDIATE**  
**ESTIMATED FIX TIME: 30 minutes**
