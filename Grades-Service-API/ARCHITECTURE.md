# Grades Service - Architecture Documentation

## 🏗️ System Architecture Overview

The Grades Service is a Spring Boot microservice designed with a layered architecture following best practices for enterprise applications.

```
┌─────────────────────────────────────────────────────────────┐
│                     Client Applications                      │
│              (Web, Mobile, Admin Dashboard)                  │
└────────────────────────┬────────────────────────────────────┘
                         │ HTTPS/REST
                         ▼
┌─────────────────────────────────────────────────────────────┐
│                    API Gateway (Optional)                    │
└────────────────────────┬────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────┐
│                    GRADES SERVICE (Port 8085)                │
│                                                               │
│  ┌───────────────────────────────────────────────────────┐  │
│  │              Security Layer                            │  │
│  │  • JWT Authentication Filter                           │  │
│  │  • Role-Based Authorization                            │  │
│  └───────────────────────────────────────────────────────┘  │
│                         │                                     │
│  ┌───────────────────────────────────────────────────────┐  │
│  │              Controller Layer                          │  │
│  │  • GradeController                                     │  │
│  │  • Request Validation                                  │  │
│  │  • Response Formatting                                 │  │
│  └───────────────────────────────────────────────────────┘  │
│                         │                                     │
│  ┌───────────────────────────────────────────────────────┐  │
│  │              Service Layer                             │  │
│  │  • GradeService (Interface)                            │  │
│  │  • GradeServiceImpl (Implementation)                   │  │
│  │  • Business Logic                                      │  │
│  │  • Permission Validation                               │  │
│  │  • Grade Calculation                                   │  │
│  └───────────────────────────────────────────────────────┘  │
│                         │                                     │
│  ┌───────────────────────────────────────────────────────┐  │
│  │              Repository Layer                          │  │
│  │  • GradeRepository (JPA)                               │  │
│  │  • Custom Queries                                      │  │
│  │  • Database Operations                                 │  │
│  └───────────────────────────────────────────────────────┘  │
│                         │                                     │
│  ┌───────────────────────────────────────────────────────┐  │
│  │              Cross-Cutting Concerns                    │  │
│  │  • Exception Handling                                  │  │
│  │  • Logging                                             │  │
│  │  • Validation                                          │  │
│  │  • Mapping (MapStruct)                                 │  │
│  └───────────────────────────────────────────────────────┘  │
│                                                               │
└────────────┬──────────────────────────────┬─────────────────┘
             │                              │
             ▼                              ▼
┌─────────────────────┐        ┌──────────────────────────┐
│   PostgreSQL DB     │        │   External Services      │
│   (grades_db)       │        │  • Student Service       │
│                     │        │  • Exam Service          │
│  Tables:            │        │  • Teacher Service       │
│  • grades           │        │  (via Feign Clients)     │
└─────────────────────┘        └──────────────────────────┘
```

---

## 📦 Component Architecture

### 1. Controller Layer

**Responsibility:** Handle HTTP requests and responses

```
GradeController
├── Endpoint Mapping
├── Request Validation (@Valid)
├── JWT Token Extraction
├── Response Formatting
└── HTTP Status Management
```

**Key Features:**
- RESTful API endpoints
- Swagger/OpenAPI documentation
- Pagination support
- Request/Response DTOs

### 2. Service Layer

**Responsibility:** Business logic and orchestration

```
GradeService (Interface)
└── GradeServiceImpl (Implementation)
    ├── Business Rules Enforcement
    ├── Permission Validation
    ├── Grade Calculation
    ├── Feign Client Coordination
    └── Transaction Management
```

**Key Features:**
- Role-based access control
- Duplicate prevention
- Automatic grade calculation
- Multi-school isolation
- Soft delete implementation

### 3. Repository Layer

**Responsibility:** Data persistence and retrieval

```
GradeRepository (JPA)
├── CRUD Operations
├── Custom Queries
├── Pagination Support
└── Aggregate Functions
```

**Key Features:**
- Spring Data JPA
- Custom query methods
- Statistical queries
- Soft delete filtering

### 4. Security Layer

**Components:**
- `JwtAuthenticationFilter`: Validates JWT tokens
- `SecurityConfig`: Configures security rules
- `JwtUtil`: JWT token parsing and validation

**Flow:**
```
Request → JWT Filter → Extract Claims → Validate → Set Authentication Context
```

### 5. Mapper Layer

**Responsibility:** DTO-Entity conversion

```
GradeMapper (MapStruct)
├── Entity → DTO
├── DTO → Entity
└── Update Entity from DTO
```

**Benefits:**
- Type-safe mapping
- Compile-time generation
- High performance
- Reduced boilerplate

---

## 🔄 Request Flow

### Create Grade Flow

