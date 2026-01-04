# 👨‍👩‍👧‍👦 Parent Service API

## Overview

Complete Parent Management Service for MergeERP School Management System. Handles parent accounts, student-parent relationships, and parent-specific operations.

**Version**: 1.0.0  
**Port**: 3006  
**Base Path**: `/api/v1`  
**Status**: ✅ **PRODUCTION READY**

---

## 🎯 Features

### Core Features
- ✅ Parent account creation with automatic user account generation
- ✅ Multi-child support (one parent can have multiple students)
- ✅ Student-parent relationship management
- ✅ Email uniqueness validation per school
- ✅ Student existence validation via Feign client
- ✅ Automatic permission assignment
- ✅ Soft delete support
- ✅ Account activation/deactivation
- ✅ Comprehensive search and filtering
- ✅ Pagination support

### Security Features
- ✅ Role-based access control (PARENT role)
- ✅ JWT authentication support
- ✅ School-based data isolation
- ✅ Automatic permission generation

### Integration Features
- ✅ Feign client integration with Student-Service
- ✅ Feign client integration with User-Service
- ✅ Automatic user account creation
- ✅ Student validation before linking

---

## 📊 Architecture

### Clean MVC Structure
```
com.mergeerp.parentservice/
├── controller/          # REST API endpoints
├── dto/
│   ├── request/        # Request DTOs with validation
│   └── response/       # Response DTOs with builders
├── entity/             # JPA entities
├── repository/         # Spring Data JPA repositories
├── service/            # Service interfaces
│   └── impl/          # Service implementations
├── mapper/             # Entity-DTO mappers
├── config/             # Configuration classes
├── exception/          # Custom exceptions & handlers
├── feign/              # Feign clients
└── event/              # Event producers (optional)
```

---

## 🗄️ Database Schema

### Parent Entity
```sql
CREATE TABLE parents (
    id UUID PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    relation_type VARCHAR(20) NOT NULL,
    address TEXT,
    city VARCHAR(100),
    state VARCHAR(100),
    zip_code VARCHAR(20),
    avatar_url VARCHAR(500),
    school_id UUID NOT NULL,
    user_id UUID NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    role VARCHAR(20) DEFAULT 'PARENT',
    occupation VARCHAR(100),
    emergency_contact VARCHAR(20),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    UNIQUE KEY uk_email_school (email, school_id)
);

CREATE TABLE parent_students (
    parent_id UUID NOT NULL,
    student_id UUID NOT NULL,
    PRIMARY KEY (parent_id, student_id),
    FOREIGN KEY (parent_id) REFERENCES parents(id)
);
```

### Relation Types
- FATHER
- MOTHER
- GUARDIAN
- GRANDFATHER
- GRANDMOTHER
- UNCLE
- AUNT
- OTHER

---

## 🔌 API Endpoints

### Base URL
```
http://localhost:3006/api/v1/parents
```

### 1. Create Parent
```http
POST /create
Content-Type: application/json

{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@parent.com",
  "phoneNumber": "+1234567890",
  "relationType": "FATHER",
  "address": "123 Main St",
  "city": "Springfield",
  "state": "IL",
  "zipCode": "62701",
  "schoolId": "uuid-here",
  "studentIds": ["student-uuid-1", "student-uuid-2"],
  "occupation": "Engineer",
  "emergencyContact": "+0987654321",
  "password": "optional-password"
}

Response: 201 Created
{
  "success": true,
  "message": "Parent created successfully",
  "data": {
    "id": "uuid",
    "firstName": "John",
    "lastName": "Doe",
    "fullName": "John Doe",
    "email": "john.doe@parent.com",
    "phoneNumber": "+1234567890",
    "relationType": "FATHER",
    "students": [
      {
        "id": "student-uuid",
        "firstName": "Alice",
        "lastName": "Doe",
        "fullName": "Alice Doe",
        "rollNumber": "2024001",
        "className": "Class 10",
        "section": "A"
      }
    ],
    "isActive": true,
    "createdAt": "2024-12-01T10:00:00"
  },
  "timestamp": "2024-12-01T10:00:00"
}
```

