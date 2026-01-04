# 🚀 Exam Service API - Quick Start Guide

## Prerequisites
- Java 17+
- Maven 3.6+
- PostgreSQL 12+
- Running Auth Service (for JWT validation)

## 1. Database Setup

```sql
-- Create database
CREATE DATABASE erp_db;

-- Tables will be auto-created by Hibernate
```

## 2. Configuration

Edit `src/main/resources/application.properties`:

```properties
# Database
spring.datasource.url=jdbc:postgresql://localhost:5432/erp_db
spring.datasource.username=postgres
spring.datasource.password=your_password

# JWT Secret (must match Auth Service)
jwt.secret=your-jwt-secret-key
```

## 3. Build & Run

```bash
# Navigate to project directory
cd Backend/Exam-Service-API

# Clean and build
mvn clean install -DskipTests

# Run the application
mvn spring-boot:run
```

## 4. Verify Service is Running

```bash
# Check health
curl http://localhost:9077/api/v1/swagger-ui.html
```

## 5. Test with Swagger

1. Open browser: `http://localhost:9077/api/v1/swagger-ui.html`
2. Click "Authorize" button
3. Enter JWT token: `Bearer <your-token>`
4. Test endpoints

## 6. Sample API Calls

### Create Exam (School Admin)
```bash
curl -X POST http://localhost:9077/api/v1/exams \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "examName": "Mid Term Exam 2024",
    "description": "Mid term examination",
    "startDate": "2024-12-10",
    "endDate": "2024-12-20",
    "academicYear": "2024-2025"
  }'
```

### Add Marks (Teacher)
```bash
curl -X POST http://localhost:9077/api/v1/marks \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "studentId": "uuid-here",
    "examId": "uuid-here",
    "subjectId": "uuid-here",
    "classId": "uuid-here",
    "sectionId": "uuid-here",
    "marksObtained": 85,
    "maximumMarks": 100,
    "remarks": "Good performance"
  }'
```

### Get Student Result
```bash
curl -X GET "http://localhost:9077/api/v1/results/student/{studentId}/exam/{examId}" \
  -H "Authorization: Bearer <token>"
```

## 7. Default Port

- **Service Port**: 9077
- **Context Path**: /api/v1
- **Swagger UI**: http://localhost:9077/api/v1/swagger-ui.html
- **API Docs**: http://localhost:9077/api/v1/api-docs

## 8. Role-Based Access

| Endpoint | Super Admin | School Admin | Teacher | Student | Parent |
|----------|-------------|--------------|---------|---------|--------|
| Create Exam | ✅ | ✅ | ❌ | ❌ | ❌ |
| Add Marks | ✅ | ✅ | ✅ | ❌ | ❌ |
| View Own Result | ✅ | ✅ | ✅ | ✅ | ✅ |
| View Class Result | ✅ | ✅ | ✅ | ❌ | ❌ |

## 9. Troubleshooting

### Service won't start
- Check PostgreSQL is running
- Verify database credentials
- Check port 9077 is not in use

### JWT validation fails
- Verify JWT secret matches Auth Service
- Check token is not expired
- Ensure Bearer prefix in Authorization header

### Database errors
- Run `mvn clean install` to regenerate schema
- Check Hibernate DDL setting: `spring.jpa.hibernate.ddl-auto=update`

## 10. Next Steps

1. ✅ Service is running
2. ✅ Create exams for your school
3. ✅ Create exam timetables
4. ✅ Teachers add marks
5. ✅ Students view results
6. ✅ Generate class reports

---

**Service Status**: 🟢 Ready
**Documentation**: See IMPLEMENTATION-COMPLETE.md for full details
