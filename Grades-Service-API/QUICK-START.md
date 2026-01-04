# 🚀 Grades Service API - Quick Start Guide

Get the Grades Service up and running in 5 minutes!

---

## ⚡ Prerequisites

- ✅ Java 17 or higher
- ✅ Maven 3.6+
- ✅ PostgreSQL 12+
- ✅ IDE (IntelliJ IDEA, Eclipse, or VS Code)

---

## 📝 Step 1: Database Setup (2 minutes)

### Create Database
```sql
CREATE DATABASE grades_db;
```

### Verify Connection
```bash
psql -U postgres -d grades_db
```

---

## ⚙️ Step 2: Configure Application (1 minute)

Edit `src/main/resources/application.properties`:

```properties
# Update these 3 lines
spring.datasource.url=jdbc:postgresql://localhost:5432/grades_db
spring.datasource.username=YOUR_USERNAME
spring.datasource.password=YOUR_PASSWORD

# Update JWT secret (must match Auth service)
jwt.secret=your-secret-key-here-make-it-at-least-256-bits-long

# Update service URLs (if different)
student.service.url=http://localhost:8081
exam.service.url=http://localhost:8084
teacher.service.url=http://localhost:8082
```

---

## 🔨 Step 3: Build Project (1 minute)

```bash
cd Backend/Grades-Service-API
mvn clean install
```

**Expected Output:**
```
[INFO] BUILD SUCCESS
[INFO] Total time: 45 s
```

---

## ▶️ Step 4: Run Application (30 seconds)

```bash
mvn spring-boot:run
```

**Expected Output:**
```
Started GradesServiceApplication in 8.5 seconds
```

---

## ✅ Step 5: Verify Installation (30 seconds)

### Check Health
```bash
curl http://localhost:8085/actuator/health
```

**Expected Response:**
```json
{"status":"UP"}
```

### Access Swagger UI
Open browser: http://localhost:8085/swagger-ui.html

---

## 🧪 Quick Test

### 1. Get JWT Token
First, authenticate with Auth service to get a JWT token.

### 2. Create a Grade
```bash
curl -X POST http://localhost:8085/api/v1/grades \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "studentId": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
    "examId": "3fa85f64-5717-4562-b3fc-2c963f66afa7",
    "subjectId": "3fa85f64-5717-4562-b3fc-2c963f66afa8",
    "teacherId": "3fa85f64-5717-4562-b3fc-2c963f66afa9",
    "schoolId": "3fa85f64-5717-4562-b3fc-2c963f66afaa",
    "marksObtained": 85.0,
    "totalMarks": 100.0,
    "remarks": "Excellent performance"
  }'
```

### 3. Get Student Grades
```bash
curl -X GET "http://localhost:8085/api/v1/grades/student/3fa85f64-5717-4562-b3fc-2c963f66afa6" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

---

## 🎯 Available Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/grades` | Create grade |
| PUT | `/api/v1/grades/{id}` | Update grade |
| DELETE | `/api/v1/grades/{id}` | Delete grade |
| GET | `/api/v1/grades/{id}` | Get grade by ID |
| GET | `/api/v1/grades/student/{studentId}` | Get student grades |
| GET | `/api/v1/grades` | List all grades |
| GET | `/api/v1/grades/student/{studentId}/dashboard` | Student dashboard |
| GET | `/api/v1/grades/teacher/{teacherId}/dashboard` | Teacher dashboard |

---

## 🔧 Troubleshooting

### Issue: Port 8085 already in use
**Solution:** Change port in `application.properties`
```properties
server.port=8086
```

### Issue: Database connection failed
**Solution:** Verify PostgreSQL is running
```bash
# Windows
pg_ctl status

# Linux/Mac
sudo systemctl status postgresql
```

### Issue: JWT authentication failed
**Solution:** Ensure JWT secret matches Auth service

### Issue: MapStruct mapper not found
**Solution:** Enable annotation processing in IDE
- IntelliJ: Settings → Build → Compiler → Annotation Processors → Enable
- Eclipse: Project Properties → Java Compiler → Annotation Processing → Enable

---

## 📊 Database Tables

After first run, verify tables were created:

```sql
\dt
```

**Expected Output:**
```
 Schema |  Name  | Type  |  Owner
--------+--------+-------+----------
 public | grades | table | postgres
```

---

## 🎓 Next Steps

1. **Read Documentation**
   - `README.md` - Complete overview
   - `API-DOCUMENTATION.md` - API reference
   - `ARCHITECTURE.md` - Technical details

2. **Test with Swagger**
   - Open http://localhost:8085/swagger-ui.html
   - Try different endpoints
   - Test role-based access

3. **Run Tests**
   ```bash
   mvn test
   ```

4. **Integrate with Other Services**
   - Ensure Student Service is running (port 8081)
   - Ensure Exam Service is running (port 8084)
   - Ensure Teacher Service is running (port 8082)

---

## 🎉 Success Indicators

✅ Application starts without errors
✅ Health endpoint returns UP
✅ Swagger UI loads successfully
✅ Database tables created
✅ Can create a grade via API
✅ Can retrieve grades via API

---

## 📞 Need Help?

- Check `TROUBLESHOOTING.md` (if available)
- Review logs in console
- Verify all configuration settings
- Ensure other services are running

---

## 🔑 Test Credentials

For testing, you'll need JWT tokens with different roles:

| Role | Use Case |
|------|----------|
| SUPER_ADMIN | Full access to all operations |
| SCHOOL_ADMIN | Access to school-specific grades |
| TEACHER | Create/update grades for assigned students |
| STUDENT | View own grades only |
| PARENT | View child's grades only |

Get these tokens from your Auth Service.

---

## 📈 Performance Tips

1. **Database Indexing**
   - Indexes are automatically created on foreign keys
   - Monitor query performance

2. **Connection Pooling**
   - HikariCP is configured by default
   - Adjust pool size if needed

3. **Logging**
   - Set to INFO in production
   - Use DEBUG only for troubleshooting

---

## 🎯 Quick Commands Reference

```bash
# Build
mvn clean install

# Run
mvn spring-boot:run

# Test
mvn test

# Package
mvn package

# Run JAR
java -jar target/Grades-Services-0.0.1-SNAPSHOT.jar

# Skip tests
mvn clean install -DskipTests
```

---

**You're all set! 🎉**

The Grades Service API is now running and ready to handle grade management for your School Management System.

For detailed information, refer to:
- `README.md` - Full documentation
- `API-DOCUMENTATION.md` - API reference
- `ARCHITECTURE.md` - System design
- `IMPLEMENTATION-COMPLETE.md` - Feature checklist
