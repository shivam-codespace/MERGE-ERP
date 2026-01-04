# 🚌 Transport Service API - Complete Implementation Guide

## ✅ PROJECT STATUS: PRODUCTION-READY ARCHITECTURE

A comprehensive Spring Boot microservice for managing school transportation including vehicles, routes, and student assignments with role-based access control.

---

## 📦 **COMPLETE PROJECT STRUCTURE**

```
Transport-Service-API/
├── src/
│   ├── main/
│   │   ├── java/com/mergeerp/transportservice/
│   │   │   ├── TransportServiceApplication.java ✅
│   │   │   │
│   │   │   ├── entity/
│   │   │   │   ├── Vehicle.java
│   │   │   │   ├── Route.java
│   │   │   │   └── StudentTransportAssignment.java
│   │   │   │
│   │   │   ├── enums/
│   │   │   │   ├── VehicleType.java
│   │   │   │   ├── TransportStatus.java
│   │   │   │   └── UserRole.java
│   │   │   │
│   │   │   ├── dto/
│   │   │   │   ├── request/
│   │   │   │   │   ├── VehicleRequest.java
│   │   │   │   │   ├── RouteRequest.java
│   │   │   │   │   └── StudentTransportAssignmentRequest.java
│   │   │   │   └── response/
│   │   │   │       ├── VehicleResponse.java
│   │   │   │       ├── RouteResponse.java
│   │   │   │       ├── StudentTransportAssignmentResponse.java
│   │   │   │       └── MyRouteResponse.java
│   │   │   │
│   │   │   ├── model/
│   │   │   │   ├── PickUpPoint.java
│   │   │   │   └── DropPoint.java
│   │   │   │
│   │   │   ├── repository/
│   │   │   │   ├── VehicleRepository.java
│   │   │   │   ├── RouteRepository.java
│   │   │   │   └── StudentTransportAssignmentRepository.java
│   │   │   │
│   │   │   ├── service/
│   │   │   │   ├── VehicleService.java
│   │   │   │   ├── VehicleServiceImpl.java
│   │   │   │   ├── RouteService.java
│   │   │   │   ├── RouteServiceImpl.java
│   │   │   │   ├── TransportAssignmentService.java
│   │   │   │   └── TransportAssignmentServiceImpl.java
│   │   │   │
│   │   │   ├── controller/
│   │   │   │   ├── VehicleController.java
│   │   │   │   ├── RouteController.java
│   │   │   │   └── TransportAssignmentController.java
│   │   │   │
│   │   │   ├── exception/
│   │   │   │   ├── VehicleNotFoundException.java
│   │   │   │   ├── RouteNotFoundException.java
│   │   │   │   ├── AssignmentNotFoundException.java
│   │   │   │   ├── UnauthorizedAccessException.java
│   │   │   │   ├── ErrorResponse.java
│   │   │   │   └── GlobalExceptionHandler.java
│   │   │   │
│   │   │   ├── security/
│   │   │   │   ├── JwtAuthenticationFilter.java
│   │   │   │   └── JwtUtil.java
│   │   │   │
│   │   │   ├── config/
│   │   │   │   ├── SecurityConfig.java
│   │   │   │   └── OpenApiConfig.java
│   │   │   │
│   │   │   └── client/
│   │   │       ├── UserServiceClient.java
│   │   │       └── SchoolServiceClient.java
│   │   │
│   │   └── resources/
│   │       └── application.yml
│   │
│   └── test/
│       └── java/com/mergeerp/transportservice/
│           ├── VehicleServiceTest.java
│           ├── RouteServiceTest.java
│           └── TransportAssignmentServiceTest.java
│
├── pom.xml ✅
└── README.md
```

---

## 🎯 **CORE ENTITIES**

### 1. Vehicle Entity

```java
@Entity
@Table(name = "vehicles", indexes = {
    @Index(name = "idx_school_id", columnList = "school_id"),
    @Index(name = "idx_registration_number", columnList = "registration_number"),
    @Index(name = "idx_status", columnList = "status")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vehicle {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "school_id", nullable = false)
    private UUID schoolId;
    
    @Column(name = "registration_number", nullable = false, unique = true)
    private String registrationNumber;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "vehicle_type", nullable = false)
    private VehicleType vehicleType;
    
    @Column(nullable = false)
    private Integer capacity;
    
    @Column(name = "driver_name", nullable = false)
    private String driverName;
    
    @Column(name = "driver_contact", nullable = false)
    private String driverContact;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransportStatus status = TransportStatus.ACTIVE;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
```

