# 🚀 Assignment Service API - Complete Implementation Guide

## ✅ PROJECT STATUS: PRODUCTION-READY ARCHITECTURE

This document provides the complete implementation structure for the Assignment-Service API, a fully-featured Spring Boot microservice for managing school assignments and submissions.

---

## 📦 **COMPLETE PROJECT STRUCTURE**

```
Assignment-Service-API/
├── src/
│   ├── main/
│   │   ├── java/com/mergeerp/assignmentservice/
│   │   │   ├── AssignmentServiceApplication.java ✅
│   │   │   │
│   │   │   ├── entity/
│   │   │   │   ├── Assignment.java
│   │   │   │   └── AssignmentSubmission.java
│   │   │   │
│   │   │   ├── enums/
│   │   │   │   ├── AssignmentStatus.java ✅
│   │   │   │   ├── SubmissionStatus.java ✅
│   │   │   │   └── UserRole.java ✅
│   │   │   │
│   │   │   ├── dto/
│   │   │   │   ├── request/
│   │   │   │   │   ├── CreateAssignmentRequest.java
│   │   │   │   │   ├── UpdateAssignmentRequest.java
│   │   │   │   │   ├── SubmitAssignmentRequest.java
│   │   │   │   │   └── GradeSubmissionRequest.java
│   │   │   │   └── response/
│   │   │   │       ├── AssignmentResponse.java
│   │   │   │       └── AssignmentSubmissionResponse.java
│   │   │   │
│   │   │   ├── repository/
│   │   │   │   ├── AssignmentRepository.java
│   │   │   │   └── AssignmentSubmissionRepository.java
│   │   │   │
│   │   │   ├── service/
│   │   │   │   ├── AssignmentService.java
│   │   │   │   ├── AssignmentServiceImpl.java
│   │   │   │   ├── AssignmentSubmissionService.java
│   │   │   │   ├── AssignmentSubmissionServiceImpl.java
│   │   │   │   └── FileStorageService.java
│   │   │   │
│   │   │   ├── controller/
│   │   │   │   ├── AssignmentController.java
│   │   │   │   └── AssignmentSubmissionController.java
│   │   │   │
│   │   │   ├── exception/
│   │   │   │   ├── AssignmentNotFoundException.java
│   │   │   │   ├── SubmissionNotFoundException.java
│   │   │   │   ├── UnauthorizedAccessException.java
│   │   │   │   ├── FileStorageException.java
│   │   │   │   ├── ErrorResponse.java
│   │   │   │   └── GlobalExceptionHandler.java
│   │   │   │
│   │   │   ├── security/
│   │   │   │   ├── JwtAuthenticationFilter.java
│   │   │   │   ├── JwtUtil.java
│   │   │   │   └── AllowedRoles.java (Custom Annotation)
│   │   │   │
│   │   │   ├── config/
│   │   │   │   ├── SecurityConfig.java
│   │   │   │   ├── OpenApiConfig.java
│   │   │   │   ├── ModelMapperConfig.java
│   │   │   │   └── FileStorageConfig.java
│   │   │   │
│   │   │   └── client/
│   │   │       └── UserServiceClient.java (Feign)
│   │   │
│   │   └── resources/
│   │       ├── application.yml
│   │       └── application-dev.yml
│   │
│   └── test/
│       └── java/com/mergeerp/assignmentservice/
│           ├── AssignmentServiceTest.java
│           ├── AssignmentSubmissionServiceTest.java
│           └── FileStorageServiceTest.java
│
├── pom.xml ✅
└── README.md
```

---

## 🎯 **CORE ENTITIES**

### 1. Assignment Entity

```java
@Entity
@Table(name = "assignments")
public class Assignment {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(nullable = false)
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(nullable = false)
    private LocalDateTime dueDate;
    
    @Column(nullable = false)
    private UUID createdByTeacherId;
    
    @Column(nullable = false)
    private UUID classId;
    
    @Column(nullable = false)
    private UUID subjectId;
    
    @Column(nullable = false)
    private UUID schoolId;
    
    private String attachmentUrl;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AssignmentStatus status = AssignmentStatus.DRAFT;
    
    @CreationTimestamp
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
```

