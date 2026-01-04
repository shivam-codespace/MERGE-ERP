# Utils-Service-API

Comprehensive utility service for MergeERP providing document generation, timetable management, and notice creation.

## Features

### 1. Timetable Management
- Generate class/teacher/student timetables
- Automatic clash detection (teacher, room, student)
- Export in PDF/Excel formats
- Support for multiple academic years and semesters

### 2. Exam/Admit Card Generation
- Generate exam admit cards with QR/Barcode
- Include student info, exam schedule, school details
- Bulk generation for entire class
- Dashboard integration

### 3. Fee Slip Generation
- Generate fee slips with payment breakdown
- Include pending fees and late fees
- QR code for payment verification
- Support for bulk generation

### 4. Attendance Export
- Export attendance per student/class/month
- Available in Excel/PDF formats
- Include attendance percentage and charts
- Customizable date ranges

### 5. Student ID Card Generation
- Generate PDF ID cards with photo
- QR/Barcode for verification
- Bulk generation for classes/school
- Customizable templates

### 6. Result/Report Card Generation
- Generate PDF report cards with marks/grades
- Include teacher comments and remarks
- Previous term comparison
- Bulk generation per class

### 7. Notice Management
- Create notices for holidays, exams, events
- Schedule future notices
- Target specific audiences (students, teachers, parents)
- Push notifications integration

## Technology Stack

- **Java**: 17
- **Spring Boot**: 3.2.0
- **Database**: PostgreSQL
- **PDF Generation**: iText 8
- **Excel Generation**: Apache POI 5.2.5
- **QR Code**: ZXing 3.5.3
- **Barcode**: Barcode4J 2.1
- **API Documentation**: Swagger/OpenAPI 3
- **Security**: Spring Security + JWT

## API Endpoints

### Timetable APIs
```
POST   /api/v1/utils/timetable/generate
GET    /api/v1/utils/timetable/class/{classId}
GET    /api/v1/utils/timetable/teacher/{teacherId}
GET    /api/v1/utils/timetable/{classId}/download
```

### Document Generation APIs
```
POST   /api/v1/utils/exam/admit-card/generate
POST   /api/v1/utils/fees/slip/generate
POST   /api/v1/utils/id-card/generate
POST   /api/v1/utils/result/generate
POST   /api/v1/utils/attendance/export
GET    /api/v1/utils/documents/{documentId}/download
```

### Notice APIs
```
POST   /api/v1/utils/notice/create
PUT    /api/v1/utils/notice/{noticeId}
GET    /api/v1/utils/notice/{noticeId}
GET    /api/v1/utils/notice/active
GET    /api/v1/utils/notice/audience
DELETE /api/v1/utils/notice/{noticeId}
GET    /api/v1/utils/notice/{noticeId}/download
```

## Setup Instructions

### Prerequisites
- Java 17 or higher
- PostgreSQL 14 or higher
- Maven 3.8+

### Database Setup
```sql
CREATE DATABASE utils_db;
```

### Configuration
Update `application.properties` with your database credentials:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/utils_db
spring.datasource.username=your_username
spring.datasource.password=your_password
```

### Build and Run
```bash
# Build
mvn clean install

# Run
mvn spring-boot:run

# Or run the JAR
java -jar target/utils-service-1.0.0.jar
```

The service will start on port **3013**.

## API Documentation

Access Swagger UI at: `http://localhost:3013/swagger-ui.html`

## Sample Requests

### 1. Generate Timetable
```json
POST /api/v1/utils/timetable/generate
Headers:
  X-User-Id: <uuid>
  X-User-Role: SCHOOL_ADMIN

{
  "schoolId": "uuid-here",
  "classId": "uuid-here",
  "section": "A",
  "academicYear": "2024-2025",
  "semester": "1",
  "entries": [
    {
      "dayOfWeek": "MONDAY",
      "startTime": "09:00:00",
      "endTime": "10:00:00",
      "subjectId": "uuid-here",
      "subjectName": "Mathematics",
      "teacherId": "uuid-here",
      "teacherName": "John Doe",
      "roomNumber": "101"
    }
  ]
}
```

### 2. Generate Admit Card
```json
POST /api/v1/utils/exam/admit-card/generate
Headers:
  X-User-Id: <uuid>

{
  "schoolId": "uuid-here",
  "examId": "uuid-here",
  "studentId": "uuid-here",
  "includeQRCode": true,
  "includeBarcode": true,
  "includePhoto": true
}
```

### 3. Generate Fee Slip
```json
POST /api/v1/utils/fees/slip/generate
Headers:
  X-User-Id: <uuid>

{
  "schoolId": "uuid-here",
  "studentId": "uuid-here",
  "academicYear": "2024-2025",
  "month": "JANUARY",
  "includePendingFees": true,
  "includeLateFees": false,
  "includeQRCode": true,
  "format": "PDF"
}
```

