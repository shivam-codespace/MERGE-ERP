# 👨‍🏫 MERGE ERP - Teacher Service API

## Overview

Teacher Management microservice for the MERGE ERP School Management System. Built with **Java 17**, **Spring Boot 3.x**, **Spring Security**, **JWT Authentication**, **MapStruct**, and **MySQL** following strict MVC architecture with role-based access control.

---

## 🚀 Quick Start

### Prerequisites

- Java 17+
- Maven 3.8+
- MySQL 8.0+

### Setup

1. **Create MySQL Database**
```sql
CREATE DATABASE merge_erp_teacher;
```

2. **Update Database Configuration**

Edit `src/main/resources/application.properties`:
```properties
spring.datasource.username=YOUR_MYSQL_USERNAME
spring.datasource.password=YOUR_MYSQL_PASSWORD
jwt.secret=YOUR_JWT_SECRET_KEY
```

3. **Build and Run**
```bash
cd Backend/Teacher-Service-API
mvn clean install
mvn spring-boot:run
```

The service will start on **port 3005**.

---

## 📚 API Documentation

- **Swagger UI**: http://localhost:3005/api/v1/swagger-ui.html
- **API Docs**: http://localhost:3005/api/v1/api-docs

---

## 🔐 Role-Based Access Control

### Role Hierarchy

| Role | Create Teacher | Update Teacher | View Teachers | Delete Teacher | Dashboard |
|------|----------------|----------------|---------------|----------------|-----------|
| **SUPER_ADMIN** | ❌ | ✅ (All) | ✅ (All) | ✅ (All) | ❌ |
| **SCHOOL_ADMIN** | ✅ (Own school) | ✅ (Own school) | ✅ (Own school) | ✅ (Own school) | ❌ |
| **TEACHER** | ❌ | ✅ (Own profile) | ❌ | ❌ | ✅ (Own) |

### Business Rules

1. **Super Admin** → Cannot create teachers (only School Admin can)
2. **School Admin** → Creates teachers for their assigned school only
3. **Teacher** → Can only update own profile and view own dashboard
4. **School Admin** → Manages teachers ONLY in their school
5. **Super Admin** → Can view all teachers across all schools

---

## 🔑 API Endpoints

### Base URL
```
http://localhost:3005/api/v1/teachers
```

### 1. Create Teacher Account

**POST** `/teachers`

**Role Access**: `ROLE_SCHOOL_ADMIN` only

**Headers**:
```
Authorization: Bearer <JWT_TOKEN>
Content-Type: application/json
```

**Request Body**:
```json
{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@school.com",
  "phone": "+1234567890",
  "gender": "MALE",
  "dob": "1985-05-15",
  "schoolId": "550e8400-e29b-41d4-a716-446655440000",
  "subjectSpecialization": "Mathematics, Physics",
  "joinDate": "2024-01-15",
  "profileImageUrl": "https://example.com/profile.jpg"
}
```

**Response (201 Created)**:
```json
{
  "success": true,
  "message": "Teacher created successfully",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440001",
    "firstName": "John",
    "lastName": "Doe",
    "fullName": "John Doe",
    "email": "john.doe@school.com",
    "phone": "+1234567890",
    "gender": "MALE",
    "teacherCode": "TCH202400001",
    "status": "ACTIVE",
    "schoolId": "550e8400-e29b-41d4-a716-446655440000",
    "createdAt": "2024-01-15T10:30:00Z"
  },
  "timestamp": 1705315800000
}
```

---

### 2. Get Teacher by ID

**GET** `/teachers/{teacherId}`

**Role Access**: 
- `ROLE_SUPER_ADMIN` → Any teacher
- `ROLE_SCHOOL_ADMIN` → Only teachers in their school
- `ROLE_TEACHER` → Only own profile

**Response (200 OK)**:
```json
{
  "success": true,
  "message": "Teacher retrieved successfully",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440001",
    "fullName": "John Doe",
    "email": "john.doe@school.com",
    "teacherCode": "TCH202400001",
    "status": "ACTIVE"
  },
  "timestamp": 1705315800000
}
```

---

### 3. List All Teachers

**GET** `/teachers?page=0&size=20&schoolId={schoolId}&status={status}&subject={subject}&search={search}`

**Role Access**: 
- `ROLE_SUPER_ADMIN` → All teachers
- `ROLE_SCHOOL_ADMIN` → Only teachers in their school
- `ROLE_TEACHER` → Forbidden