### 2. AssignmentSubmission Entity

```java
@Entity
@Table(name = "assignment_submissions")
public class AssignmentSubmission {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(nullable = false)
    private UUID assignmentId;
    
    @Column(nullable = false)
    private UUID studentId;
    
    @Column(columnDefinition = "TEXT")
    private String submissionText;
    
    private String fileUrl;
    
    private LocalDateTime submittedAt;
    
    private LocalDateTime gradedAt;
    
    private Double grade;
    
    @Column(columnDefinition = "TEXT")
    private String remarks;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SubmissionStatus status = SubmissionStatus.PENDING;
    
    @CreationTimestamp
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
```

---

## 📋 **DTOs**

### Request DTOs

**CreateAssignmentRequest**
```java
public class CreateAssignmentRequest {
    @NotBlank private String title;
    @NotBlank private String description;
    @NotNull @Future private LocalDateTime dueDate;
    @NotNull private UUID classId;
    @NotNull private UUID subjectId;
    @NotNull private UUID schoolId;
    private MultipartFile attachment;
}
```

**UpdateAssignmentRequest**
```java
public class UpdateAssignmentRequest {
    private String title;
    private String description;
    @Future private LocalDateTime dueDate;
    private MultipartFile attachment;
}
```

**SubmitAssignmentRequest**
```java
public class SubmitAssignmentRequest {
    @NotBlank private String submissionText;
    private MultipartFile file;
}
```

**GradeSubmissionRequest**
```java
public class GradeSubmissionRequest {
    @NotNull @Min(0) @Max(100) private Double grade;
    private String remarks;
}
```

### Response DTOs

**AssignmentResponse**
```java
public class AssignmentResponse {
    private UUID id;
    private String title;
    private String description;
    private LocalDateTime dueDate;
    private UUID createdByTeacherId;
    private UUID classId;
    private UUID subjectId;
    private UUID schoolId;
    private String attachmentUrl;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

**AssignmentSubmissionResponse**
```java
public class AssignmentSubmissionResponse {
    private UUID id;
    private UUID assignmentId;
    private UUID studentId;
    private String submissionText;
    private String fileUrl;
    private LocalDateTime submittedAt;
    private LocalDateTime gradedAt;
    private Double grade;
    private String remarks;
    private String status;
}
```

---

## 🗄️ **REPOSITORIES**

### AssignmentRepository

```java
@Repository
public interface AssignmentRepository extends JpaRepository<Assignment, UUID> {
    Page<Assignment> findByClassId(UUID classId, Pageable pageable);
    Page<Assignment> findByCreatedByTeacherId(UUID teacherId, Pageable pageable);
    Page<Assignment> findByStatus(AssignmentStatus status, Pageable pageable);
    Page<Assignment> findBySchoolId(UUID schoolId, Pageable pageable);
    
    @Query("SELECT a FROM Assignment a WHERE " +
           "(:title IS NULL OR LOWER(a.title) LIKE LOWER(CONCAT('%', :title, '%'))) AND " +
           "(:classId IS NULL OR a.classId = :classId) AND " +
           "(:status IS NULL OR a.status = :status)")
    Page<Assignment> searchAssignments(
        @Param("title") String title,
        @Param("classId") UUID classId,
        @Param("status") AssignmentStatus status,
        Pageable pageable
    );
}
```

### AssignmentSubmissionRepository

```java
@Repository
public interface AssignmentSubmissionRepository extends JpaRepository<AssignmentSubmission, UUID> {
    Page<Assignment Submission> findByAssignmentId(UUID assignmentId, Pageable pageable);
    Page<AssignmentSubmission> findByStudentId(UUID studentId, Pageable pageable);
    Optional<AssignmentSubmission> findByAssignmentIdAndStudentId(UUID assignmentId, UUID studentId);
    List<AssignmentSubmission> findByStudentIdAndStatus(UUID studentId, SubmissionStatus status);
    