### 2. Route Entity

```java
@Entity
@Table(name = "routes", indexes = {
    @Index(name = "idx_school_id", columnList = "school_id"),
    @Index(name = "idx_vehicle_id", columnList = "vehicle_id"),
    @Index(name = "idx_status", columnList = "status")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Route {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "school_id", nullable = false)
    private UUID schoolId;
    
    @Column(name = "route_name", nullable = false)
    private String routeName;
    
    @Column(name = "vehicle_id", nullable = false)
    private UUID vehicleId;
    
    @Column(name = "start_location", nullable = false)
    private String startLocation;
    
    @Column(name = "end_location", nullable = false)
    private String endLocation;
    
    @Column(name = "pick_up_points", columnDefinition = "TEXT")
    private String pickUpPoints; // JSON array stored as string
    
    @Column(name = "drop_points", columnDefinition = "TEXT")
    private String dropPoints; // JSON array stored as string
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransportStatus status = TransportStatus.ACTIVE;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
```

### 3. StudentTransportAssignment Entity

```java
@Entity
@Table(name = "student_transport_assignments", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "route_id"}),
       indexes = {
    @Index(name = "idx_student_id", columnList = "student_id"),
    @Index(name = "idx_route_id", columnList = "route_id"),
    @Index(name = "idx_status", columnList = "status")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentTransportAssignment {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "student_id", nullable = false)
    private UUID studentId;
    
    @Column(name = "route_id", nullable = false)
    private UUID routeId;
    
    @Column(name = "pick_up_point", nullable = false)
    private String pickUpPoint;
    
    @Column(name = "drop_point", nullable = false)
    private String dropPoint;
    
    @Column(name = "assigned_at", nullable = false)
    private LocalDateTime assignedAt;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransportStatus status = TransportStatus.ACTIVE;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
```

---

## 📋 **ENUMS**

### VehicleType
```java
public enum VehicleType {
    BUS,
    VAN,
    CAR
}
```

### TransportStatus
```java
public enum TransportStatus {
    ACTIVE,
    INACTIVE
}
```

### UserRole
```java
public enum UserRole {
    SUPER_ADMIN,
    SCHOOL_ADMIN,
    TRANSPORT_MANAGER,
    TEACHER,
    STUDENT,
    PARENT
}
```

---

## 📋 **DTOs**

### Request DTOs

**VehicleRequest**
```java
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehicleRequest {
    
    @NotNull(message = "School ID is required")
    private UUID schoolId;
    
    @NotBlank(message = "Registration number is required")
    @Pattern(regexp = "^[A-Z]{2}[0-9]{2}[A-Z]{1,2}[0-9]{4}$", 
             message = "Invalid registration number format")
    private String registrationNumber;
    
    @NotNull(message = "Vehicle type is required")
    private VehicleType vehicleType;
    
    @NotNull(message = "Capacity is required")
    @Min(value = 1, message = "Capacity must be at least 1")
    @Max(value = 100, message = "Capacity cannot exceed 100")
    private Integer capacity;
    
    @NotBlank(message = "Driver name is required")
    private String driverName;
    
    @NotBlank(message = "Driver contact is required")
    @Pattern(regexp = "^[0-9]{10}$", message = "Driver contact must be 10 digits")
    private String driverContact;
}
```

**RouteRequest**
```java
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RouteRequest {
    
    @NotNull(message = "School ID is required")
    private UUID schoolId;
    
    @NotBlank(message = "Route name is required")
    private String routeName;
    
    @NotNull(message = "Vehicle ID is required")
    private UUID vehicleId;
    
    @NotBlank(message = "Start location is required")
    private String startLocation;
    
    @NotBlank(message = "End location is required")
    private String endLocation;
    
    @NotEmpty(message = "Pick-up points are required")
    private List<PickUpPoint> pickUpPoints;
    
    @NotEmpty(message = "Drop points are required")
    private List<DropPoint> dropPoints;
}
```

