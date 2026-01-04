# 🚀 QUICK START GUIDE - After All Fixes

## Prerequisites Checklist

Before starting, ensure you have:
- ✅ Java 17 installed
- ✅ Maven installed
- ✅ PostgreSQL 14+ installed and running
- ✅ Ports 9070-9085 available
- ✅ Port 5432 available (PostgreSQL)

---

## Step 1: Setup Database (5 minutes)

### Start PostgreSQL
```bash
# Windows - Check if running
netstat -an | findstr :5432

# If not running, start PostgreSQL service
net start postgresql-x64-14
```

### Create Database
```sql
-- Open psql or pgAdmin
psql -U postgres

-- Create database
CREATE DATABASE erp_db;

-- Verify
\l

-- Exit
\q
```

---

## Step 2: Start Services (One by One)

### 🔐 Start Auth-Service First (Port 9070)
```bash
cd Backend/Auth-Service
mvn clean spring-boot:run
```

**Wait for this message:**
```
🚀 Auth Service is running on port 9070
📚 Swagger UI: http://localhost:9070/api/v1/swagger-ui.html
```

**Verify:**
```bash
curl http://localhost:9070/api/v1/actuator/health
```

---

### 👤 Start User-Service (Port 9071)
**Open NEW terminal:**
```bash
cd Backend/User-Service-API
mvn clean spring-boot:run
```

**Wait for:**
```
🚀 User Service is running on port 9071
```

**Verify:**
```bash
curl http://localhost:9071/api/v1/actuator/health
```

---

### 🏫 Start School-Service (Port 9072)
**Open NEW terminal:**
```bash
cd Backend/School-Service-API
mvn clean spring-boot:run
```

**Wait for:**
```
🚀 School Service is running on port 9072
```

---

### 👨‍🏫 Start Teacher-Service (Port 9073)
**Open NEW terminal:**
```bash
cd Backend/Teacher-Service-API
mvn clean spring-boot:run
```

**Wait for:**
```
🚀 Teacher Service is running on port 9073
```

---

### 👨‍🎓 Start Student-Service (Port 9074)
**Open NEW terminal:**
```bash
cd Backend/Student-Service-API
mvn clean spring-boot:run
```

**Wait for:**
```
🚀 Student Service is running on port 9074
```

---

### 👪 Start Parent-Service (Port 9075)
**Open NEW terminal:**
```bash
cd Backend/Parent-Service-API
mvn clean spring-boot:run
```

---

### 📊 Start Remaining Services (Ports 9076-9085)

Continue with the same pattern for:
- Attendance-Service (9076)
- Exam-Service (9077)
- Grades-Service (9078)
- Fee-Service (9079)
- Library-Service (9080)
- Assignment-Service (9081)
- Utils-Service (9082)
- Transport-Service (9083)
- Document-Service (9084)
- Notification-Service (9085)

---

## Step 3: Test Authentication Flow

### Register a User
```bash
curl -X POST http://localhost:9070/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d "{
    \"email\": \"admin@test.com\",
    \"password\": \"admin123\",
    \"confirmPassword\": \"admin123\",
    \"firstName\": \"Admin\",
    \"lastName\": \"User\",
    \"role\": \"SCHOOL_ADMIN\"
  }"
```

### Login
```bash
curl -X POST http://localhost:9070/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d "{
    \"email\": \"admin@test.com\",
    \"password\": \"admin123\"
  }"
```

**Save the JWT token from response!**

---

## Step 4: Test Inter-Service Communication

### Test User Service (with JWT)
```bash
curl http://localhost:9071/api/v1/users \
  -H "Authorization: Bearer YOUR_JWT_TOKEN_HERE"
```

### Test School Service
```bash
curl http://localhost:9072/api/v1/schools \
  -H "Authorization: Bearer YOUR_JWT_TOKEN_HERE"
```

---

## Step 5: Access Swagger UI

Open in browser:

### Core Services:
- Auth: http://localhost:9070/api/v1/swagger-ui.html
- User: http://localhost:9071/api/v1/swagger-ui.html
- School: http://localhost:9072/api/v1/swagger-ui.html
- Teacher: http://localhost:9073/api/v1/swagger-ui.html
- Student: http://localhost:9074/api/v1/swagger-ui.html