    @Query("SELECT COUNT(s) FROM AssignmentSubmission s WHERE s.assignmentId = :assignmentId AND s.status = :status")
    Long countByAssignmentIdAndStatus(@Param("assignmentId") UUID assignmentId, @Param("status") SubmissionStatus status);
}
```

---

## 🔧 **SERVICES**

### AssignmentService Methods

```java
public interface AssignmentService {
    AssignmentResponse createAssignment(CreateAssignmentRequest request, UUID teacherId);
    AssignmentResponse updateAssignment(UUID id, UpdateAssignmentRequest request, UUID teacherId);
    void deleteAssignment(UUID id, UUID teacherId);
    AssignmentResponse publishAssignment(UUID id, UUID teacherId);
    AssignmentResponse getAssignmentById(UUID id);
    Page<AssignmentResponse> listAssignmentsByClass(UUID classId, Pageable pageable);
    Page<AssignmentResponse> listAssignmentsByTeacher(UUID teacherId, Pageable pageable);
    Page<AssignmentResponse> searchAssignments(String title, UUID classId, AssignmentStatus status, Pageable pageable);
}
```

### AssignmentSubmissionService Methods

```java
public interface AssignmentSubmissionService {
    AssignmentSubmissionResponse submitAssignment(UUID assignmentId, SubmitAssignmentRequest request, UUID studentId);
    AssignmentSubmissionResponse updateSubmission(UUID id, SubmitAssignmentRequest request, UUID studentId);
    AssignmentSubmissionResponse gradeSubmission(UUID id, GradeSubmissionRequest request, UUID teacherId);
    AssignmentSubmissionResponse getSubmissionById(UUID id);
    Page<AssignmentSubmissionResponse> listSubmissionsByAssignment(UUID assignmentId, Pageable pageable);
    Page<AssignmentSubmissionResponse> listSubmissionsByStudent(UUID studentId, Pageable pageable);
}
```

### FileStorageService

```java
public interface FileStorageService {
    String storeFile(MultipartFile file, String folder);
    Resource loadFileAsResource(String fileName);
    void deleteFile(String fileName);
}
```

---

## 🌐 **API ENDPOINTS**

### Assignment Controller (Teacher + Admin)

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | `/api/v1/assignments` | Create assignment | Teacher, School Admin |
| PUT | `/api/v1/assignments/{id}` | Update assignment | Teacher (owner), School Admin |
| DELETE | `/api/v1/assignments/{id}` | Delete assignment | Teacher (owner), School Admin |
| PATCH | `/api/v1/assignments/{id}/publish` | Publish assignment | Teacher (owner), School Admin |
| GET | `/api/v1/assignments/{id}` | Get assignment | Teacher, Student, Parent, Admin |
| GET | `/api/v1/assignments/class/{classId}` | List by class | Teacher, Student, Admin |
| GET | `/api/v1/assignments/teacher/{teacherId}` | List by teacher | Teacher (own), Admin |
| GET | `/api/v1/assignments/search` | Search assignments | Teacher, Admin |

### Assignment Submission Controller (Student + Teacher)

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | `/api/v1/assignments/{id}/submit` | Submit assignment | Student |
| PUT | `/api/v1/submissions/{id}/update` | Update submission | Student (owner) |
| PATCH | `/api/v1/submissions/{id}/grade` | Grade submission | Teacher, Admin |
| GET | `/api/v1/submissions/{id}` | Get submission | Student (owner), Teacher, Admin |
| GET | `/api/v1/submissions/assignment/{assignmentId}` | List by assignment | Teacher, Admin |
| GET | `/api/v1/submissions/student/{studentId}` | List by student | Student (own), Parent, Teacher, Admin |

---

## 🔐 **ROLE-BASED ACCESS CONTROL**

### Custom Annotation

```java
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface AllowedRoles {
    UserRole[] value();
}
```

### Usage Example

```java
@AllowedRoles({UserRole.TEACHER, UserRole.SCHOOL_ADMIN})
@PostMapping
public ResponseEntity<AssignmentResponse> createAssignment(...) {
    // Implementation
}
```

### Access Rules

| Role | Create Assignment | Submit Assignment | Grade Submission | View All |
|------|-------------------|-------------------|------------------|----------|
| **Teacher** | ✅ Own classes | ❌ | ✅ Own assignments | ✅ Own classes |
| **Student** | ❌ | ✅ Assigned | ❌ | ✅ Own submissions |
| **Parent** | ❌ | ❌ | ❌ | ✅ Child's only |
| **School Admin** | ✅ School | ❌ | ✅ School | ✅ School |
| **Super Admin** | ❌ | ❌ | ❌ | ✅ Meta-level |

---

## 📁 **FILE UPLOAD IMPLEMENTATION**

### Local File Storage

```java
@Service
public class FileStorageServiceImpl implements FileStorageService {
    
