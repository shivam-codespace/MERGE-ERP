# Utils-Service-API - Quick Start Guide

## 🚀 Get Started in 5 Minutes

### Step 1: Database Setup
```sql
-- Create database
CREATE DATABASE utils_db;

-- Connect to database
\c utils_db

-- Tables will be auto-created by Hibernate
```

### Step 2: Configure Application
Edit `src/main/resources/application.properties`:
```properties
# Update database credentials
spring.datasource.username=your_username
spring.datasource.password=your_password

# Update service URLs if different
student.service.url=http://localhost:8082
exam.service.url=http://localhost:8086
fee.service.url=http://localhost:8087
attendance.service.url=http://localhost:8088
school.service.url=http://localhost:8083
notification.service.url=http://localhost:8089
```

### Step 3: Build & Run
```bash
# Navigate to project directory
cd Backend/Utils-Service-API

# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

### Step 4: Verify Service
```bash
# Check health
curl http://localhost:3013/actuator/health

# Access Swagger UI
open http://localhost:3013/swagger-ui.html
```

## 📝 Test the APIs

### 1. Generate Timetable
```bash
curl -X POST http://localhost:3013/api/v1/utils/timetable/generate \
  -H "Content-Type: application/json" \
  -H "X-User-Id: 123e4567-e89b-12d3-a456-426614174000" \
  -H "X-User-Role: SCHOOL_ADMIN" \
  -d '{
    "schoolId": "123e4567-e89b-12d3-a456-426614174001",
    "classId": "123e4567-e89b-12d3-a456-426614174002",
    "section": "A",
    "academicYear": "2024-2025",
    "entries": [
      {
        "dayOfWeek": "MONDAY",
        "startTime": "09:00:00",
        "endTime": "10:00:00",
        "subjectId": "123e4567-e89b-12d3-a456-426614174003",
        "subjectName": "Mathematics",
        "teacherId": "123e4567-e89b-12d3-a456-426614174004",
        "teacherName": "John Doe",
        "roomNumber": "101"
      }
    ]
  }'
```

### 2. Create Notice
```bash
curl -X POST http://localhost:3013/api/v1/utils/notice/create \
  -H "Content-Type: application/json" \
  -H "X-User-Id: 123e4567-e89b-12d3-a456-426614174000" \
  -H "X-User-Name: Admin User" \
  -d '{
    "schoolId": "123e4567-e89b-12d3-a456-426614174001",
    "title": "School Holiday",
    "content": "School will remain closed on 15th January.",
    "noticeType": "HOLIDAY",
    "targetAudience": "ALL",
    "publishDate": "2024-01-10",
    "priority": "HIGH",
    "sendNotification": true
  }'
```

### 3. Generate Admit Card
```bash
curl -X POST http://localhost:3013/api/v1/utils/exam/admit-card/generate \
  -H "Content-Type: application/json" \
  -H "X-User-Id: 123e4567-e89b-12d3-a456-426614174000" \
  -d '{
    "schoolId": "123e4567-e89b-12d3-a456-426614174001",
    "examId": "123e4567-e89b-12d3-a456-426614174010",
    "studentId": "123e4567-e89b-12d3-a456-426614174011",
    "includeQRCode": true,
    "includeBarcode": true
  }'
```

## 🔧 Common Issues

### Issue: Database Connection Failed
**Solution**: Ensure PostgreSQL is running and credentials are correct.
```bash
# Check PostgreSQL status
sudo systemctl status postgresql

# Start PostgreSQL
sudo systemctl start postgresql
```

### Issue: Port 3013 Already in Use
**Solution**: Change port in `application.properties`:
```properties
server.port=3014
```

### Issue: Feign Client Connection Refused
**Solution**: Ensure dependent services are running:
- Student-Service (8082)
- Exam-Service (8086)
- Fee-Service (8087)
- Attendance-Service (8088)
- School-Service (8083)
- Notification-Service (8089)

## 📚 API Endpoints Summary

### Timetable (4 endpoints)
- `POST /api/v1/utils/timetable/generate` - Generate timetable
- `GET /api/v1/utils/timetable/class/{classId}` - Get class timetable
- `GET /api/v1/utils/timetable/teacher/{teacherId}` - Get teacher timetable
- `GET /api/v1/utils/timetable/{classId}/download` - Download timetable

### Documents (11 endpoints)
- `POST /api/v1/utils/exam/admit-card/generate` - Generate admit card
- `POST /api/v1/utils/fees/slip/generate` - Generate fee slip
- `POST /api/v1/utils/id-card/generate` - Generate ID card
- `POST /api/v1/utils/result/generate` - Generate report card
- `POST /api/v1/utils/attendance/export` - Export attendance
- `GET /api/v1/utils/documents/{documentId}/download` - Download document
- Plus 5 specific download endpoints

### Notices (7 endpoints)
- `POST /api/v1/utils/notice/create` - Create notice
- `PUT /api/v1/utils/notice/{noticeId}` - Update notice
- `GET /api/v1/utils/notice/{noticeId}` - Get notice
- `GET /api/v1/utils/notice/active` - Get active notices
- `GET /api/v1/utils/notice/audience` - Get notices by audience
- `DELETE /api/v1/utils/notice/{noticeId}` - Delete notice
- `GET /api/v1/utils/notice/{noticeId}/download` - Download notice

## 🎯 Next Steps

1. ✅ Service is running on port 3013
2. ✅ Swagger UI available at http://localhost:3013/swagger-ui.html
3. ✅ Test APIs using Postman or curl
4. ✅ Integrate with frontend dashboards
5. ✅ Configure production settings

## 📞 Support

For detailed documentation, see `README.md`
For sample requests, see `SAMPLE-REQUESTS.json`
For completion report, see `SERVICE-COMPLETION-REPORT.md`

Happy coding! 🎉