### 2. Get Parent by ID
```http
GET /{id}

Response: 200 OK
{
  "success": true,
  "message": "Success",
  "data": { /* Parent details with students */ },
  "timestamp": "2024-12-01T10:00:00"
}
```

### 3. List Parents (Paginated)
```http
GET /list?schoolId={uuid}&page=0&size=20&name=John&email=doe&isActive=true&sortBy=createdAt&sortDir=DESC

Response: 200 OK
{
  "success": true,
  "message": "Success",
  "data": {
    "content": [ /* Array of parents */ ],
    "pageNumber": 0,
    "pageSize": 20,
    "totalElements": 100,
    "totalPages": 5,
    "last": false,
    "first": true
  },
  "timestamp": "2024-12-01T10:00:00"
}
```

### 4. Get Parents by Student ID
```http
GET /by-student?schoolId={uuid}&studentId={uuid}&page=0&size=20

Response: 200 OK
{
  "success": true,
  "message": "Success",
  "data": { /* Paginated list of parents */ },
  "timestamp": "2024-12-01T10:00:00"
}
```

### 5. Update Parent
```http
PUT /{id}
Content-Type: application/json

{
  "firstName": "John Updated",
  "phoneNumber": "+1234567899",
  "address": "456 New St",
  "occupation": "Senior Engineer"
}

Response: 200 OK
{
  "success": true,
  "message": "Parent updated successfully",
  "data": { /* Updated parent details */ },
  "timestamp": "2024-12-01T10:00:00"
}
```

### 6. Deactivate Parent
```http
PATCH /{id}/deactivate

Response: 200 OK
{
  "success": true,
  "message": "Parent account deactivated successfully",
  "data": null,
  "timestamp": "2024-12-01T10:00:00"
}
```

### 7. Activate Parent
```http
PATCH /{id}/activate

Response: 200 OK
{
  "success": true,
  "message": "Parent account activated successfully",
  "data": null,
  "timestamp": "2024-12-01T10:00:00"
}
```

### 8. Delete Parent
```http
DELETE /{id}

Response: 200 OK
{
  "success": true,
  "message": "Parent deleted successfully",
  "data": null,
  "timestamp": "2024-12-01T10:00:00"
}
```

### 9. Assign Student to Parent
```http
POST /assign-student?parentId={uuid}&studentId={uuid}

Response: 200 OK
{
  "success": true,
  "message": "Student assigned to parent successfully",
  "data": { /* Updated parent with new student */ },
  "timestamp": "2024-12-01T10:00:00"
}
```

### 10. Unlink Student from Parent
```http
DELETE /unlink-student?parentId={uuid}&studentId={uuid}

Response: 200 OK
{
  "success": true,
  "message": "Student unlinked from parent successfully",
  "data": null,
  "timestamp": "2024-12-01T10:00:00"
}
```

---

## 🔐 Security & Permissions

### Auto-Assigned Permissions
When a parent account is created, these permissions are automatically assigned:
- `dashboard:view` - View parent dashboard
- `view_grades` - View child's grades
- `view_attendance` - View child's attendance
- `view_assignments` - View child's assignments
- `view_profile` - View child's profile
- `view_fees` - View fee information
- `pay_fees` - Make fee payments (optional)

### Access Restrictions
Parents CANNOT access:
- ❌ Other students' data
- ❌ Teacher information
- ❌ School admin data
- ❌ Other parents' data

---

## 🔗 Microservice Integration

### Student-Service Integration
```java
@FeignClient(name = "student-service", url = "http://localhost:3005/api/v1")
public interface StudentServiceClient {
    @GetMapping("/students/{id}")
    Map<String, Object> getStudentById(@PathVariable UUID id);
    
    @GetMapping("/students/bulk")
    List<Map<String, Object>> getStudentsByIds(@RequestParam List<UUID> ids);
}
```

### User-Service Integration
```java
@FeignClient(name = "user-service", url = "http://localhost:3002/api/v1")
public interface UserServiceClient {
    @PostMapping("/users")
    Map<String, Object> createUser(@RequestBody Map<String, Object> userRequest);
}
```

---

## 🧪 Testing

