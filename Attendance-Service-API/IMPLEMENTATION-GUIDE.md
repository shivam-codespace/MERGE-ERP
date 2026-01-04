# 📋 Attendance Service API - Complete Implementation Guide

## 🎯 Overview

This guide provides the complete implementation details for the Attendance Service API. The service is designed to handle all attendance-related operations with strict role-based access control.

---

## 📦 Files to Create

### 1. Entity Layer (2 files)

**File**: `src/main/java/com/mergeerp/attendanceservice/entity/Attendance.java`
```java
@Entity
@Table(name = "attendance", 
    uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "date"}),
    indexes = {
        @Index(name = "idx_student_date", columnList = "student_id, date"),
        @Index(name = "idx_class_section_date", columnList = "class_id, section_id, date"),
        @Index(name = "idx_school_date", columnList = "school_id, date"),
        @Index(name = "idx_teacher_date", columnList = "teacher_id, date"),
        @Index(name = "idx_status", columnList = "status")
    })
public class Attendance {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID attendanceId;
    
    @Column(name = "student_id", nullable = false)
    private UUID studentId;
    
    @Column(name = "teacher_id", nullable = false)
    private UUID teacherId;
    
    @Column(name = "class_id", nullable = false)
    private UUID classId;
    
    @Column(name = "section_id", nullable = false)
    private UUID sectionId;
    
    @Column(name = "school_id", nullable = false)
    private UUID schoolId;
    
    @Column(name = "date", nullable = false)
    private LocalDate date;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private AttendanceStatus status;
    
    @Column(name = "remarks", length = 500)
    private String remarks;
    
    @Column(name = "correction")
    @Builder.Default
    private Boolean correction = false;
    
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
    
    @LastModifiedDate
    private Instant updatedAt;
}
```

**File**: `src/main/java/com/mergeerp/attendanceservice/enums/AttendanceStatus.java`
```java
public enum AttendanceStatus {
    PRESENT,
    ABSENT,
    LATE,
    HALF_DAY
}
```

---

### 2. DTO Layer (10+ files)

#### Request DTOs

**AttendanceMarkRequest.java**
```java
public class AttendanceMarkRequest {
    @NotNull private UUID classId;
    @NotNull private UUID sectionId;
    @NotNull @PastOrPresent private LocalDate date;
    @NotEmpty private List<StudentAttendanceRequest> students;
}

public class StudentAttendanceRequest {
    @NotNull private UUID studentId;
    @NotNull private AttendanceStatus status;
    private String remarks;
}
```

**AttendanceUpdateRequest.java**
```java
public class AttendanceUpdateRequest {
    @NotNull private AttendanceStatus status;
    private String remarks;
    private Boolean correction;
}
```

#### Response DTOs

**AttendanceResponse.java** - Individual attendance record
**AttendanceDailyReportResponse.java** - Daily school report
**AttendanceMonthlyStudentReportResponse.java** - Monthly student report
**SchoolAttendanceDashboardResponse.java** - School dashboard
**TeacherAttendanceDashboardResponse.java** - Teacher dashboard
**StudentAttendanceDashboardResponse.java** - Student dashboard

---

### 3. Repository Layer (1 file)

**File**: `src/main/java/com/mergeerp/attendanceservice/repository/AttendanceRepository.java`

Key Methods:
```java
public interface AttendanceRepository extends JpaRepository<Attendance, UUID> {
    // Check if attendance already marked
    boolean existsByClassIdAndSectionIdAndDate(UUID classId, UUID sectionId, LocalDate date);
    
    // Find by student and date range
    List<Attendance> findByStudentIdAndDateBetween(UUID studentId, LocalDate from, LocalDate to);
    
    // Find by class, section, and date
    List<Attendance> findByClassIdAndSectionIdAndDate(UUID classId, UUID sectionId, LocalDate date);
    
    // Find by school and date
    List<Attendance> findBySchoolIdAndDate(UUID schoolId, LocalDate date);
    
    // Monthly student attendance
    @Query("SELECT a FROM Attendance a WHERE a.studentId = :studentId " +
           "AND MONTH(a.date) = :month AND YEAR(a.date) = :year")
    List<Attendance> findMonthlyStudentAttendance(
        @Param("studentId") UUID studentId,
        @Param("month") int month,
        @Param("year") int year
    );
    
    // Count by status
    long countBySchoolIdAndDateAndStatus(UUID schoolId, LocalDate date, AttendanceStatus status);
}
```

