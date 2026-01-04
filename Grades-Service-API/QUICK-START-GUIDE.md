# 🚀 Grades Service API - Quick Start Guide

## ⚡ 5-Minute Setup

### Prerequisites
- ✅ Java 17 or higher
- ✅ Maven 3.6+
- ✅ PostgreSQL 12+
- ✅ Student Service running on port 8081
- ✅ Exam Service running on port 8084
- ✅ Teacher Service running on port 8082

---

## 🗄️ Step 1: Database Setup

### Create Database
```sql
CREATE DATABASE erp_db;
```

### Configure Connection
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/erp_db
spring.datasource.username=postgres
spring.datasource.password=YOUR_PASSWORD
```

**Note:** Tables will be created automatically on first run (ddl-auto=update)

---

## 🔧 Step 2: Build the Project

```bash
# Navigate to project directory
cd Backend/Grades-Service-API

# Clean and build
mvn clean package -DskipTests

# Expected output: BUILD SUCCESS
```

---

## ▶️ Step 3: Run the Service

### Option 1: Using Maven
```bash
mvn spring-boot:run
```

### Option 2: Using JAR
```bash
java -jar target/Grades-Services-0.0.1-SNAPSHOT.jar
```

### Expected Output
```
Started GradesServiceApplication in X.XXX seconds
Tomcat started on port(s): 8085 (http)
```

---

## 🧪 Step 4: Test the Service

### 1. Check Health
```bash
curl http://localhost:8085/actuator/health
```

**Expected Response:**
```json
{
  "status": "UP"
}
```

### 2. Open Swagger UI
Open in browser: http://localhost:8085/swagger-ui.html

### 3. Test Create Grade Endpoint

**Get JWT Token First** (from Auth Service)
```bash
# Login to get token
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "teacher@school.com",
    "password": "password123"
  }'
```

**Create a Grade**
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

**Expected Response (201 Created):**
```json
{
  "id": "generated-uuid",
  "studentId": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
  "examId": "3fa85f64-5717-4562-b3fc-2c963f66afa7",
  "subjectId": "3fa85f64-5717-4562-b3fc-2c963f66afa8",
  "teacherId": "3fa85f64-5717-4562-b3fc-2c963f66afa9",
  "schoolId": "3fa85f64-5717-4562-b3fc-2c963f66afaa",
  "marksObtained": 85.0,
  "totalMarks": 100.0,
  "percentage": 85.0,
  "gradeValue": "A",
  "remarks": "Excellent performance",
  "status": "ACTIVE",
  "createdAt": "2024-12-02T21:30:00",
  "updatedAt": "2024-12-02T21:30:00",
  "createdBy": "teacher-uuid"
}
```

---

## 📊 Step 5: Test All Endpoints

### 1. Get Grade by ID
```bash
curl -X GET http://localhost:8085/api/v1/grades/{gradeId} \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### 2. Get Student Grades
```bash
curl -X GET "http://localhost:8085/api/v1/grades/student/{studentId}?page=0&size=10" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### 3. Update Grade
```bash
curl -X PUT http://localhost:8085/api/v1/grades/{gradeId} \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "marksObtained": 90.0,
    "totalMarks": 100.0,
    "remarks": "Outstanding improvement"
  }'
```

### 4. Get Student Dashboard
```bash
curl -X GET http://localhost:8085/api/v1/grades/student/{studentId}/dashboard \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### 5. Get Teacher Dashboard
```bash
curl -X GET http://localhost:8085/api/v1/grades/teacher/{teacherId}/dashboard \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### 6. Delete Grade (Soft Delete)
```bash
curl -X DELETE http://localhost:8085/api/v1/grades/{gradeId} \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

---

## 🔐 Authentication & Authorization

### JWT Token Structure
Your JWT token must contain:
```json
{
  "sub": "user@example.com",
  "userId": "uuid",
  "role": "TEACHER",
  "roles": ["TEACHER"],
  "schoolId": "uuid"
}
```

### Role-Based Access

| Role | Create | Update | Delete | View |
|------|--------|--------|--------|------|
| SUPER_ADMIN | ✅ All | ✅ All | ✅ All | ✅ All |
| SCHOOL_ADMIN | ✅ School | ✅ School | ✅ School | ✅ School |
| TEACHER | ✅ Assigned | ✅ Own | ❌ | ✅ Assigned |
| STUDENT | ❌ | ❌ | ❌ | ✅ Own |
| PARENT | ❌ | ❌ | ❌ | ✅ Child |