```
1. Client sends POST request with JWT token
   ↓
2. JwtAuthenticationFilter validates token
   ↓
3. SecurityConfig checks endpoint permissions
   ↓
4. GradeController receives request
   ↓
5. @Valid annotation triggers validation
   ↓
6. Controller calls GradeService.createGrade()
   ↓
7. Service validates role-based permissions
   ↓
8. Service checks for duplicate entry
   ↓
9. Service validates related entities via Feign clients
   ↓
10. Service calculates percentage and grade value
   ↓
11. Service saves entity via Repository
   ↓
12. Repository persists to PostgreSQL
   ↓
13. Service maps entity to response DTO
   ↓
14. Controller returns 201 Created with response
```

### Get Student Dashboard Flow

```
1. Client sends GET request with studentId
   ↓
2. JWT authentication and authorization
   ↓
3. Service validates student access permission
   ↓
4. Service queries average percentage
   ↓
5. Service queries grade distribution
   ↓
6. Service queries recent grades
   ↓
7. Service aggregates data into dashboard DTO
   ↓
8. Controller returns 200 OK with dashboard
```

---

## 🗄️ Database Schema

### Grade Entity

```sql
CREATE TABLE grades (
    id UUID PRIMARY KEY,
    student_id UUID NOT NULL,
    exam_id UUID NOT NULL,
    subject_id UUID NOT NULL,
    teacher_id UUID NOT NULL,
    school_id UUID NOT NULL,
    marks_obtained DOUBLE PRECISION NOT NULL,
    total_marks DOUBLE PRECISION NOT NULL,
    percentage DOUBLE PRECISION NOT NULL,
    grade_value VARCHAR(5) NOT NULL,
    remarks VARCHAR(500),
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    created_by UUID,
    CONSTRAINT uk_student_exam_subject UNIQUE (student_id, exam_id, subject_id)
);

CREATE INDEX idx_student_id ON grades(student_id);
CREATE INDEX idx_school_id ON grades(school_id);
CREATE INDEX idx_teacher_id ON grades(teacher_id);
CREATE INDEX idx_exam_id ON grades(exam_id);
CREATE INDEX idx_status ON grades(status);
```

**Indexes:**
- Primary key on `id`
- Unique constraint on `(student_id, exam_id, subject_id)`
- Indexes on frequently queried columns

---

## 🔐 Security Architecture

### JWT Token Structure

```json
{
  "sub": "john.doe@example.com",
  "userId": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
  "role": "TEACHER",
  "roles": ["TEACHER"],
  "schoolId": "3fa85f64-5717-4562-b3fc-2c963f66afaa",
  "iat": 1642248000,
  "exp": 1642334400
}
```

### Permission Validation Matrix

| Operation | Validation Logic |
|-----------|------------------|
| Create Grade | • Student/Parent: Denied<br>• Teacher: Must match teacherId<br>• School Admin: Must match schoolId<br>• Super Admin: Allowed |
| Update Grade | • Student/Parent: Denied<br>• Teacher: Must be grade creator<br>• School Admin: Must match schoolId<br>• Super Admin: Allowed |
| Delete Grade | • Only School Admin and Super Admin<br>• School Admin: Must match schoolId |
| View Grade | • Student: Must be own grade<br>• Parent: Must be child's grade<br>• Teacher: Must be assigned student<br>• School Admin: Must match schoolId<br>• Super Admin: Allowed |

---

## 🔗 Microservices Integration

### Feign Client Architecture

```
Grades Service
    │
    ├─→ Student Service (Port 8081)
    │   └── Validate student exists
    │   └── Get student details
    │   └── Verify school assignment
    │
    ├─→ Exam Service (Port 8084)
    │   └── Validate exam exists
    │   └── Get exam details
    │
    └─→ Teacher Service (Port 8082)
        └── Validate teacher exists
        └── Get assigned students
        └── Verify class assignments
```

### Feign Client Configuration

```java
@FeignClient(name = "student-service", url = "${student.service.url}")
public interface StudentServiceClient {
    @GetMapping("/api/v1/students/{studentId}")
    StudentResponse getStudentById(
        @PathVariable UUID studentId,
        @RequestHeader("Authorization") String token
    );
}
```

**Features:**
- Automatic request/response serialization
- JWT token propagation
- Error handling
- Retry logic (configurable)

---

## 📊 Data Flow Diagrams

### Grade Calculation Flow

```
Input: marksObtained, totalMarks
    ↓
Validate: marksObtained ≥ 0
    ↓
Validate: totalMarks > 0
    ↓
Validate: marksObtained ≤ totalMarks
    ↓
Calculate: percentage = (marksObtained / totalMarks) × 100
    ↓
Determine Grade Value:
    ≥ 90% → A+
    ≥ 80% → A
    ≥ 70% → B
    ≥ 60% → C
    ≥ 50% → D
    < 50% → F
    ↓
Return: percentage, gradeValue
```