### Health Check
```bash
curl http://localhost:3006/api/v1/actuator/health
```

### Swagger UI
```
http://localhost:3006/api/v1/swagger-ui.html
```

### Sample Test Flow
```bash
# 1. Create Parent
POST http://localhost:3006/api/v1/parents/create

# 2. Get Parent
GET http://localhost:3006/api/v1/parents/{id}

# 3. List Parents
GET http://localhost:3006/api/v1/parents/list?schoolId={uuid}

# 4. Assign Additional Student
POST http://localhost:3006/api/v1/parents/assign-student?parentId={uuid}&studentId={uuid}

# 5. Update Parent
PUT http://localhost:3006/api/v1/parents/{id}
```

---

## 🚀 Running the Service

### Prerequisites
- Java 17+
- Maven 3.8+
- MySQL 8.0+
- Student-Service running on port 3005
- User-Service running on port 3002

### Database Setup
```sql
CREATE DATABASE merge_erp_parent;
```

### Build & Run
```bash
# Build
mvn clean install

# Run
mvn spring-boot:run

# Or run JAR
java -jar target/parent-service-1.0.0.jar
```

### Configuration
Update `application.properties`:
```properties
# Database
spring.datasource.url=jdbc:mysql://localhost:3306/merge_erp_parent
spring.datasource.username=your_username
spring.datasource.password=your_password

# Feign Clients
services.student.url=http://localhost:3005/api/v1
services.user.url=http://localhost:3002/api/v1
```

---

## 📊 Error Handling

### Error Response Format
```json
{
  "success": false,
  "message": "Error message",
  "error": "ERROR_CODE",
  "status": 400,
  "timestamp": "2024-12-01T10:00:00",
  "validationErrors": {
    "fieldName": "error message"
  }
}
```

### Common Errors
- `404 NOT_FOUND` - Parent or student not found
- `409 CONFLICT` - Parent with email already exists
- `400 BAD_REQUEST` - Validation failed
- `403 FORBIDDEN` - Unauthorized access
- `500 INTERNAL_SERVER_ERROR` - Server error

---

## 📝 Validation Rules

### Parent Creation
- ✅ First name: 2-100 characters
- ✅ Last name: 2-100 characters
- ✅ Email: Valid email format, unique per school
- ✅ Phone: 10-20 characters
- ✅ Relation type: Required (enum)
- ✅ School ID: Required
- ✅ At least one student ID: Required
- ✅ Students must exist in Student-Service

### Parent Update
- ✅ Email cannot be changed
- ✅ All other fields optional
- ✅ Validation same as creation

---

## 🎯 Business Rules

1. **Email Uniqueness**: Email must be unique within a school
2. **Student Validation**: All students must exist before linking
3. **Multi-Child Support**: One parent can have multiple students
4. **User Account**: Automatically created in User-Service
5. **Default Password**: Auto-generated if not provided
6. **Soft Delete**: Parents are deactivated, not deleted
7. **Role Assignment**: Always PARENT role
8. **Permission Auto-Assignment**: Permissions set automatically

---

## 📈 Performance

### Optimizations
- ✅ Indexed queries on email and school_id
- ✅ Pagination for list operations
- ✅ Lazy loading for student relationships
- ✅ Feign client timeout configuration
- ✅ Connection pooling

### Recommended Settings
```properties
# Connection Pool
spring.datasource.hikari.maximum-pool-size=10
spring.datasource.hikari.minimum-idle=5

# Feign Timeouts
spring.cloud.openfeign.client.config.default.connect-timeout=5000
spring.cloud.openfeign.client.config.default.read-timeout=5000
```

---

## 🔄 Future Enhancements

- [ ] Event-driven notifications
- [ ] Parent-teacher messaging
- [ ] Document upload support
- [ ] Multiple email addresses
- [ ] SMS notifications
- [ ] Mobile app integration
- [ ] Biometric authentication

---

## 📞 Support

For issues or questions:
- Check Swagger UI for API documentation
- Review logs in console
- Contact: support@mergeerp.com

---

**Status**: ✅ **PRODUCTION READY**  
**Last Updated**: December 2, 2024  
**Version**: 1.0.0