**Query Parameters**:
- `page` (default: 0) - Page number
- `size` (default: 20) - Page size
- `schoolId` (optional, SUPER_ADMIN only) - Filter by school
- `status` (optional) - Filter by status (ACTIVE, INACTIVE, SUSPENDED, DELETED)
- `subject` (optional) - Filter by subject specialization
- `search` (optional) - Search by name/email/phone/teacher code

**Response (200 OK)**:
```json
{
  "success": true,
  "message": "Teachers retrieved successfully",
  "data": {
    "content": [
      {
        "id": "550e8400-e29b-41d4-a716-446655440001",
        "fullName": "John Doe",
        "email": "john.doe@school.com",
        "teacherCode": "TCH202400001",
        "status": "ACTIVE"
      }
    ],
    "page": 0,
    "size": 20,
    "totalElements": 50,
    "totalPages": 3,
    "first": true,
    "last": false
  },
  "timestamp": 1705315800000
}
```

---

### 4. Update Teacher Profile

**PUT** `/teachers/{teacherId}`

**Role Access**:
- `ROLE_SUPER_ADMIN` → Full update
- `ROLE_SCHOOL_ADMIN` → Update teachers in their school
- `ROLE_TEACHER` → Update own profile only (limited fields)

**Request Body** (all fields optional):
```json
{
  "firstName": "John",
  "lastName": "Smith",
  "email": "john.smith@school.com",
  "phone": "+1234567891",
  "gender": "MALE",
  "dob": "1985-05-15",
  "subjectSpecialization": "Mathematics, Physics, Chemistry",
  "profileImageUrl": "https://example.com/new-profile.jpg"
}
```

**Response (200 OK)**:
```json
{
  "success": true,
  "message": "Teacher updated successfully",
  "data": { ... },
  "timestamp": 1705315800000
}
```

---

### 5. Change Teacher Status

**PATCH** `/teachers/{teacherId}/status`

**Role Access**:
- `ROLE_SUPER_ADMIN` → Any teacher
- `ROLE_SCHOOL_ADMIN` → Only teachers in their school
- `ROLE_TEACHER` → Forbidden

**Request Body**:
```json
{
  "status": "INACTIVE"
}
```

**Valid Status Values**: `ACTIVE`, `INACTIVE`, `SUSPENDED`, `DELETED`

**Response (200 OK)**:
```json
{
  "success": true,
  "message": "Teacher status updated successfully",
  "data": { ... },
  "timestamp": 1705315800000
}
```

---

### 6. Delete Teacher (Soft Delete)

**DELETE** `/teachers/{teacherId}`

**Role Access**:
- `ROLE_SUPER_ADMIN` → Any teacher
- `ROLE_SCHOOL_ADMIN` → Only teachers in their school
- `ROLE_TEACHER` → Forbidden

**Response (200 OK)**:
```json
{
  "success": true,
  "message": "Teacher deleted successfully",
  "data": null,
  "timestamp": 1705315800000
}
```

---

### 7. Teacher Dashboard

**GET** `/teachers/{teacherId}/dashboard`

**Role Access**: `ROLE_TEACHER` only (own dashboard)

**Response (200 OK)**:
```json
{
  "success": true,
  "message": "Dashboard data retrieved successfully",
  "data": {
    "classesAssigned": 4,
    "totalStudents": 160,
    "attendanceToday": "89%",
    "upcomingAssignments": 5,
    "recentGradesSubmitted": 12
  },
  "timestamp": 1705315800000
}
```

---

### 8. Get Teacher Count by School

**GET** `/teachers/count/school/{schoolId}`

**Role Access**: `ROLE_SUPER_ADMIN`, `ROLE_SCHOOL_ADMIN`

**Response (200 OK)**:
```json
{
  "success": true,
  "message": "Teacher count retrieved successfully",
  "data": 25,
  "timestamp": 1705315800000
}
```

---

### 9. Get Teacher Count by Status

**GET** `/teachers/count/status/{status}`

**Role Access**: `ROLE_SUPER_ADMIN` only

**Response (200 OK)**:
```json
{
  "success": true,
  "message": "Teacher count retrieved successfully",
  "data": 150,
  "timestamp": 1705315800000
}
```

---

## 📊 Database Schema

**Table:** `teachers`