---

## 🐛 Troubleshooting

### Issue: Port 8085 already in use
```bash
# Find process using port 8085
netstat -ano | findstr :8085

# Kill the process (Windows)
taskkill /PID <process_id> /F

# Or change port in application.properties
server.port=8086
```

### Issue: Database connection failed
- ✅ Check PostgreSQL is running
- ✅ Verify database name is `erp_db`
- ✅ Check username and password
- ✅ Ensure PostgreSQL is listening on port 5432

### Issue: JWT authentication failed
- ✅ Ensure token is valid and not expired
- ✅ Check token format: `Bearer <token>`
- ✅ Verify JWT secret matches Auth Service
- ✅ Check token contains required claims (userId, role, schoolId)

### Issue: Feign client connection failed
- ✅ Ensure Student Service is running on port 8081
- ✅ Ensure Exam Service is running on port 8084
- ✅ Ensure Teacher Service is running on port 8082
- ✅ Check Feign client URLs in application.properties

### Issue: Build failed
```bash
# Clean Maven cache
mvn clean

# Rebuild with verbose output
mvn clean package -X

# Skip tests if needed
mvn clean package -DskipTests
```

---

## 📖 Documentation Links

- **API Documentation:** [API-DOCUMENTATION.md](./API-DOCUMENTATION.md)
- **Architecture:** [ARCHITECTURE.md](./ARCHITECTURE.md)
- **Implementation Status:** [IMPLEMENTATION-STATUS-COMPLETE.md](./IMPLEMENTATION-STATUS-COMPLETE.md)
- **Swagger UI:** http://localhost:8085/swagger-ui.html

---

## 🎯 Common Use Cases

### Use Case 1: Teacher Creates Grade
1. Teacher logs in and gets JWT token
2. Teacher creates grade for assigned student
3. System validates teacher assignment
4. System calculates percentage and grade value
5. Grade is saved with ACTIVE status

### Use Case 2: Student Views Grades
1. Student logs in and gets JWT token
2. Student requests their grades
3. System validates student identity
4. System returns paginated grades
5. Student views dashboard with statistics

### Use Case 3: Admin Manages Grades
1. School Admin logs in
2. Admin views all grades in their school
3. Admin can update or delete grades
4. System enforces school-level isolation
5. Changes are logged with audit trail

---

## 🔄 Integration Testing

### Test with Other Services

1. **Start All Services**
   ```bash
   # Terminal 1: Auth Service (8080)
   cd Backend/Auth-Service
   mvn spring-boot:run

   # Terminal 2: Student Service (8081)
   cd Backend/Student-Service-API
   mvn spring-boot:run

   # Terminal 3: Teacher Service (8082)
   cd Backend/Teacher-Service-API
   mvn spring-boot:run

   # Terminal 4: Exam Service (8084)
   cd Backend/Exam-Service-API
   mvn spring-boot:run

   # Terminal 5: Grades Service (8085)
   cd Backend/Grades-Service-API
   mvn spring-boot:run
   ```

2. **Test End-to-End Flow**
   - Create student in Student Service
   - Create teacher in Teacher Service
   - Create exam in Exam Service
   - Create grade in Grades Service
   - Verify all data is linked correctly

---

## 📊 Monitoring

### Health Check
```bash
curl http://localhost:8085/actuator/health
```

### Metrics
```bash
curl http://localhost:8085/actuator/metrics
```

### Application Info
```bash
curl http://localhost:8085/actuator/info
```

---

## 🎉 Success!

If you've completed all steps successfully:
- ✅ Service is running on port 8085
- ✅ Database is connected
- ✅ Swagger UI is accessible
- ✅ Health check returns UP
- ✅ You can create and retrieve grades

**You're ready to use the Grades Service API!** 🚀

---

## 📞 Support

For issues or questions:
- Check [IMPLEMENTATION-STATUS-COMPLETE.md](./IMPLEMENTATION-STATUS-COMPLETE.md)
- Review [API-DOCUMENTATION.md](./API-DOCUMENTATION.md)
- Check logs in console output
- Verify all prerequisites are met

---

**Happy Grading!** 🎓📊

