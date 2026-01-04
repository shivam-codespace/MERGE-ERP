# 🏫 MERGE ERP - School Service API

## Overview

School Management microservice for the MERGE ERP School Management System. Built with **Java 17**, **Spring Boot 3.x**, **Spring Security**, **JWT Authentication**, **MapStruct**, and **MySQL** following strict MVC architecture with role-based access control.

---

## 🚀 Quick Start

### Prerequisites

- Java 17+
- Maven 3.8+
- MySQL 8.0+

### Setup

1. **Create MySQL Database**
```sql
CREATE DATABASE merge_erp_school;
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
cd Backend/School-Service-API
mvn clean install
mvn spring-boot:run
```

The service will start on **port 3003**.

---

## 📚 API Documentation

- **Swagger UI**: http://localhost:3003/api/v1/swagger-ui.html
- **API Docs**: http://localhost:3003/api/v1/api-docs

---

## 🔐 Role-Based Access Control

### Role Hierarchy

| Role | Create School | Update School | View Schools | Delete School | Assign Admin | Dashboard |
|------|---------------|---------------|--------------|---------------|--------------|-----------|
| **SUPER_ADMIN** | ✅ | ✅ (All) | ✅ (All) | ✅ | ✅ | ✅ (All) |
| **SCHOOL_ADMIN** | ❌ | ✅ (Own, limited) | ✅ (Own only) | ❌ | ❌ | ✅ (Own) |
| **TEACHER** | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ |
| **STUDENT** | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ |
| **PARENT** | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ |

### Business Rules

1. **Super Admin** → Can create & manage all schools
2. **School Admin** → Can view/update only their assigned school
3. **School Admin Restrictions:**
   - Cannot update status
   - Cannot update schoolCode
   - Cannot update admin assignments
4. **Teachers/Students/Parents** → Cannot access School API

---

## 🔑 API Endpoints

### Base URL
```
http://localhost:3003/api/v1/schools
```

### 1. Create School

**POST** `/schools`

**Role Access**: `ROLE_SUPER_ADMIN` only

**Request Body**:
```json
{
  "schoolName": "Springfield International",
  "schoolType": "CBSE",
  "address": "Delhi NCR",
  "city": "Noida",
  "state": "UP",
  "country": "India",
  "pincode": "201301",
  "contactEmail": "contact@springfield.com",
  "contactPhone": "9876543210",
  "logoUrl": "https://example.com/logo.png"
}
```

**Response (201 Created)**:
```json
{
  "success": true,
  "message": "School created successfully",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "schoolName": "Springfield International",
    "schoolType": "CBSE",
    "schoolCode": "SCH202400001",
    "status": "ACTIVE",
    "city": "Noida",
    "contactEmail": "contact@springfield.com"
  },
  "timestamp": 1705315800000
}
```

---

### 2. Get School by ID

**GET** `/schools/{schoolId}`

**Role Access**: 
- `ROLE_SUPER_ADMIN` → Any school
- `ROLE_SCHOOL_ADMIN` → Only their assigned school

---

### 3. List All Schools

**GET** `/schools?page=0&size=20&status={status}&schoolType={type}&city={city}&search={search}&sortBy={sortBy}`

**Role Access**: 
- `ROLE_SUPER_ADMIN` → All schools
- `ROLE_SCHOOL_ADMIN` → Only their school

**Query Parameters**:
- `page` (default: 0) - Page number
- `size` (default: 20) - Page size
- `status` (optional) - Filter by status (ACTIVE, INACTIVE, SUSPENDED, DELETED)
- `schoolType` (optional) - Filter by type (CBSE, ICSE, STATE_BOARD, IB, IGCSE, OTHER)
- `city` (optional) - Filter by city
- `search` (optional) - Search by name/code/email/city
- `sortBy` (default: newest) - Sort by newest/oldest

---

### 4. Update School Details

**PUT** `/schools/{schoolId}`

**Role Access**:
- `ROLE_SUPER_ADMIN` → Full update
- `ROLE_SCHOOL_ADMIN` → Update own school (limited fields)

**Request Body** (all fields optional):
```json
{
  "schoolName": "Springfield International School",
  "schoolType": "CBSE",
  "address": "New Delhi NCR",
  "city": "Noida",
  "contactEmail": "info@springfield.com",
  "contactPhone": "9876543211"
}
```

---

### 5. Update School Status

**PATCH** `/schools/{schoolId}/status`

**Role Access**: `ROLE_SUPER_ADMIN` only

**Request Body**:
```json
{
  "status": "INACTIVE"
}
```

**Valid Status Values**: `ACTIVE`, `INACTIVE`, `SUSPENDED`, `DELETED`

---

### 6. Delete School (Soft Delete)

**DELETE** `/schools/{schoolId}`

**Role Access**: `ROLE_SUPER_ADMIN` only

Sets status to `DELETED`

---

### 7. Assign School Admin to School

**POST** `/schools/{schoolId}/assign-admin/{adminId}`

**Role Access**: `ROLE_SUPER_ADMIN` only

Assigns a school admin to manage the school.

---

### 8. School Dashboard

**GET** `/schools/{schoolId}/dashboard`

**Role Access**: 
- `ROLE_SUPER_ADMIN` → Any school
- `ROLE_SCHOOL_ADMIN` → Own school only

**Response (200 OK)**:
```json
{
  "success": true,
  "message": "Dashboard data retrieved successfully",
  "data": {
    "totalTeachers": 25,
    "totalStudents": 430,
    "totalParents": 380,
    "activeClasses": 18,
    "todayAttendance": "92%",
    "recentAnnouncements": [
      "Holiday on Friday",
      "New academic session begins next month"
    ]
  },
  "timestamp": 1705315800000
}
```