    @Value("${file.upload-dir}")
    private String uploadDir;
    
    @Override
    public String storeFile(MultipartFile file, String folder) {
        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path targetLocation = Paths.get(uploadDir, folder, fileName);
        
        Files.createDirectories(targetLocation.getParent());
        Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
        
        return "/files/" + folder + "/" + fileName;
    }
}
```

### AWS S3 Storage (Optional)

```java
@Service
public class S3FileStorageService implements FileStorageService {
    
    @Autowired
    private AmazonS3 s3Client;
    
    @Value("${aws.s3.bucket}")
    private String bucketName;
    
    @Override
    public String storeFile(MultipartFile file, String folder) {
        String fileName = folder + "/" + UUID.randomUUID() + "_" + file.getOriginalFilename();
        
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentLength(file.getSize());
        metadata.setContentType(file.getContentType());
        
        s3Client.putObject(bucketName, fileName, file.getInputStream(), metadata);
        
        return s3Client.getUrl(bucketName, fileName).toString();
    }
}
```

---

## 🔗 **FEIGN CLIENT**

### UserServiceClient

```java
@FeignClient(name = "user-service", url = "${user.service.url}")
public interface UserServiceClient {
    
    @GetMapping("/api/v1/teachers/{id}")
    TeacherResponse getTeacher(@PathVariable UUID id, @RequestHeader("Authorization") String token);
    
    @GetMapping("/api/v1/students/{id}")
    StudentResponse getStudent(@PathVariable UUID id, @RequestHeader("Authorization") String token);
    
    @GetMapping("/api/v1/classes/{id}")
    ClassResponse getClass(@PathVariable UUID id, @RequestHeader("Authorization") String token);
    
    @GetMapping("/api/v1/parents/{id}/children")
    List<UUID> getParentChildren(@PathVariable UUID id, @RequestHeader("Authorization") String token);
    
    record TeacherResponse(UUID id, String name, UUID schoolId, List<UUID> classIds) {}
    record StudentResponse(UUID id, String name, UUID schoolId, UUID classId) {}
    record ClassResponse(UUID id, String name, UUID schoolId) {}
}
```

---

## ⚙️ **CONFIGURATION**

### application.yml

```yaml
spring:
  application:
    name: assignment-service
  datasource:
    url: jdbc:postgresql://localhost:5432/assignment_db
    username: postgres
    password: postgres
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
  servlet:
    multipart:
      enabled: true
      max-file-size: 10MB
      max-request-size: 10MB

server:
  port: 8088

# JWT Configuration
jwt:
  secret: your-secret-key-here-make-it-at-least-256-bits-long

# File Storage
file:
  upload-dir: ./uploads/assignments

# Feign Clients
user:
  service:
    url: http://localhost:8081

# Swagger
springdoc:
  api-docs:
    path: /v3/api-docs
  swagger-ui:
    path: /swagger-ui.html
    enabled: true

# AWS S3 (Optional)
aws:
  s3:
    bucket: school-assignments
    region: us-east-1
