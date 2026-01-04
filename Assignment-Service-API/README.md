# 🎓 Assignment Service API

A comprehensive Spring Boot microservice for managing school assignments and submissions with role-based access control, file uploads, and real-time status tracking.

---

## 📋 Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Technology Stack](#technology-stack)
- [Architecture](#architecture)
- [Getting Started](#getting-started)
- [API Endpoints](#api-endpoints)
- [Role-Based Access](#role-based-access)
- [File Upload](#file-upload)
- [Configuration](#configuration)
- [Testing](#testing)

---

## 🎯 Overview

The Assignment Service API is a production-ready microservice that handles:
- Assignment creation and management by teachers
- Student submission tracking
- Automated grading workflows
- File attachments for assignments and submissions
- Role-based access control
- Integration with User Service via Feign Client

---

## ✨ Features

### Core Features
- ✅ **Assignment Management** - Create, update, delete, and publish assignments
- ✅ **Submission Tracking** - Students can submit assignments with text and files
- ✅ **Grading System** - Teachers can grade submissions with remarks
- ✅ **File Upload** - Support for local storage and AWS S3
- ✅ **Status Tracking** - DRAFT/PUBLISHED for assignments, PENDING/SUBMITTED/GRADED for submissions
- ✅ **Search & Filter** - Advanced search by title, class, status
- ✅ **Pagination** - All list endpoints support pagination and sorting

### Security Features
- ✅ **JWT Authentication** - Secure token-based authentication
- ✅ **Role-Based Authorization** - Custom @AllowedRoles annotation
- ✅ **School Hierarchy** - Multi-school support with data isolation
- ✅ **Access Control** - Teachers can only manage their assignments

### Integration Features
- ✅ **Feign Client** - Integration with User Service
- ✅ **Swagger/OpenAPI** - Interactive API documentation
- ✅ **Global Exception Handling** - Consistent error responses
- ✅ **Validation** - Comprehensive input validation

---

## 🛠 Technology Stack

| Technology | Version | Purpose |
|------------|---------|---------|
| Java | 17 | Programming Language |
| Spring Boot | 4.0.0 | Framework |
| Spring Security | 4.0.0 | Authentication & Authorization |
| Spring Data JPA | 4.0.0 | Data Persistence |
| PostgreSQL | 12+ | Database |
| OpenFeign | Latest | Microservices Communication |
| ModelMapper | 3.1.1 | DTO Mapping |
| JWT | 0.11.5 | Token Authentication |
| Swagger/OpenAPI | 2.2.0 | API Documentation |
| AWS SDK | 1.12.529 | S3 File Storage (Optional) |
| Lombok | Latest | Boilerplate Reduction |
| JUnit 5 | Latest | Testing |

---

## 🏗 Architecture

### MVC Pattern
```
Controller → Service → Repository → Entity
     ↓          ↓
   DTO      Business Logic
```

### Microservices Communication
```
Assignment Service ←→ User Service (via Feign)
       ↓
   PostgreSQL
       ↓
 File Storage (Local/S3)
```

### Security Flow
```
Request → JWT Filter → Role Check → Controller → Service → Repository
```

---

## 🚀 Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- PostgreSQL 12+
- User Service running (for Feign client)

### Installation

1. **Clone the repository**
```bash
cd Backend/Assignment-Service-API
```

2. **Create database**
```sql
CREATE DATABASE assignment_db;
```

3. **Configure application**
Edit `src/main/resources/application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/assignment_db
    username: your_username
    password: your_password

jwt:
  secret: your-secret-key-here

user:
  service:
    url: http://localhost:8081
```

4. **Build the project**
```bash
mvn clean install
```

5. **Run the application**
```bash
mvn spring-boot:run
```

6. **Access Swagger UI**
```
http://localhost:8088/swagger-ui.html
```

---

## 📡 API Endpoints

### Assignment Endpoints

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | `/api/v1/assignments` | Create assignment | Teacher, School Admin |
| PUT | `/api/v1/assignments/{id}` | Update assignment | Teacher (owner), Admin |
| DELETE | `/api/v1/assignments/{id}` | Delete assignment | Teacher (owner), Admin |
| PATCH | `/api/v1/assignments/{id}/publish` | Publish assignment | Teacher (owner), Admin |
| GET | `/api/v1/assignments/{id}` | Get assignment details | All authenticated |
| GET | `/api/v1/assignments/class/{classId}` | List by class | Teacher, Student, Admin |
| GET | `/api/v1/assignments/teacher/{teacherId}` | List by teacher | Teacher (own), Admin |
| GET | `/api/v1/assignments/search` | Search assignments | Teacher, Admin |

### Submission Endpoints

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | `/api/v1/assignments/{id}/submit` | Submit assignment | Student |
| PUT | `/api/v1/submissions/{id}/update` | Update submission | Student (owner) |
| PATCH | `/api/v1/submissions/{id}/grade` | Grade submission | Teacher, Admin |
| GET | `/api/v1/submissions/{id}` | Get submission | Student (owner), Teacher, Admin |
| GET | `/api/v1/submissions/assignment/{assignmentId}` | List by assignment | Teacher, Admin |
| GET | `/api/v1/submissions/student/{studentId}` | List by student | Student (own), Parent, Teacher, Admin |

### Example Requests

**Create Assignment**
```bash
curl -X POST http://localhost:8088/api/v1/assignments \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: multipart/form-data" \
  -F "title=Math Homework" \
  -F "description=Complete exercises 1-10" \
  -F "dueDate=2024-12-31T23:59:59" \
  -F "classId=uuid-here" \
  -F "subjectId=uuid-here" \
  -F "schoolId=uuid-here" \
  -F "attachment=@homework.pdf"
```

**Submit Assignment**
```bash
curl -X POST http://localhost:8088/api/v1/assignments/{assignmentId}/submit \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: multipart/form-data" \
  -F "submissionText=Here is my completed homework" \
  -F "file=@my_submission.pdf"
```

**Grade Submission**
```bash
curl -X PATCH http://localhost:8088/api/v1/submissions/{submissionId}/grade \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "grade": 95.5,
    "remarks": "Excellent work! Well done."
  }'
```

---

## 🔐 Role-Based Access

### Access Matrix

| Role | Create Assignment | Submit Assignment | Grade Submission | View All |
|------|-------------------|-------------------|------------------|----------|
| **Teacher** | ✅ Own classes | ❌ | ✅ Own assignments | ✅ Own classes |
| **Student** | ❌ | ✅ Assigned | ❌ | ✅ Own submissions |
| **Parent** | ❌ | ❌ | ❌ | ✅ Child's only |
| **School Admin** | ✅ School | ❌ | ✅ School | ✅ School |
| **Super Admin** | ❌ | ❌ | ❌ | ✅ Meta-level |

### Custom Annotation

```java
@AllowedRoles({UserRole.TEACHER, UserRole.SCHOOL_ADMIN})
@PostMapping
public ResponseEntity<AssignmentResponse> createAssignment(...) {
    // Only teachers and school admins can access
}
```

---

## 📁 File Upload

### Local Storage

Files are stored in: `./uploads/assignments/attachments/`

**Configuration:**
```yaml
file:
  upload-dir: ./uploads/assignments/attachments
  max-size: 10485760  # 10MB
```

### AWS S3 Storage (Optional)

**Configuration:**
```yaml
aws:
  s3:
    bucket: school-assignments-bucket
    region: us-east-1
    access-key: ${AWS_ACCESS_KEY}
    secret-key: ${AWS_SECRET_KEY}
```

**Supported File Types:**
- Documents: PDF, DOC, DOCX, TXT
- Images: JPG, JPEG, PNG, GIF
- Archives: ZIP, RAR
- Max Size: 10MB

---

## ⚙️ Configuration

### Database Configuration

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/assignment_db
    username: postgres
    password: postgres
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
```

### JWT Configuration

```yaml
jwt:
  secret: your-secret-key-here-make-it-at-least-256-bits-long
```

### File Upload Configuration

```yaml
spring:
  servlet:
    multipart:
      max-file-size: 10MB
      max-request-size: 10MB
```

### Feign Client Configuration

```yaml
user:
  service:
    url: http://localhost:8081
```

---

## 🧪 Testing

### Run Tests

```bash
mvn test
```

### Test Coverage

- Unit Tests: Service layer
- Integration Tests: Controller layer
- Repository Tests: Database queries

### Example Test

```java
@Test
void testCreateAssignment() {
    CreateAssignmentRequest request = new CreateAssignmentRequest();
    request.setTitle("Math Homework");
    request.setDueDate(LocalDateTime.now().plusDays(7));
    
    AssignmentResponse response = assignmentService.createAssignment(request, teacherId);
    
    assertNotNull(response);
    assertEquals("Math Homework", response.getTitle());
}
```

---

## 📊 Database Schema

### assignments Table

```sql
CREATE TABLE assignments (
    id UUID PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    due_date TIMESTAMP NOT NULL,
    created_by_teacher_id UUID NOT NULL,
    class_id UUID NOT NULL,
    subject_id UUID NOT NULL,
    school_id UUID NOT NULL,
    attachment_url VARCHAR(500),
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP
);
```

### assignment_submissions Table

```sql
CREATE TABLE assignment_submissions (
    id UUID PRIMARY KEY,
    assignment_id UUID NOT NULL,
    student_id UUID NOT NULL,
    submission_text TEXT,
    file_url VARCHAR(500),
    submitted_at TIMESTAMP,
    graded_at TIMESTAMP,
    grade DOUBLE PRECISION,
    remarks TEXT,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    UNIQUE (assignment_id, student_id)
);
```

---

## 🔍 Troubleshooting

### Common Issues

**Issue**: Port 8088 already in use
**Solution**: Change port in `application.yml`
```yaml
server:
  port: 8089
```

**Issue**: Database connection failed
**Solution**: Verify PostgreSQL is running and credentials are correct

**Issue**: File upload fails
**Solution**: Check file size limits and upload directory permissions

**Issue**: Feign client connection refused
**Solution**: Ensure User Service is running on configured port

---

## 📚 Documentation

- **Swagger UI**: http://localhost:8088/swagger-ui.html
- **API Docs**: http://localhost:8088/v3/api-docs
- **Health Check**: http://localhost:8088/actuator/health

---

## 🎯 Future Enhancements

- [ ] Real-time notifications for new assignments
- [ ] Plagiarism detection for submissions
- [ ] Bulk assignment creation
- [ ] Assignment templates
- [ ] Analytics dashboard
- [ ] Mobile app support
- [ ] Email notifications
- [ ] Calendar integration

---

## 📝 License

This project is part of the MergeERP School Management System.

---

## 👥 Support

For support, email support@mergeerp.com or create an issue in the repository.

---

## 🎉 Status

**Version**: 1.0.0
**Status**: ✅ Production Ready (Architecture Complete)
**Last Updated**: December 2024

---

**Built with ❤️ using Spring Boot**