### Academic Services:
- Parent: http://localhost:9075/api/v1/swagger-ui.html
- Attendance: http://localhost:9076/api/v1/swagger-ui.html
- Exam: http://localhost:9077/api/v1/swagger-ui.html
- Grades: http://localhost:9078/api/v1/swagger-ui.html

### Financial Services:
- Fee: http://localhost:9079/api/v1/swagger-ui.html

### Support Services:
- Library: http://localhost:9080/api/v1/swagger-ui.html
- Assignment: http://localhost:9081/api/v1/swagger-ui.html
- Utils: http://localhost:9082/swagger-ui.html
- Transport: http://localhost:9083/api/v1/swagger-ui.html
- Document: http://localhost:9084/api/v1/swagger-ui.html
- Notification: http://localhost:9085/swagger-ui.html

---

## Troubleshooting

### Issue: Port Already in Use
```bash
# Find process using port
netstat -ano | findstr :9070

# Kill process
taskkill /PID <PID> /F
```

### Issue: Database Connection Failed
```bash
# Check PostgreSQL is running
netstat -an | findstr :5432

# Check database exists
psql -U postgres -c "\l"

# Verify credentials
# Username: postgres
# Password: 0000
```

### Issue: Service Won't Start
```bash
# Clean and rebuild
cd Backend/SERVICE-NAME
mvn clean install
mvn spring-boot:run
```

### Issue: Feign Client Error
- Ensure target service is running
- Check service is accessible: `curl http://localhost:PORT/api/v1/actuator/health`
- Verify Feign URLs in application.properties

---

## Quick Health Check Script

Create `check-all-services.bat`:
```batch
@echo off
echo Checking all services...
echo.

curl -s http://localhost:9070/api/v1/actuator/health && echo ✅ Auth-Service || echo ❌ Auth-Service
curl -s http://localhost:9071/api/v1/actuator/health && echo ✅ User-Service || echo ❌ User-Service
curl -s http://localhost:9072/api/v1/actuator/health && echo ✅ School-Service || echo ❌ School-Service
curl -s http://localhost:9073/api/v1/actuator/health && echo ✅ Teacher-Service || echo ❌ Teacher-Service
curl -s http://localhost:9074/api/v1/actuator/health && echo ✅ Student-Service || echo ❌ Student-Service
curl -s http://localhost:9075/api/v1/actuator/health && echo ✅ Parent-Service || echo ❌ Parent-Service
curl -s http://localhost:9076/api/v1/actuator/health && echo ✅ Attendance-Service || echo ❌ Attendance-Service
curl -s http://localhost:9077/api/v1/actuator/health && echo ✅ Exam-Service || echo ❌ Exam-Service
curl -s http://localhost:9078/api/v1/actuator/health && echo ✅ Grades-Service || echo ❌ Grades-Service
curl -s http://localhost:9079/api/v1/actuator/health && echo ✅ Fee-Service || echo ❌ Fee-Service
curl -s http://localhost:9080/api/v1/actuator/health && echo ✅ Library-Service || echo ❌ Library-Service
curl -s http://localhost:9081/api/v1/actuator/health && echo ✅ Assignment-Service || echo ❌ Assignment-Service
curl -s http://localhost:9082/actuator/health && echo ✅ Utils-Service || echo ❌ Utils-Service
curl -s http://localhost:9083/api/v1/actuator/health && echo ✅ Transport-Service || echo ❌ Transport-Service
curl -s http://localhost:9084/api/v1/actuator/health && echo ✅ Document-Service || echo ❌ Document-Service
curl -s http://localhost:9085/actuator/health && echo ✅ Notification-Service || echo ❌ Notification-Service

echo.
echo Done!
pause
```

---

## Success Indicators

You'll know everything is working when:
- ✅ All services start without errors
- ✅ Console shows correct port numbers
- ✅ Health checks return `{"status":"UP"}`
- ✅ Swagger UI loads for all services
- ✅ You can register and login
- ✅ JWT token is returned
- ✅ Protected endpoints work with token

---

## Next Steps After All Services Running

1. **Test CRUD Operations** - Create, read, update, delete data
2. **Test Inter-Service Calls** - Verify services communicate
3. **Load Test Data** - Add schools, teachers, students
4. **Test Frontend Integration** - Connect React frontend
5. **Monitor Logs** - Check for any warnings or errors

---

**Your backend is now fully functional and ready to use!** 🎉