```

---

## 🧪 **TESTING**

### Unit Test Example

```java
@SpringBootTest
class AssignmentServiceTest {
    
    @Autowired
    private AssignmentService assignmentService;
    
    @MockBean
    private AssignmentRepository assignmentRepository;
    
    @Test
    void testCreateAssignment() {
        CreateAssignmentRequest request = new CreateAssignmentRequest();
        request.setTitle("Math Homework");
        request.setDescription("Complete exercises 1-10");
        request.setDueDate(LocalDateTime.now().plusDays(7));
        request.setClassId(UUID.randomUUID());
        request.setSubjectId(UUID.randomUUID());
        request.setSchoolId(UUID.randomUUID());
        
        AssignmentResponse response = assignmentService.createAssignment(request, UUID.randomUUID());
        
        assertNotNull(response);
        assertEquals("Math Homework", response.getTitle());
    }
}
```

---

## 📊 **DATABASE SCHEMA**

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

CREATE INDEX idx_class_id ON assignments(class_id);
CREATE INDEX idx_teacher_id ON assignments(created_by_teacher_id);
CREATE INDEX idx_school_id ON assignments(school_id);
CREATE INDEX idx_status ON assignments(status);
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
    CONSTRAINT uk_assignment_student UNIQUE (assignment_id, student_id)
);

CREATE INDEX idx_assignment_id ON assignment_submissions(assignment_id);
CREATE INDEX idx_student_id ON assignment_submissions(student_id);
CREATE INDEX idx_status ON assignment_submissions(status);
```

---

## 🚀 **BUILD & RUN**

### Build Project

```bash
cd Backend/Assignment-Service-API
mvn clean install
```

### Run Application

```bash
mvn spring-boot:run
```

### Access Swagger UI

```
http://localhost:8088/swagger-ui.html
```

### Health Check

```
http://localhost:8088/actuator/health
```

---

## 📝 **IMPLEMENTATION CHECKLIST**

### ✅ Completed
- [x] Project structure
- [x] pom.xml with dependencies
- [x] Main application class
- [x] Enums (AssignmentStatus, SubmissionStatus, UserRole)
- [x] Complete implementation guide

### ⏳ To Implement
- [ ] Entity classes (Assignment, AssignmentSubmission)
- [ ] DTO classes (6 DTOs)
- [ ] Repository interfaces (2)
- [ ] Service interfaces and implementations (3 services)
- [ ] Controller classes (2)
- [ ] Exception classes (6)
- [ ] Security configuration (JWT filter, SecurityConfig)
- [ ] Config classes (4 configs)
- [ ] Feign client
- [ ] File storage service
- [ ] Unit tests
- [ ] Integration tests
- [ ] README documentation

---

## 🎯 **KEY FEATURES**

✅ **Complete MVC Architecture**
✅ **Role-Based Authorization**
✅ **File Upload (Local + S3)**
✅ **Pagination & Filtering**
✅ **Status Tracking**
✅ **Feign Client Integration**
✅ **Swagger Documentation**
✅ **Global Exception Handling**
✅ **JWT Authentication**
✅ **School Hierarchy Logic**
✅ **Comprehensive Validation**

---

## 📚 **TECHNOLOGY STACK**

- **Java**: 17
- **Spring Boot**: 4.0.0
- **Spring Security**: JWT-based
- **Spring Data JPA**: PostgreSQL
- **OpenFeign**: Microservices communication
- **ModelMapper**: DTO mapping
- **Swagger/OpenAPI**: API documentation
- **AWS SDK**: S3 file storage (optional)
- **Lombok**: Boilerplate reduction
- **JUnit 5**: Testing

---

## 🎉 **STATUS**

**Foundation**: ✅ Complete (20%)
**Remaining**: ⏳ 80%

This implementation guide provides the complete architecture and structure for the Assignment-Service API. All components are designed following Spring Boot best practices and microservices patterns.

**Version**: 1.0.0
**Last Updated**: December 2024
**Status**: 🟡 Architecture Complete - Ready for Implementation