---

### 4. Service Layer (2 files)

**Interface**: `AttendanceService.java`

Methods:
- `markAttendance(AttendanceMarkRequest request, UUID teacherId, UUID schoolId)`
- `updateAttendance(UUID attendanceId, AttendanceUpdateRequest request, UUID teacherId)`
- `getAttendanceByStudent(UUID studentId, filters, role, userId)`
- `getClassAttendance(UUID classId, UUID sectionId, LocalDate date, role, userId)`
- `getDailyReport(UUID schoolId, LocalDate date, role, userSchoolId)`
- `getMonthlyStudentReport(UUID studentId, int month, int year, role, userId)`
- `getMonthlyClassReport(UUID classId, UUID sectionId, int month, int year)`
- `getSchoolDashboard(UUID schoolId, role, userSchoolId)`
- `getTeacherDashboard(UUID teacherId, UUID requestingUserId)`
- `getStudentDashboard(UUID studentId, role, userId)`

**Implementation**: `AttendanceServiceImpl.java`

Key Business Logic:
1. **Mark Attendance**:
   - Validate teacher belongs to school
   - Validate teacher teaches the class (TODO: Feign client)
   - Check for duplicate attendance
   - Validate date is not in future
   - Create attendance records for all students
   - Return summary

2. **Update Attendance**:
   - Validate teacher is the one who marked it
   - Update status, remarks, correction flag
   - Log the update

3. **Access Control**:
   - Implement role-based filtering
   - School admins see only their school
   - Teachers see only their classes
   - Parents see only their children
   - Students see only themselves

---

### 5. Controller Layer (1 file)

**File**: `AttendanceController.java`

Endpoints:
```java
@RestController
@RequestMapping("/attendance")
@Tag(name = "Attendance Management")
@SecurityRequirement(name = "bearerAuth")
public class AttendanceController {
    
    @PostMapping("/mark")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<ApiResponse<AttendanceMarkResponse>> markAttendance(...);
    
    @PutMapping("/{attendanceId}")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<ApiResponse<AttendanceResponse>> updateAttendance(...);
    
    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getAttendanceByStudent(...);
    
    @GetMapping("/class/{classId}/section/{sectionId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getClassAttendance(...);
    
    @GetMapping("/report/daily")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<AttendanceDailyReportResponse>> getDailyReport(...);
    
    @GetMapping("/report/student/{studentId}/month/{month}/year/{year}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<AttendanceMonthlyStudentReportResponse>> getMonthlyStudentReport(...);
    
    @GetMapping("/report/class/{classId}/section/{sectionId}/{month}/{year}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<AttendanceMonthlyClassReportResponse>> getMonthlyClassReport(...);
    
    @GetMapping("/dashboard/school/{schoolId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<SchoolAttendanceDashboardResponse>> getSchoolDashboard(...);
    
    @GetMapping("/dashboard/teacher/{teacherId}")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<ApiResponse<TeacherAttendanceDashboardResponse>> getTeacherDashboard(...);
    
    @GetMapping("/dashboard/student/{studentId}")
    @PreAuthorize("hasAnyRole('STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<StudentAttendanceDashboardResponse>> getStudentDashboard(...);
}
```

---

### 6. Exception Layer (5 files)

- `AttendanceAlreadyMarkedException.java` - When duplicate attendance is attempted
- `AttendanceNotFoundException.java` - When attendance record not found
- `UnauthorizedAttendanceAccessException.java` - When user tries to access unauthorized data
- `TeacherClassMismatchException.java` - When teacher tries to mark attendance for class they don't teach
- `GlobalExceptionHandler.java` - Centralized exception handling

---

### 7. Security Layer (2 files)

**JwtAuthenticationFilter.java** - Extract userId, role, schoolId, teacherId from JWT
**JwtUtil.java** - JWT parsing and validation

---

### 8. Configuration Layer (3 files)