### 4. Create Notice
```json
POST /api/v1/utils/notice/create
Headers:
  X-User-Id: <uuid>
  X-User-Name: Admin Name

{
  "schoolId": "uuid-here",
  "title": "School Holiday Notice",
  "content": "School will remain closed on 15th January due to public holiday.",
  "noticeType": "HOLIDAY",
  "targetAudience": "ALL",
  "publishDate": "2024-01-10",
  "expiryDate": "2024-01-16",
  "priority": "HIGH",
  "sendNotification": true
}
```

### 5. Export Attendance
```json
POST /api/v1/utils/attendance/export
Headers:
  X-User-Id: <uuid>

{
  "schoolId": "uuid-here",
  "studentId": "uuid-here",
  "startDate": "2024-01-01",
  "endDate": "2024-01-31",
  "format": "EXCEL",
  "includePercentage": true,
  "includeCharts": false,
  "includeRemarks": true
}
```

## Role-Based Access Control

| Role | Timetable | Documents | Notices |
|------|-----------|-----------|---------|
| SUPER_ADMIN | ✅ All | ✅ All | ✅ All |
| SCHOOL_ADMIN | ✅ School | ✅ School | ✅ School |
| TEACHER | 👁️ View | 👁️ View | 👁️ View |
| STUDENT | 👁️ Own | 👁️ Own | 👁️ View |
| PARENT | 👁️ Child | 👁️ Child | 👁️ View |

## Database Schema

### timetables
```sql
CREATE TABLE timetables (
    id UUID PRIMARY KEY,
    school_id UUID NOT NULL,
    class_id UUID NOT NULL,
    section VARCHAR(10),
    day_of_week VARCHAR(20) NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    subject_id UUID NOT NULL,
    subject_name VARCHAR(100),
    teacher_id UUID NOT NULL,
    teacher_name VARCHAR(100),
    room_number VARCHAR(50),
    academic_year VARCHAR(20) NOT NULL,
    semester VARCHAR(10),
    status VARCHAR(20) DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP
);
```

### generated_documents
```sql
CREATE TABLE generated_documents (
    id UUID PRIMARY KEY,
    school_id UUID NOT NULL,
    document_type VARCHAR(50) NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    file_format VARCHAR(10),
    student_id UUID,
    class_id UUID,
    exam_id UUID,
    generated_by UUID,
    file_size BIGINT,
    status VARCHAR(20) DEFAULT 'GENERATED',
    created_at TIMESTAMP NOT NULL,
    expires_at TIMESTAMP
);
```

### notices
```sql
CREATE TABLE notices (
    id UUID PRIMARY KEY,
    school_id UUID NOT NULL,
    title VARCHAR(255) NOT NULL,
    content TEXT,
    notice_type VARCHAR(50) NOT NULL,
    target_audience VARCHAR(50) NOT NULL,
    target_class_id UUID,
    target_section VARCHAR(10),
    publish_date DATE NOT NULL,
    expiry_date DATE,
    attachment_url VARCHAR(500),
    created_by UUID NOT NULL,
    created_by_name VARCHAR(100),
    priority VARCHAR(20) DEFAULT 'NORMAL',
    status VARCHAR(20) DEFAULT 'DRAFT',
    send_notification BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP
);
```

## Integration with Other Services

### Required Services
- **Student-Service**: Student information
- **Exam-Service**: Exam schedules and results
- **Fee-Service**: Fee structures and payments
- **Attendance-Service**: Attendance records
- **School-Service**: School and class information
- **Notification-Service**: Push notifications

### Feign Client Configuration
All service URLs are configured in `application.properties`:
```properties
student.service.url=http://localhost:8082
exam.service.url=http://localhost:8086
fee.service.url=http://localhost:8087
attendance.service.url=http://localhost:8088
school.service.url=http://localhost:8083
notification.service.url=http://localhost:8089
```

## Document Storage

Generated documents are stored in the file system:
```properties
document.storage.path=./documents
```

Documents are automatically cleaned up after expiration (configurable per document type).

## Error Handling

All errors return a standard error response:
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/v1/utils/timetable/generate"
}
```

## Testing

Run tests:
```bash
mvn test
```

## Production Deployment

1. Update JWT secret in production
2. Configure proper database credentials
3. Set up file storage with proper permissions
4. Configure CORS for production domains
5. Enable HTTPS
6. Set up monitoring and logging

## Support

For issues and questions, contact: support@mergeerp.com

## License

MIT License - See LICENSE file for details