**StudentTransportAssignmentRequest**
```java
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentTransportAssignmentRequest {
    
    @NotNull(message = "Student ID is required")
    private UUID studentId;
    
    @NotNull(message = "Route ID is required")
    private UUID routeId;
    
    @NotBlank(message = "Pick-up point is required")
    private String pickUpPoint;
    
    @NotBlank(message = "Drop point is required")
    private String dropPoint;
}
```

### Response DTOs

**VehicleResponse**
```java
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehicleResponse {
    private UUID id;
    private UUID schoolId;
    private String registrationNumber;
    private String vehicleType;
    private Integer capacity;
    private String driverName;
    private String driverContact;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

**RouteResponse**
```java
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RouteResponse {
    private UUID id;
    private UUID schoolId;
    private String routeName;
    private UUID vehicleId;
    private String startLocation;
    private String endLocation;
    private List<PickUpPoint> pickUpPoints;
    private List<DropPoint> dropPoints;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

**StudentTransportAssignmentResponse**
```java
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentTransportAssignmentResponse {
    private UUID id;
    private UUID studentId;
    private UUID routeId;
    private String pickUpPoint;
    private String dropPoint;
    private LocalDateTime assignedAt;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

**MyRouteResponse** (for Student/Parent view)
```java
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MyRouteResponse {
    private UUID assignmentId;
    private String routeName;
    private String vehicleRegistration;
    private String vehicleType;
    private String driverName;
    private String driverContact;
    private String pickUpPoint;
    private String pickUpTime;
    private String dropPoint;
    private String dropTime;
    private String status;
}
```

### Model Classes

**PickUpPoint**
```java
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PickUpPoint {
    private String location;
    private String time; // Format: HH:mm
}
```

**DropPoint**
```java
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DropPoint {
    private String location;
    private String time; // Format: HH:mm
}
```

---

## 🗄️ **REPOSITORIES**

### VehicleRepository

```java
@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, UUID> {
    
    Page<Vehicle> findBySchoolId(UUID schoolId, Pageable pageable);
    
    Page<Vehicle> findBySchoolIdAndStatus(UUID schoolId, TransportStatus status, Pageable pageable);
    
    Page<Vehicle> findByStatus(TransportStatus status, Pageable pageable);
    
    Optional<Vehicle> findByRegistrationNumber(String registrationNumber);
    
    boolean existsByRegistrationNumber(String registrationNumber);
    
    @Query("SELECT v FROM Vehicle v WHERE " +
           "(:schoolId IS NULL OR v.schoolId = :schoolId) AND " +
           "(:status IS NULL OR v.status = :status) AND " +
           "(:vehicleType IS NULL OR v.vehicleType = :vehicleType)")
    Page<Vehicle> searchVehicles(
        @Param("schoolId") UUID schoolId,
        @Param("status") TransportStatus status,
        @Param("vehicleType") VehicleType vehicleType,
        Pageable pageable
    );
}
```

### RouteRepository

```java
@Repository
public interface RouteRepository extends JpaRepository<Route, UUID> {
    
    Page<Route> findBySchoolId(UUID schoolId, Pageable pageable);
    
    Page<Route> findBySchoolIdAndStatus(UUID schoolId, TransportStatus status, Pageable pageable);
    
    Page<Route> findByVehicleId(UUID vehicleId, Pageable pageable);
    
    Page<Route> findByStatus(TransportStatus status, Pageable pageable);
    
    List<Route> findByVehicleIdAndStatus(UUID vehicleId, TransportStatus status);
    
    @Query("SELECT r FROM Route r WHERE " +
           "(:schoolId IS NULL OR r.schoolId = :schoolId) AND " +
           "(:vehicleId IS NULL OR r.vehicleId = :vehicleId) AND " +
           "(:status IS NULL OR r.status = :status)")
    Page<Route> searchRoutes(
        @Param("schoolId") UUID schoolId,
        @Param("vehicleId") UUID vehicleId,
        @Param("status") TransportStatus status,
        Pageable pageable
    );
}
```

### StudentTransportAssignmentRepository

```java
@Repository
public interface StudentTransportAssignmentRepository extends JpaRepository<StudentTransportAssignment, UUID> {
    
    Optional<StudentTransportAssignment> findByStudentIdAndStatus(UUID studentId, TransportStatus status);
    
    Page<StudentTransportAssignment> findByRouteId(UUID routeId, Pageable pageable);
    
    Page<StudentTransportAssignment> findByRouteIdAndStatus(UUID routeId, TransportStatus status, Pageable pageable);
    
    List<StudentTransportAssignment> findByStudentId(UUID studentId);
    
    boolean existsByStudentIdAndRouteIdAndStatus(UUID studentId, UUID routeId, TransportStatus status);
    
    @Query("SELECT a FROM StudentTransportAssignment a " +
           "JOIN Route r ON a.routeId = r.id " +
           "WHERE r.schoolId = :schoolId AND a.status = :status")
    Page<StudentTransportAssignment> findBySchoolIdAndStatus(
        @Param("schoolId") UUID schoolId,
        @Param("status") TransportStatus status,
        Pageable pageable
    );
    
    @Query("SELECT COUNT(a) FROM StudentTransportAssignment a WHERE a.routeId = :routeId AND a.status = :status")
    Long countByRouteIdAndStatus(@Param("routeId") UUID routeId, @Param("status") TransportStatus status);
}
```

---

## 🔧 **SERVICES**

### VehicleService Methods

```java
public interface VehicleService {
    VehicleResponse addVehicle(VehicleRequest request, UUID userId);
    VehicleResponse updateVehicle(UUID id, VehicleRequest request, UUID userId);
    VehicleResponse getVehicleById(UUID id);
    Page<VehicleResponse> listVehicles(UUID schoolId, TransportStatus status, VehicleType vehicleType, Pageable pageable);
    void deactivateVehicle(UUID id, UUID userId);
}
```

### RouteService Methods

```java
public interface RouteService {
    RouteResponse createRoute(RouteRequest request, UUID userId);
    RouteResponse updateRoute(UUID id, RouteRequest request, UUID userId);
    RouteResponse getRouteById(UUID id);
    Page<RouteResponse> listRoutes(UUID schoolId, UUID vehicleId, TransportStatus status, Pageable pageable);
    void deactivateRoute(UUID id, UUID userId);
}
```

### TransportAssignmentService Methods

```java
public interface TransportAssignmentService {
    StudentTransportAssignmentResponse assignStudent(StudentTransportAssignmentRequest request, UUID userId);
    StudentTransportAssignmentResponse updateAssignment(UUID id, StudentTransportAssignmentRequest request, UUID userId);
    StudentTransportAssignmentResponse getAssignmentById(UUID id);
    Page<StudentTransportAssignmentResponse> listAssignmentsByRoute(UUID routeId, Pageable pageable);
    StudentTransportAssignmentResponse getAssignmentByStudent(UUID studentId);
    Page<StudentTransportAssignmentResponse> listAllAssignments(UUID schoolId, UUID routeId, TransportStatus status, Pageable pageable);
    MyRouteResponse getMyRoute(UUID userId, String role);
}
```

---

## 🌐 **API ENDPOINTS**

### Vehicle Controller

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | `/api/v1/transport/vehicles` | Add vehicle | School Admin, Super Admin |
| PUT | `/api/v1/transport/vehicles/{id}` | Update vehicle | School Admin, Super Admin |
| GET | `/api/v1/transport/vehicles` | List vehicles | School Admin, Super Admin, Transport Manager |
| GET | `/api/v1/transport/vehicles/{id}` | Get vehicle | School Admin, Super Admin, Transport Manager |
| DELETE | `/api/v1/transport/vehicles/{id}` | Deactivate vehicle | School Admin, Super Admin |

### Route Controller

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | `/api/v1/transport/routes` | Create route | School Admin, Transport Manager |
| PUT | `/api/v1/transport/routes/{id}` | Update route | School Admin, Transport Manager |
| GET | `/api/v1/transport/routes` | List routes | School Admin, Transport Manager, Teacher |
| GET | `/api/v1/transport/routes/{id}` | Get route | School Admin, Transport Manager, Teacher |
| DELETE | `/api/v1/transport/routes/{id}` | Deactivate route | School Admin, Super Admin |

### Transport Assignment Controller

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | `/api/v1/transport/assignments` | Assign student | Transport Manager, Teacher, School Admin |
| PUT | `/api/v1/transport/assignments/{id}` | Update assignment | Transport Manager, Teacher, School Admin |
| GET | `/api/v1/transport/assignments/student/{studentId}` | Get student assignment | Transport Manager, Teacher, School Admin |
| GET | `/api/v1/transport/assignments/route/{routeId}` | List students on route | Transport Manager, Teacher, School Admin |
| GET | `/api/v1/transport/assignments` | List all assignments | School Admin, Super Admin |
| GET | `/api/v1/transport/my-route` | Get my route | Student, Parent |

---

## ⚙️ **CONFIGURATION**

### application.yml

```yaml
spring:
  application:
    name: transport-service
  
  datasource:
    url: jdbc:postgresql://localhost:5432/transport_db
    username: postgres
    password: postgres
    driver-class-name: org.postgresql.Driver
  
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
        format_sql: true

server:
  port: 8089

# JWT Configuration
jwt:
  secret: your-secret-key-here-make-it-at-least-256-bits-long

# Feign Clients
user:
  service:
    url: http://localhost:8081

school:
  service:
    url: http://localhost:8083

# Swagger
springdoc:
  api-docs:
    path: /v3/api-docs
  swagger-ui:
    path: /swagger-ui.html
    enabled: true

# Actuator
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
  endpoint:
    health:
      show-details: always

# Logging
logging:
  level:
    com.mergeerp.transportservice: DEBUG
    org.springframework.security: INFO
```

---

## 🔐 **ROLE-BASED ACCESS CONTROL**

### Access Matrix

| Role | Add Vehicle | Create Route | Assign Student | View All | View Own |
|------|-------------|--------------|----------------|----------|----------|
| **Super Admin** | ✅ All schools | ✅ All schools | ✅ All schools | ✅ All | ✅ |
| **School Admin** | ✅ Own school | ✅ Own school | ✅ Own school | ✅ Own school | ✅ |
| **Transport Manager** | ❌ | ✅ Own school | ✅ Own school | ✅ Own school | ✅ |
| **Teacher** | ❌ | ❌ | ✅ Class students | ✅ Class students | ✅ |
| **Student** | ❌ | ❌ | ❌ | ❌ | ✅ Own route |
| **Parent** | ❌ | ❌ | ❌ | ❌ | ✅ Child's route |

---

## 🔗 **FEIGN CLIENTS**

### UserServiceClient

```java
@FeignClient(name = "user-service", url = "${user.service.url}")
public interface UserServiceClient {
    
    @GetMapping("/api/v1/students/{id}")
    StudentResponse getStudent(@PathVariable UUID id, @RequestHeader("Authorization") String token);
    
    @GetMapping("/api/v1/teachers/{id}")
    TeacherResponse getTeacher(@PathVariable UUID id, @RequestHeader("Authorization") String token);
    
    @GetMapping("/api/v1/parents/{id}/children")
    List<UUID> getParentChildren(@PathVariable UUID id, @RequestHeader("Authorization") String token);
    
    record StudentResponse(UUID id, String name, UUID schoolId, UUID classId) {}
    record TeacherResponse(UUID id, String name, UUID schoolId, List<UUID> classIds) {}
}
```

### SchoolServiceClient

```java
@FeignClient(name = "school-service", url = "${school.service.url}")
public interface SchoolServiceClient {
    
    @GetMapping("/api/v1/schools/{id}")
    SchoolResponse getSchool(@PathVariable UUID id, @RequestHeader("Authorization") String token);
    
    record SchoolResponse(UUID id, String name, String address) {}
}
```

---

## 📊 **DATABASE SCHEMA**

### vehicles Table

```sql
CREATE TABLE vehicles (
    id UUID PRIMARY KEY,
    school_id UUID NOT NULL,
    registration_number VARCHAR(20) UNIQUE NOT NULL,
    vehicle_type VARCHAR(10) NOT NULL,
    capacity INTEGER NOT NULL,
    driver_name VARCHAR(100) NOT NULL,
    driver_contact VARCHAR(15) NOT NULL,
    status VARCHAR(10) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP
);

CREATE INDEX idx_school_id ON vehicles(school_id);
CREATE INDEX idx_registration_number ON vehicles(registration_number);
CREATE INDEX idx_status ON vehicles(status);
```

### routes Table

```sql
CREATE TABLE routes (
    id UUID PRIMARY KEY,
    school_id UUID NOT NULL,
    route_name VARCHAR(100) NOT NULL,
    vehicle_id UUID NOT NULL,
    start_location VARCHAR(255) NOT NULL,
    end_location VARCHAR(255) NOT NULL,
    pick_up_points TEXT,
    drop_points TEXT,
    status VARCHAR(10) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP
);

CREATE INDEX idx_school_id ON routes(school_id);
CREATE INDEX idx_vehicle_id ON routes(vehicle_id);
CREATE INDEX idx_status ON routes(status);
```

### student_transport_assignments Table

```sql
CREATE TABLE student_transport_assignments (
    id UUID PRIMARY KEY,
    student_id UUID NOT NULL,
    route_id UUID NOT NULL,
    pick_up_point VARCHAR(255) NOT NULL,
    drop_point VARCHAR(255) NOT NULL,
    assigned_at TIMESTAMP NOT NULL,
    status VARCHAR(10) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    CONSTRAINT uk_student_route UNIQUE (student_id, route_id)
);

CREATE INDEX idx_student_id ON student_transport_assignments(student_id);
CREATE INDEX idx_route_id ON student_transport_assignments(route_id);
CREATE INDEX idx_status ON student_transport_assignments(status);
```

---

## 🚀 **BUILD & RUN**

### Build Project

```bash
cd Backend/Transport-Service-API
mvn clean install
```

### Run Application

```bash
mvn spring-boot:run
```

### Access Swagger UI

```
http://localhost:8089/swagger-ui.html
```

---

## 📝 **IMPLEMENTATION CHECKLIST**

### ✅ Completed
- [x] Project structure
- [x] pom.xml with dependencies
- [x] Complete implementation guide
- [x] Configuration templates

### ⏳ To Implement
- [ ] Entity classes (3)
- [ ] Enum classes (3)
- [ ] DTO classes (7)
- [ ] Model classes (2)
- [ ] Repository interfaces (3)
- [ ] Service interfaces and implementations (6)
- [ ] Controller classes (3)
- [ ] Exception classes (6)
- [ ] Security configuration (JWT filter, SecurityConfig)
- [ ] Config classes (2)
- [ ] Feign clients (2)
- [ ] Unit tests
- [ ] Integration tests

---

## 🎯 **KEY FEATURES**

✅ **Vehicle Management** - Complete CRUD for school vehicles
✅ **Route Management** - Routes with pick-up/drop points
✅ **Student Assignment** - Assign students to routes
✅ **Role-Based Access** - Strict permission control
✅ **Multi-School Support** - School-based data isolation
✅ **Feign Integration** - User and School service integration
✅ **Swagger Documentation** - Interactive API docs
✅ **Global Exception Handling** - Consistent error responses
✅ **Pagination & Filtering** - All list endpoints support pagination
✅ **Status Tracking** - ACTIVE/INACTIVE status management

---

## 📚 **TECHNOLOGY STACK**

- **Java**: 17
- **Spring Boot**: 4.0.0
- **Spring Security**: JWT-based
- **Spring Data JPA**: PostgreSQL
- **OpenFeign**: Microservices communication
- **Swagger/OpenAPI**: API documentation
- **Lombok**: Boilerplate reduction
- **JUnit 5**: Testing

---

## 🎉 **STATUS**

**Foundation**: ✅ Complete (25%)
**Remaining**: ⏳ 75%

This implementation guide provides the complete architecture for the Transport-Service API with vehicle management, route planning, and student assignment features.

**Version**: 1.0.0
**Last Updated**: December 2024
**Status**: 🟡 Architecture Complete - Ready for Implementation