### Dashboard Aggregation Flow

```
Student Dashboard Request
    ↓
Query: Average Percentage
    ↓
Query: Grade Distribution (GROUP BY grade_value)
    ↓
Query: Recent Grades (ORDER BY created_at DESC LIMIT 5)
    ↓
Aggregate Results
    ↓
Return Dashboard DTO
```

---

## 🧪 Testing Strategy

### Unit Tests
- **GradeCalculator**: Test all grade calculation scenarios
- **Service Layer**: Mock dependencies, test business logic
- **Repository**: Test custom queries

### Integration Tests
- **Controller**: Test endpoints with MockMvc
- **Security**: Test JWT authentication and authorization
- **Database**: Test with H2 in-memory database

### Test Coverage Goals
- Service Layer: 90%+
- Controller Layer: 85%+
- Utility Classes: 95%+

---

## 🚀 Performance Considerations

### Optimization Strategies

1. **Database Indexing**
   - Indexes on foreign keys
   - Composite index on unique constraint
   - Index on status for soft delete filtering

2. **Query Optimization**
   - Use pagination for large result sets
   - Aggregate queries for dashboards
   - Avoid N+1 query problems

3. **Caching** (Future Enhancement)
   - Cache student dashboard data
   - Cache teacher statistics
   - TTL-based invalidation

4. **Connection Pooling**
   - HikariCP for database connections
   - Feign client connection pooling

---

## 📈 Scalability

### Horizontal Scaling
- Stateless design allows multiple instances
- Load balancer distributes requests
- Shared PostgreSQL database

### Vertical Scaling
- Increase JVM heap size
- Optimize database queries
- Add database read replicas

---

## 🔍 Monitoring & Observability

### Logging
- Structured logging with SLF4J
- Log levels: DEBUG, INFO, WARN, ERROR
- Request/Response logging

### Metrics (via Actuator)
- `/actuator/health` - Health check
- `/actuator/metrics` - Application metrics
- `/actuator/info` - Application info

### Future Enhancements
- Distributed tracing (Zipkin/Jaeger)
- Application Performance Monitoring (APM)
- Custom business metrics

---

## 🛡️ Error Handling Strategy

### Exception Hierarchy

```
RuntimeException
├── GradeNotFoundException (404)
├── DuplicateGradeEntryException (409)
├── UnauthorizedGradeAccessException (403)
└── InvalidMarksException (400)
```

### Global Exception Handler

```
@RestControllerAdvice
GlobalExceptionHandler
├── Handle Custom Exceptions
├── Handle Validation Exceptions
├── Handle Generic Exceptions
└── Return Standardized Error Response
```

---

## 🔄 Future Enhancements

1. **Event-Driven Architecture**
   - Publish grade creation events
   - Subscribe to student/exam updates
   - Use message queue (RabbitMQ/Kafka)

2. **Advanced Analytics**
   - Trend analysis
   - Predictive analytics
   - Performance insights

3. **Bulk Operations**
   - Bulk grade import
   - Batch processing
   - Excel/CSV support

4. **Notifications**
   - Email notifications for grade updates
   - Parent notifications
   - Low performance alerts

5. **Audit Trail**
   - Track all grade modifications
   - Maintain history
   - Compliance reporting

---

## 📚 Technology Decisions

| Technology | Reason |
|------------|--------|
| Spring Boot | Rapid development, production-ready features |
| PostgreSQL | ACID compliance, JSON support, scalability |
| JWT | Stateless authentication, microservices-friendly |
| MapStruct | Type-safe, high-performance mapping |
| OpenFeign | Declarative REST client, easy integration |
| Swagger/OpenAPI | API documentation, testing interface |
| Lombok | Reduce boilerplate code |
| JUnit 5 | Modern testing framework |

---

## 🎯 Design Principles

1. **Single Responsibility**: Each class has one reason to change
2. **Open/Closed**: Open for extension, closed for modification
3. **Dependency Inversion**: Depend on abstractions, not concretions
4. **DRY**: Don't Repeat Yourself
5. **KISS**: Keep It Simple, Stupid
6. **YAGNI**: You Aren't Gonna Need It

---

## 📖 API Versioning Strategy

Current: `/api/v1/grades`

Future versions will maintain backward compatibility:
- `/api/v2/grades` - New features
- `/api/v1/grades` - Maintained for existing clients

---

## 🔒 Security Best Practices

1. **Input Validation**: All inputs validated
2. **SQL Injection Prevention**: JPA parameterized queries
3. **XSS Prevention**: Response encoding
4. **CSRF Protection**: Disabled for stateless API
5. **Rate Limiting**: (Future) Prevent abuse
6. **Secrets Management**: Environment variables for sensitive data

---

This architecture ensures the Grades Service is maintainable, scalable, secure, and follows industry best practices for microservices development.
