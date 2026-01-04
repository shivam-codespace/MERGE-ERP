# 🚀 Quick Start Guide - PostgreSQL with Ports 9070-9089

## Prerequisites

1. **PostgreSQL** installed and running on port 5432
2. **Java 17** or higher
3. **Maven** 3.6+

## Step 1: Create PostgreSQL Databases

Open PostgreSQL command line (psql) and run:

```bash
psql -U postgres
```

Then execute:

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

Or use the provided SQL script:
```bash
psql -U postgres -f CREATE-POSTGRESQL-DATABASES.sql
```

## Step 2: Update PostgreSQL Password (if needed)

If your PostgreSQL password is not "0000", update it in each service's configuration or set environment variable:

```bash
set DB_PWD=your_password
```

## Step 3: Start All Services

### Option A: Use the Batch Script (Recommended)
```bash
cd Backend
START-ALL-SERVICES-9070-9089.bat
```

### Option B: Start Manually

**Core Services (Start First):**
```bash
cd Backend/Auth-Service && mvn spring-boot:run
cd Backend/User-Service-API && mvn spring-boot:run
cd Backend/School-Service-API && mvn spring-boot:run
```

**Academic Services:**
```bash
cd Backend/Teacher-Service-API && mvn spring-boot:run
cd Backend/Student-Service-API && mvn spring-boot:run
cd Backend/Parent-Service-API && mvn spring-boot:run
```

**Operational Services:**
```bash
cd Backend/Attendance-Service-API && mvn spring-boot:run
cd Backend/Exam-Service-API && mvn spring-boot:run
cd Backend/Grades-Service-API && mvn spring-boot:run
cd Backend/Fee-Service-API && mvn spring-boot:run
```

**Support Services:**
```bash
cd Backend/Library-Service-API && mvn spring-boot:run
cd Backend/Assignment-Service-API && mvn spring-boot:run
cd Backend/Transport-Service-API && mvn spring-boot:run
cd Backend/Document-Service-API && mvn spring-boot:run
cd Backend/Notification-Service-API && mvn spring-boot:run
```

## Step 4: Verify Services

### Check Health Status
```bash
cd Backend
CHECK-ALL-SERVICES-HEALTH.bat
```

Or manually:
```bash
curl http://localhost:9070/api/v1/actuator/health
curl http://localhost:9071/api/v1/actuator/health
curl http://localhost:9072/api/v1/actuator/health
# ... etc
```

### Access Swagger UI

Open your browser and navigate to:
- Auth: http://localhost:9070/api/v1/swagger-ui.html
- User: http://localhost:9071/api/v1/swagger-ui.html
- School: http://localhost:9072/api/v1/swagger-ui.html
- And so on...

## Service URLs Reference

| Service | Port | URL | Swagger |
|---------|------|-----|---------|
| Auth | 9070 | http://localhost:9070/api/v1 | /swagger-ui.html |
| User | 9071 | http://localhost:9071/api/v1 | /swagger-ui.html |
| School | 9072 | http://localhost:9072/api/v1 | /swagger-ui.html |
| Teacher | 9073 | http://localhost:9073/api/v1 | /swagger-ui.html |
| Student | 9074 | http://localhost:9074/api/v1 | /swagger-ui.html |
| Parent | 9075 | http://localhost:9075/api/v1 | /swagger-ui.html |
| Attendance | 9076 | http://localhost:9076/api/v1 | /swagger-ui.html |
| Exam | 9077 | http://localhost:9077/api/v1 | /swagger-ui.html |
| Grades | 9078 | http://localhost:9078/api/v1 | /swagger-ui.html |
| Fee | 9079 | http://localhost:9079/api/v1 | /swagger-ui.html |
| Library | 9080 | http://localhost:9080/api/v1 | /swagger-ui.html |
| Assignment | 9081 | http://localhost:9081/api/v1 | /swagger-ui.html |
| Transport | 9083 | http://localhost:9083/api/v1 | /swagger-ui.html |
| Document | 9084 | http://localhost:9084/api/v1 | /swagger-ui.html |
| Notification | 9085 | http://localhost:9085 | /swagger-ui.html |

## Common Issues & Solutions

### Issue: PostgreSQL Connection Failed
**Solution:** 
- Verify PostgreSQL is running: `pg_isready`
- Check credentials in application.properties
- Ensure database exists: `psql -U postgres -l | grep merge_erp`

### Issue: Port Already in Use
**Solution:**
- Check what's using the port: `netstat -ano | findstr :9070`
- Kill the process or change the port in application.properties

### Issue: Service Won't Start
**Solution:**
- Check logs in the service terminal
- Verify Java version: `java -version` (should be 17+)
- Ensure Maven is installed: `mvn -version`
- Clean and rebuild: `mvn clean install`

### Issue: Feign Client Errors
**Solution:**
- Ensure dependent services are running
- Check Feign URLs in application.properties match the port configuration
- Verify network connectivity between services

## Testing the System

### 1. Register a User (Auth-Service)
```bash
curl -X POST http://localhost:9070/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "email": "admin@school.com",
    "password": "admin123",
    "role": "ADMIN"
  }'
```

### 2. Login
```bash
curl -X POST http://localhost:9070/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'
```

### 3. Use the JWT Token
Copy the token from login response and use it in subsequent requests:
```bash
curl -X GET http://localhost:9071/api/v1/users \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## Environment Variables

You can customize configuration using environment variables:

```bash
# Database Configuration
set DB_URL=jdbc:postgresql://localhost:5432/merge_erp_auth
set DB_USER=postgres
set DB_PWD=your_password

# JWT Configuration
set JWT_SECRET=your_secret_key

# Server Configuration
set SERVER_PORT=9070
```

## Monitoring

### Check All Services Status
```bash
# Windows
CHECK-ALL-SERVICES-HEALTH.bat

# Linux/Mac
./check-all-services-health.sh
```

### View Logs
Each service terminal window shows real-time logs. Look for:
- ✅ "Started [ServiceName]Application" - Service started successfully
- ❌ "Error" or "Exception" - Check the error message

## Next Steps

1. ✅ All services are running
2. 📝 Test APIs using Swagger UI
3. 🔐 Configure JWT secrets for production
4. 📊 Set up monitoring and logging
5. 🚀 Deploy to production environment

## Support Files

- `PORT-ALLOCATION.md` - Complete port mapping and service details
- `CREATE-POSTGRESQL-DATABASES.sql` - Database creation script
- `POSTGRESQL-PORT-CONFIGURATION-COMPLETE.md` - Detailed configuration changes
- `START-ALL-SERVICES-9070-9089.bat` - Automated startup script
- `CHECK-ALL-SERVICES-HEALTH.bat` - Health check script

---

**Last Updated:** December 3, 2024  
**Configuration:** PostgreSQL + Ports 9070-9089  
**Status:** ✅ Ready to Use
