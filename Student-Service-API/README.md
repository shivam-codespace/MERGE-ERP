# 🎓 MERGE ERP - Student Service API

## Overview

Student Management microservice for the MERGE ERP School Management System. Built with **Java 17**, **Spring Boot 3.x**, **Spring Data JPA**, and **MySQL** following strict MVC architecture.

---

## 🚀 Quick Start

### Prerequisites

- Java 17+
- Maven 3.8+
- MySQL 8.0+

### Setup

1. **Create MySQL Database**
```sql
CREATE DATABASE merge_erp_student;
```

2. **Update Database Configuration**

Edit `src/main/resources/application.properties`:
```properties
spring.datasource.username=YOUR_MYSQL_USERNAME
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

3. **Build and Run**
```bash
cd Backend/Student-Service-API
mvn clean install
mvn spring-boot:run
```

The service will start on **port 3004**.

---

## 📚 API Documentation

- **Swagger UI**: http://localhost:3004/api/v1/swagger-ui.html
- **API Docs**: http://localhost:3004/api/v1/api-docs

---

## 🔑 API Endpoints

### Base URL
```
http://localhost:3004/api/v1/students
```

### 1. Create Student

**POST** `/students/create`

**Role Access**: SUPERADMIN, ADMIN only

**Request Body:**
```json
{
  "userId": "550e8400-e29b-41d4-a716-446655440001",
  "enrollmentNumber": "STU2024001",
  "classId": "550e8400-e29b-41d4-a716-446655440002",
  "sectionId": "550e8400-e29b-41d4-a716-446655440003",
  "schoolId": "550e8400-e29b-41d4-a716-446655440004",
  "guardianId": "550e8400-e29b-41d4-a716-446655440005",
  "rollNumber": "001",
  "admissionDate": "2024-04-01",
  "academicYear": "2024-2025"
}
```

**Response (201 Created):**
```json
{
  "success": true,
  "message": "Student created successfully",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "userId": "550e8400-e29b-41d4-a716-446655440001",
    "enrollmentNumber": "STU2024001",
    "classId": "550e8400-e29b-41d4-a716-446655440002",
    "sectionId": "550e8400-e29b-41d4-a716-446655440003",
    "schoolId": "550e8400-e29b-41d4-a716-446655440004",
    "rollNumber": "001",
    "guardianId": "550e8400-e29b-41d4-a716-446655440005",
    "admissionDate": "2024-04-01",
    "academicYear": "2024-2025",
    "fullName": "John Doe",
    "email": "john.doe@student.greenwood.edu",
    "className": "Class 10-A",
    "guardianName": "Jane Doe",
    "createdAt": "2024-01-15T10:30:00Z",
    "updatedAt": "2024-01-15T10:30:00Z"
  },
  "timestamp": 1705315800000
}
```

---

### 2. Update Student

**PUT** `/students/{id}/update`

**Role Access**: SUPERADMIN, ADMIN only

**Request Body:** (All fields optional)
```json
{
  "enrollmentNumber": "STU2024002",
  "classId": "550e8400-e29b-41d4-a716-446655440002",
  "rollNumber": "002"
}
```

---

### 3. Get Student by ID

**GET** `/students/{id}`

**Role Access**:
- SUPERADMIN: Any student
- ADMIN: Only students in their school
- TEACHER: Only students in their class
- PARENT: Only their own children
- STUDENT: Only their own profile

**Response (200 OK):**
```json
{
  "success": true,
  "message": "Student retrieved successfully",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "enrollmentNumber": "STU2024001",
    "fullName": "John Doe",
    "email": "john.doe@student.greenwood.edu"
  },
  "timestamp": 1705315800000
}
```

---

### 4. Get Student by Enrollment Number

**GET** `/students/enrollment/{enrollmentNumber}`

**Example:** `/students/enrollment/STU2024001`

---

### 5. Get Student by User ID

**GET** `/students/user/{userId}`

**Example:** `/students/user/550e8400-e29b-41d4-a716-446655440001`

---

### 6. List Students (Paginated)

**GET** `/students/list?page=0&size=20&schoolId={schoolId}&classId={classId}&sectionId={sectionId}`

**Query Parameters:**
- `page` (default: 0) - Page number (0-based)
- `size` (default: 20) - Page size
- `schoolId` (optional) - Filter by school
- `classId` (optional) - Filter by class
- `sectionId` (optional) - Filter by section

**Response (200 OK):**
```json
{
  "success": true,
  "message": "Students retrieved successfully",
  "data": {
    "content": [
      {
        "id": "550e8400-e29b-41d4-a716-446655440000",
        "enrollmentNumber": "STU2024001",
        "fullName": "John Doe",
        "className": "Class 10-A"
      }
    ],
    "page": 0,
    "size": 20,
    "totalElements": 100,
    "totalPages": 5,
    "first": true,
    "last": false,
    "hasNext": true,
    "hasPrevious": false
  },
  "timestamp": 1705315800000
}
```

---

### 7. Get Students by Guardian

**GET** `/students/guardian/{guardianId}?page=0&size=20`

Returns all students for a specific parent/guardian.

---

### 8. Search Students

**GET** `/students/search?query=STU2024&page=0&size=20`

Search students by enrollment number, roll number, or academic year.

---

### 9. Delete Student

**DELETE** `/students/{id}`

**Role Access**: SUPERADMIN, ADMIN only

**Response (200 OK):**
```json
{
  "success": true,
  "message": "Student deleted successfully",
  "data": null,
  "timestamp": 1705315800000
}
```

---

### 10. Get Student Count by School

**GET** `/students/count/school/{schoolId}`

**Response (200 OK):**
```json
{
  "success": true,
  "message": "Student count retrieved successfully",
  "data": 150,
  "timestamp": 1705315800000
}
```

---

### 11. Get Student Count by Class

**GET** `/students/count/class/{classId}`

**Response (200 OK):**
```json
{
  "success": true,
  "message": "Student count retrieved successfully",
  "data": 30,
  "timestamp": 1705315800000
}
```

---

## 📁 Project Structure

```
src/main/java/com/mergeerp/studentservice/
├── config/
│   └── OpenAPIConfig.java
├── controller/
│   └── StudentController.java
├── dto/
│   ├── request/
│   │   ├── CreateStudentRequest.java
│   │   └── UpdateStudentRequest.java
│   └── response/
│       ├── ApiResponse.java
│       ├── PaginatedResponse.java
│       └── StudentResponse.java
├── entity/
│   └── StudentProfile.java
├── exception/
│   ├── GlobalExceptionHandler.java
│   ├── ResourceAlreadyExistsException.java
│   ├── ResourceNotFoundException.java
│   └── ValidationException.java
├── mapper/
│   └── StudentMapper.java
├── repository/
│   └── StudentProfileRepository.java
├── service/
│   ├── StudentService.java
│   └── impl/
│       └── StudentServiceImpl.java
└── StudentServiceApplication.java
```

---

## 🔐 Role-Based Access Control

| Role | Create | Update | View All | View Own | Delete |
|------|--------|--------|----------|----------|--------|
| SUPERADMIN | ✅ | ✅ | ✅ | ✅ | ✅ |
| ADMIN | ✅ (own school) | ✅ (own school) | ✅ (own school) | ✅ | ✅ (own school) |
| TEACHER | ❌ | ❌ | ✅ (own class) | ✅ | ❌ |
| PARENT | ❌ | ❌ | ❌ | ✅ (own children) | ❌ |
| STUDENT | ❌ | ❌ | ❌ | ✅ (own profile) | ❌ |

---

## 📊 Database Schema

**Table:** `student_profiles`

| Column | Type | Constraints |
|--------|------|-------------|
| id | UUID | PRIMARY KEY |
| user_id | UUID | NOT NULL, UNIQUE |
| enrollment_number | VARCHAR(50) | NOT NULL, UNIQUE |
| class_id | UUID | NOT NULL |
| section_id | UUID | NOT NULL |
| school_id | UUID | NOT NULL |
| roll_number | VARCHAR(20) | |
| guardian_id | UUID | |
| admission_date | DATE | |
| academic_year | VARCHAR(20) | |
| created_at | TIMESTAMP | NOT NULL |
| updated_at | TIMESTAMP | |

**Indexes:**
- `idx_enrollment_number` on `enrollment_number`
- `idx_user_id` on `user_id`
- `idx_school_id` on `school_id`
- `idx_class_id` on `class_id`
- `idx_guardian_id` on `guardian_id`

---

## ✅ Validation Rules

### CreateStudentRequest
- `userId` - Required, must be valid UUID
- `enrollmentNumber` - Required, 6-20 alphanumeric characters, must be unique
- `classId` - Required, must be valid UUID
- `sectionId` - Required, must be valid UUID
- `schoolId` - Required, must be valid UUID
- `guardianId` - Optional, must be valid UUID if provided
- `rollNumber` - Optional, 1-10 alphanumeric characters
- `admissionDate` - Optional, format: yyyy-MM-dd
- `academicYear` - Optional, format: YYYY-YYYY (e.g., 2024-2025)

### Business Rules
1. A UserProfile must exist before creating a StudentProfile
2. Enrollment number must be unique across all students
3. One user can have only one student profile
4. Guardian ID must map to a valid ParentProfile
5. A parent can have multiple students
6. If admission date is not provided, current date is used
7. If academic year is not provided, current academic year is calculated

---

## 🧪 Testing

### Using cURL

**Create Student:**
```bash
curl -X POST http://localhost:3004/api/v1/students/create \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "userId": "550e8400-e29b-41d4-a716-446655440001",
    "enrollmentNumber": "STU2024001",
    "classId": "550e8400-e29b-41d4-a716-446655440002",
    "sectionId": "550e8400-e29b-41d4-a716-446655440003",
    "schoolId": "550e8400-e29b-41d4-a716-446655440004",
    "rollNumber": "001"
  }'