---

### 9. Get School Count by Status

**GET** `/schools/count/status/{status}`

**Role Access**: `ROLE_SUPER_ADMIN` only

---

### 10. Get School Count by Type

**GET** `/schools/count/type/{schoolType}`

**Role Access**: `ROLE_SUPER_ADMIN` only

---

## 📊 Database Schema

**Table:** `schools`

| Column | Type | Constraints |
|--------|------|-------------|
| id | UUID | PRIMARY KEY |
| school_name | VARCHAR(200) | NOT NULL, UNIQUE |
| school_type | ENUM | CBSE, ICSE, STATE_BOARD, IB, IGCSE, OTHER |
| school_code | VARCHAR(50) | NOT NULL, UNIQUE |
| address | VARCHAR(500) | |
| city | VARCHAR(100) | |
| state | VARCHAR(100) | |
| country | VARCHAR(100) | |
| pincode | VARCHAR(20) | |
| contact_email | VARCHAR(150) | |
| contact_phone | VARCHAR(20) | |
| logo_url | VARCHAR(500) | |
| status | ENUM | NOT NULL (ACTIVE, INACTIVE, SUSPENDED, DELETED) |
| admin_id | UUID | |
| created_by | UUID | |
| created_at | TIMESTAMP | NOT NULL |
| updated_at | TIMESTAMP | |

**Indexes**:
- `idx_school_code` on `school_code`
- `idx_school_name` on `school_name`
- `idx_contact_email` on `contact_email`
- `idx_admin_id` on `admin_id`
- `idx_status` on `status`
- `idx_city` on `city`

---

## ✅ Validation Rules

### SchoolCreateRequest
- `schoolName` - Required, 3-200 characters, unique
- `schoolType` - Required (CBSE, ICSE, STATE_BOARD, IB, IGCSE, OTHER)
- `address` - Required, max 500 characters
- `city` - Required, max 100 characters
- `state` - Required, max 100 characters
- `country` - Required, max 100 characters
- `pincode` - Required, 5-10 digits
- `contactEmail` - Required, valid email format
- `contactPhone` - Required, valid phone format
- `logoUrl` - Optional

### SchoolUpdateRequest
- All fields optional
- Same validation rules as create when provided
- School admins cannot update: status, schoolCode, adminId

---

## 🔒 Security Features

### JWT Authentication
- All endpoints require valid JWT token
- Token must contain: userId, role, schoolId (for school admins)
- Token format: `Bearer <token>`

### Method-Level Security
- `@PreAuthorize` annotations on all endpoints
- Role-based access control enforced
- School-level data isolation for school admins

### Data Validation
- School name uniqueness check
- School code auto-generated and unique
- Email and phone format validation

---

## 📁 Project Structure

```
src/main/java/com/mergeerp/schoolservice/
├── config/
│   ├── JpaAuditingConfig.java
│   ├── OpenAPIConfig.java
│   └── SecurityConfig.java
├── controller/
│   └── SchoolController.java
├── dto/
│   ├── request/
│   │   ├── SchoolCreateRequest.java
│   │   ├── SchoolStatusUpdateRequest.java
│   │   └── SchoolUpdateRequest.java
│   └── response/
│       ├── ApiResponse.java
│       ├── PaginatedResponse.java
│       ├── SchoolDashboardResponse.java
│       └── SchoolResponse.java
├── entity/
│   └── School.java
├── enums/
│   ├── SchoolStatus.java
│   └── SchoolType.java
├── exception/
│   ├── DuplicateSchoolCodeException.java
│   ├── DuplicateSchoolNameException.java
│   ├── GlobalExceptionHandler.java
│   ├── SchoolNotFoundException.java
│   └── UnauthorizedSchoolAccessException.java
├── mapper/
│   └── SchoolMapper.java
├── repository/
│   └── SchoolRepository.java
├── security/
│   ├── JwtAuthenticationFilter.java
│   └── JwtUtil.java
├── service/
│   ├── SchoolService.java
│   └── impl/
│       └── SchoolServiceImpl.java
└── SchoolServiceApplication.java
```

---

## 🧪 Testing with cURL

### Create School (as Super Admin)
```bash
curl -X POST http://localhost:3003/api/v1/schools \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "schoolName": "Springfield International",
    "schoolType": "CBSE",
    "address": "Delhi NCR",
    "city": "Noida",
    "state": "UP",
    "country": "India",
    "pincode": "201301",
    "contactEmail": "contact@springfield.com",
    "contactPhone": "9876543210"
  }'
```

### List Schools
```bash
curl -X GET "http://localhost:3003/api/v1/schools?page=0&size=20" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### Get School Dashboard (as School Admin)
```bash
curl -X GET http://localhost:3003/api/v1/schools/{schoolId}/dashboard \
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
- `409` - Conflict (duplicate school name)
- `500` - Internal Server Error

---

## 📝 TODO / Future Enhancements

- [ ] Implement Feign client integration with User Service
- [ ] Implement SchoolCreatedEvent (Kafka)
- [ ] Implement SchoolAdminAssignedEvent (Kafka)
- [ ] Add comprehensive unit tests
- [ ] Add integration tests
- [ ] Add Redis caching
- [ ] Add school logo upload functionality
- [ ] Add school document management
- [ ] Add school performance analytics

---

## 📄 License

MIT License - See LICENSE file for details
