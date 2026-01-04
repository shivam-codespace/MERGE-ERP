# Grades Service API

A comprehensive Spring Boot microservice for managing student grades in a School Management System with role-based access control, JWT authentication, and complete CRUD operations.

## 📋 Table of Contents

- [Features](#features)
- [Architecture](#architecture)
- [Technology Stack](#technology-stack)
- [Project Structure](#project-structure)
- [Setup Instructions](#setup-instructions)
- [API Endpoints](#api-endpoints)
- [Role-Based Access Control](#role-based-access-control)
- [Grade Calculation Logic](#grade-calculation-logic)
- [Testing](#testing)

## ✨ Features

- **Complete CRUD Operations** for grade management
- **Role-Based Access Control** (Super Admin, School Admin, Teacher, Student, Parent)
- **JWT Authentication** with role validation
- **Automatic Grade Calculation** (percentage and letter grade)
- **Duplicate Prevention** (one grade per student-exam-subject combination)
- **Soft Delete** functionality
- **Pagination & Filtering** support
- **Student Dashboard** with grade statistics
- **Teacher Dashboard** with class performance metrics
- **Feign Client Integration** for microservices communication
- **MapStruct** for DTO-Entity mapping
- **Swagger/OpenAPI** documentation
- **Global Exception Handling**
- **Comprehensive Validation**

## 🏗 Architecture

```
Controller → Service → ServiceImpl → Repository → Entity
     ↓           ↓
   DTO      Mapper (MapStruct)
     ↓
Validation
     ↓
Exception Handler
```

### Microservices Communication
- **Student Service** - Validate student data
- **Exam Service** - Validate exam data
- **Teacher Service** - Validate teacher assignments

## 🛠 Technology Stack

- **Java 17**
- **Spring Boot 4.0.0**
- **Spring Security** with JWT
- **Spring Data JPA**
- **PostgreSQL**
- **MapStruct 1.5.5**
- **Lombok**
- **OpenFeign** for microservices
- **Swagger/OpenAPI 3**
- **JUnit 5 & Mockito** for testing

## 📁 Project Structure

```
src/main/java/com/mergeerp/gradesservice/
├── client/                    # Feign clients
│   ├── StudentServiceClient.java
│   ├── ExamServiceClient.java
│   └── TeacherServiceClient.java
├── config/                    # Configuration classes
│   ├── SecurityConfig.java
│   └── OpenApiConfig.java
├── controller/                # REST controllers
│   └── GradeController.java
├── dto/                       # Data Transfer Objects
│   ├── GradeCreateRequest.java
│   ├── GradeUpdateRequest.java
│   ├── GradeResponse.java
│   ├── StudentGradeResponse.java
│   ├── GradeDashboardResponse.java
│   └── TeacherDashboardResponse.java
├── entity/                    # JPA entities
│   └── Grade.java
├── exception/                 # Custom exceptions
│   ├── GradeNotFoundException.java
│   ├── DuplicateGradeEntryException.java
│   ├── UnauthorizedGradeAccessException.java
│   ├── InvalidMarksException.java
│   ├── ErrorResponse.java
│   └── GlobalExceptionHandler.java
├── mapper/                    # MapStruct mappers
│   └── GradeMapper.java
├── repository/                # JPA repositories
│   └── GradeRepository.java
├── security/                  # Security components
│   └── JwtAuthenticationFilter.java
├── service/                   # Service interfaces
│   ├── GradeService.java
│   └── impl/
│       └── GradeServiceImpl.java
├── util/                      # Utility classes
│   ├── GradeCalculator.java
│   └── JwtUtil.java
└── GradesServiceApplication.java
```

## 🚀 Setup Instructions

### Prerequisites
- Java 17 or higher
- PostgreSQL 12 or higher
- Maven 3.6+

### Database Setup

1. Create PostgreSQL database:
```sql
CREATE DATABASE grades_db;
```

2. Update `application.properties` with your database credentials:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/grades_db
spring.datasource.username=your_username
spring.datasource.password=your_password
```

### JWT Configuration

Update the JWT secret in `application.properties`:
```properties
jwt.secret=your-secret-key-here-make-it-at-least-256-bits-long-for-security
```

### Microservices URLs

Configure other service URLs in `application.properties`:
```properties
student.service.url=http://localhost:8081
exam.service.url=http://localhost:8084
teacher.service.url=http://localhost:8082
```

### Build and Run

```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The service will start on `http://localhost:8085`

### Access Swagger UI

Navigate to: `http://localhost:8085/swagger-ui.html`

## 📡 API Endpoints

### Grade Management

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | `/api/v1/grades` | Create new grade | Teacher, School Admin, Super Admin |
| PUT | `/api/v1/grades/{gradeId}` | Update grade | Teacher (own), School Admin, Super Admin |
| DELETE | `/api/v1/grades/{gradeId}` | Delete grade (soft) | School Admin, Super Admin |
| GET | `/api/v1/grades/{gradeId}` | Get grade by ID | Role-based |
| GET | `/api/v1/grades/student/{studentId}` | Get student grades | Student (own), Parent (child), Teacher, Admins |
| GET | `/api/v1/grades` | List all grades with filters | Role-based |
| GET | `/api/v1/grades/student/{studentId}/dashboard` | Student dashboard | Student (own), Parent (child), Admins |
| GET | `/api/v1/grades/teacher/{teacherId}/dashboard` | Teacher dashboard | Teacher (own), Admins |

### Request Examples

#### Create Grade
```json
POST /api/v1/grades
{
  "studentId": "uuid",
  "examId": "uuid",
  "subjectId": "uuid",
  "teacherId": "uuid",
  "schoolId": "uuid",
  "marksObtained": 85.0,
  "totalMarks": 100.0,
  "remarks": "Excellent performance"
}
```

#### Update Grade
```json
PUT /api/v1/grades/{gradeId}
{
  "marksObtained": 90.0,
  "totalMarks": 100.0,
  "remarks": "Outstanding work"
}
```

## 🔐 Role-Based Access Control

### Role Permissions

| Role | Create | Update | Delete | View |
|------|--------|--------|--------|------|
| **Super Admin** | All grades | All grades | All grades | All grades |
| **School Admin** | School grades | School grades | School grades | School grades |
| **Teacher** | Assigned students | Own grades | ❌ | Assigned students |
| **Student** | ❌ | ❌ | ❌ | Own grades only |
| **Parent** | ❌ | ❌ | ❌ | Child's grades only |

### Access Rules

1. **Teachers** can only:
   - Create grades for students in their assigned classes
   - Update grades they have submitted
   - View grades for their assigned students

2. **School Admins** can only:
   - Manage grades within their school
   - Cannot access other schools' data

3. **Students** can only:
   - View their own grades
   - Access their own dashboard

4. **Parents** can only:
   - View their child's grades
   - Access their child's dashboard

## 📊 Grade Calculation Logic

### Percentage Calculation
```
percentage = (marksObtained / totalMarks) × 100
```

### Grade Value Assignment

| Percentage Range | Grade |
|-----------------|-------|
| ≥ 90% | A+ |
| 80% - 89% | A |
| 70% - 79% | B |
| 60% - 69% | C |
| 50% - 59% | D |
| < 50% | F |

### Validation Rules
- `marksObtained` must be ≥ 0
- `marksObtained` cannot exceed `totalMarks`
- `totalMarks` must be > 0
- Duplicate entries (same student-exam-subject) are prevented

## 🧪 Testing

### Run Tests
```bash
mvn test
```

### Test Coverage
- Unit tests for `GradeCalculator`
- Service layer tests with Mockito
- Controller integration tests
- Repository tests

### Example Test
```java
@Test
void testCalculateGradeValue_A() {
    String grade = gradeCalculator.calculateGradeValue(85);
    assertEquals("A", grade);
}
```

## 📈 Dashboard Features

### Student Dashboard
```json
{
  "overallPercentage": 87.4,
  "gradeDistribution": {
    "A+": 2,
    "A": 4,
    "B": 3,
    "C": 1,
    "D": 0,
    "F": 0
  },
  "recentGrades": [
    {
      "subject": "Math",
      "percentage": 92,
      "gradeValue": "A+"
    }
  ]
}
```

### Teacher Dashboard
```json
{
  "totalGradedStudents": 120,
  "averageClassPercentage": 78.3,
  "gradeDistribution": {
    "A+": 15,
    "A": 30,
    "B": 40,
    "C": 25,
    "D": 8,
    "F": 2
  },
  "recentGraded": [
    {
      "studentName": "John Doe",
      "subject": "Math",
      "percentage": 92,
      "gradeValue": "A+"
    }
  ]
}
```

## 🔧 Configuration

### Application Properties
```properties
# Server
server.port=8085

# Database
spring.datasource.url=jdbc:postgresql://localhost:5432/grades_db
spring.jpa.hibernate.ddl-auto=update

# JWT
jwt.secret=your-secret-key

# Feign Clients
student.service.url=http://localhost:8081
exam.service.url=http://localhost:8084
teacher.service.url=http://localhost:8082

# Swagger
springdoc.swagger-ui.path=/swagger-ui.html
```

## 🐛 Error Handling

All exceptions are handled by `GlobalExceptionHandler`:

- `GradeNotFoundException` → 404 Not Found
- `DuplicateGradeEntryException` → 409 Conflict
- `UnauthorizedGradeAccessException` → 403 Forbidden
- `InvalidMarksException` → 400 Bad Request
- `MethodArgumentNotValidException` → 400 Bad Request (validation errors)

## 📝 License

This project is part of the MergeERP School Management System.

## 👥 Support

For support, email support@mergeerp.com