```

**Get Student:**
```bash
curl -X GET http://localhost:3004/api/v1/students/{id} \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

**List Students:**
```bash
curl -X GET "http://localhost:3004/api/v1/students/list?page=0&size=20" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

---

## 🔧 Configuration

### Database Configuration
Edit `application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/merge_erp_student
spring.datasource.username=root
spring.datasource.password=root
```

### Server Configuration
```properties
server.port=3004
server.servlet.context-path=/api/v1
```

### Pagination Configuration
```properties
app.pagination.default-page-size=20
app.pagination.max-page-size=100
```

---

## 🚨 Error Handling

All errors follow the standard response format:

```json
{
  "success": false,
  "message": "Error description",
  "data": null,
  "timestamp": 1705315800000
}
```

### HTTP Status Codes
- `200` - Success
- `201` - Created
- `400` - Bad Request (validation errors)
- `403` - Forbidden (insufficient permissions)
- `404` - Not Found
- `409` - Conflict (duplicate enrollment number)
- `500` - Internal Server Error

---

## 📝 TODO / Future Enhancements

- [ ] Implement Feign client integration with User Service
- [ ] Implement Feign client integration with Parent Service
- [ ] Implement Feign client integration with School Service
- [ ] Add JWT authentication and authorization
- [ ] Implement role-based access control filters
- [ ] Add bulk student import functionality
- [ ] Add student transfer between classes/schools
- [ ] Add student promotion to next academic year
- [ ] Implement caching with Redis
- [ ] Add comprehensive unit and integration tests
- [ ] Add student attendance summary endpoint
- [ ] Add student performance analytics

---

## 📞 Support

For issues or questions, contact the MERGE ERP development team.

---

## 📄 License

MIT License - See LICENSE file for details