- `SecurityConfig.java` - Spring Security configuration
- `JpaAuditingConfig.java` - Enable JPA auditing
- `OpenAPIConfig.java` - Swagger configuration

---

### 9. Mapper Layer (1 file)

**AttendanceMapper.java** - MapStruct mapper for entity-DTO conversion

---

## 🔐 Security Implementation

### JWT Token Structure
```json
{
  "userId": "uuid",
  "role": "ROLE_TEACHER",
  "schoolId": "uuid",
  "teacherId": "uuid",  // For teachers
  "studentId": "uuid",  // For students
  "parentId": "uuid"    // For parents
}
```

### Authorization Logic

**For Mark Attendance**:
1. Extract teacherId from JWT
2. Validate teacher belongs to school
3. Validate teacher teaches the class (Feign client call)
4. Check for duplicate attendance
5. Mark attendance

**For View Attendance**:
1. Extract role and relevant IDs from JWT
2. Apply role-based filtering:
   - SUPER_ADMIN: No filter
   - SCHOOL_ADMIN: Filter by schoolId
   - TEACHER: Filter by classes they teach
   - PARENT: Filter by children's studentIds
   - STUDENT: Filter by own studentId

---

## 📊 Report Calculations

### Daily Report
```java
totalStudents = count all students in school
present = count where status = PRESENT
absent = count where status = ABSENT
late = count where status = LATE
halfDay = count where status = HALF_DAY
percentage = (present / totalStudents) * 100
```

### Monthly Student Report
```java
totalDays = working days in month
presentDays = count where status = PRESENT
absentDays = count where status = ABSENT
lateDays = count where status = LATE
halfDays = count where status = HALF_DAY
percentage = (presentDays / totalDays) * 100
```

---

## 🧪 Testing Scenarios

### 1. Mark Attendance
- ✅ Teacher marks attendance for their class
- ❌ Teacher tries to mark for class they don't teach
- ❌ Duplicate attendance for same class/date
- ❌ Mark attendance for future date
- ❌ Non-teacher tries to mark attendance

### 2. View Attendance
- ✅ Student views own attendance
- ❌ Student tries to view other student's attendance
- ✅ Parent views child's attendance
- ❌ Parent tries to view non-child's attendance
- ✅ Teacher views student in their class
- ❌ Teacher tries to view student not in their class

### 3. Reports
- ✅ School admin views daily report for their school
- ❌ School admin tries to view other school's report
- ✅ Super admin views any school's report

---

## 📝 Implementation Checklist

- [ ] Create all entity classes
- [ ] Create all DTO classes
- [ ] Create repository with custom queries
- [ ] Implement service layer with business logic
- [ ] Implement controller with all endpoints
- [ ] Add JWT authentication filter
- [ ] Add role-based authorization
- [ ] Create exception classes
- [ ] Add global exception handler
- [ ] Configure Swagger documentation
- [ ] Add validation annotations
- [ ] Implement MapStruct mapper
- [ ] Add database indexes
- [ ] Write unit tests
- [ ] Write integration tests
- [ ] Test all role-based scenarios

---

## 🚀 Deployment Steps

1. Create MySQL database: `merge_erp_attendance`
2. Update `application.properties` with credentials
3. Run `mvn clean install`
4. Run `mvn spring-boot:run`
5. Access Swagger UI: http://localhost:3006/api/v1/swagger-ui.html
6. Test with JWT tokens from Auth Service

---

## 📞 Integration Points

### Required Feign Clients

1. **Student Service** - Validate students belong to class
2. **Teacher Service** - Validate teacher teaches the class
3. **School Service** - Validate school exists
4. **Parent Service** - Validate parent-child relationship

---

## 🎯 Success Criteria

- ✅ All 10+ endpoints implemented
- ✅ Role-based access control working
- ✅ Duplicate attendance prevention
- ✅ Daily and monthly reports accurate
- ✅ All dashboards returning data
- ✅ JWT authentication working
- ✅ Swagger documentation complete
- ✅ No compilation errors
- ✅ Database optimized with indexes

---

**Status**: ✅ Ready for Implementation  
**Estimated Time**: 8-12 hours for complete implementation  
**Complexity**: Medium-High (due to complex role-based logic)