| Column | Type | Constraints |
|--------|------|-------------|
| id | UUID | PRIMARY KEY |
| first_name | VARCHAR(100) | NOT NULL |
| last_name | VARCHAR(100) | NOT NULL |
| email | VARCHAR(150) | NOT NULL, UNIQUE |
| phone | VARCHAR(20) | NOT NULL, UNIQUE |
| gender | ENUM | MALE, FEMALE, OTHER |
| dob | DATE | |
| school_id | UUID | NOT NULL |
| teacher_code | VARCHAR(50) | NOT NULL, UNIQUE |
| subject_specialization | VARCHAR(200) | |
| join_date | DATE | |
| status | ENUM | ACTIVE, INACTIVE, SUSPENDED, DELETED |
| profile_image_url | VARCHAR(500) | |
| created_by | UUID | |
| created_at | TIMESTAMP | NOT NULL |
| updated_at | TIMESTAMP | |

**Indexes**:
- `idx_teacher_code` on `teacher_code`
- `idx_email` on `email`
- `idx_phone` on `phone`
- `idx_school_id` on `school_id`
- `idx_status` on `status`

---

## ✅ Validation Rules

### Create Teacher Request
- `firstName` - Required, 2-100 characters
- `lastName` - Required, 2-100 characters
- `email` - Required, valid email format, unique
- `phone` - Required, valid phone format, unique
- `gender` - Required (MALE, FEMALE, OTHER)
- `dob` - Optional, must be in the past
- `schoolId` - Required, must match school admin's school
- `subjectSpecialization` - Optional, max 200 characters
- `joinDate` - Optional, defaults to current date
- `profileImageUrl` - Optional

### Update Teacher Request
- All fields optional
- Same validation rules as create when provided
- Teachers cannot update: role, school, status, joinDate

---

## 🔒 Security Features

### JWT Authentication
- All endpoints require valid JWT token
- Token must contain: userId, role, schoolId
- Token format: `Bearer <token>`

### Method-Level Security
- `@PreAuthorize` annotations on all endpoints
- Role-based access control enforced
- School-level data isolation

### Data Validation
- Email uniqueness check
- Phone uniqueness check
- School admin can only manage their school
- Teachers can only access own data

---

## 📁 Project Structure

```
src/main/java/com/mergeerp/teacherservice/
├── config/
│   ├── JpaAuditingConfig.java
│   ├── OpenAPIConfig.java
│   └── SecurityConfig.java
├── controller/
│   └── TeacherController.java
├── dto/
│   ├── request/
│   │   ├── TeacherCreateRequest.java
│   │   ├── TeacherStatusUpdateRequest.java
│   │   └── TeacherUpdateRequest.java
│   └── response/
│       ├── ApiResponse.java
│       ├── PaginatedResponse.java
│       ├── TeacherDashboardResponse.java
│       └── TeacherResponse.java
├── entity/
│   └── Teacher.java
├── enums/
│   ├── Gender.java
│   └── TeacherStatus.java
├── exception/
│   ├── EmailAlreadyExistsException.java
│   ├── GlobalExceptionHandler.java
│   ├── PhoneAlreadyExistsException.java
│   ├── SchoolMismatchException.java
│   ├── TeacherNotFoundException.java
│   └── UnauthorizedTeacherAccessException.java
├── mapper/
│   └── TeacherMapper.java
├── repository/
│   └── TeacherRepository.java
├── security/
│   ├── JwtAuthenticationFilter.java
│   └── JwtUtil.java
├── service/
│   ├── TeacherService.java
│   └── impl/
│       └── TeacherServiceImpl.java
└── TeacherServiceApplication.java
```

---

## 🧪 Testing with cURL

### Create Teacher (as School Admin)
```bash
curl -X POST http://localhost:3005/api/v1/teachers \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@school.com",
    "phone": "+1234567890",
    "gender": "MALE",
    "schoolId": "550e8400-e29b-41d4-a716-446655440000",
    "subjectSpecialization": "Mathematics"
  }'
```

### List Teachers
```bash
curl -X GET "http://localhost:3005/api/v1/teachers?page=0&size=20" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### Get Teacher Dashboard (as Teacher)
```bash
curl -X GET http://localhost:3005/api/v1/teachers/{teacherId}/dashboard \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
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
- `409` - Conflict (email/phone already exists)
- `500` - Internal Server Error

---

## 📝 TODO / Future Enhancements

- [ ] Implement Feign client integration with School Service
- [ ] Implement welcome email event (Kafka)
- [ ] Add teacher class assignment management
- [ ] Add teacher schedule management
- [ ] Add teacher performance analytics
- [ ] Implement bulk teacher import
- [ ] Add teacher attendance tracking
- [ ] Implement comprehensive unit tests
- [ ] Add integration tests
- [ ] Add Redis caching

---

## 📄 License

MIT License - See LICENSE file for details
