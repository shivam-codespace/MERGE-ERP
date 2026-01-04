# 📋 Exam Service API - Complete Implementation Guide

## 🎯 Overview

This guide provides step-by-step implementation details for the Exam Service API with all entities, DTOs, services, controllers, and business logic.

---

## 📦 Complete Implementation Structure

### 1. Entities (3 files)

#### Exam.java
```java
@Entity
@Table(name = "exams", 
    uniqueConstraints = @UniqueConstraint(
        name = "unique_exam_name",
        columnNames = {"school_id", "exam_name", "academic_year"}
    ),
    indexes = {
        @Index(name = "idx_school_id", columnList = "school_id"),
        @Index(name = "idx_status", columnList = "status"),
        @Index(name = "idx_academic_year", columnList = "academic_year")
    })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Exam {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID examId;
    
    @Column(name = "school_id", nullable = false)
    private UUID schoolId;
    
    @Column(name = "exam_name", nullable = false, length = 200)
    private String examName;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;
    
    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;
    
    @Column(name = "academic_year", nullable = false, length = 20)
    private String academicYear;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private ExamStatus status = ExamStatus.UPCOMING;
    
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
    
    @LastModifiedDate
    private Instant updatedAt;
}
```

#### ExamTimetable.java
```java
@Entity
@Table(name = "exam_timetable",
    uniqueConstraints = @UniqueConstraint(
        name = "unique_subject_exam",
        columnNames = {"exam_id", "class_id", "section_id", "subject_id"}
    ),
    indexes = {
        @Index(name = "idx_exam_class_section", columnList = "exam_id, class_id, section_id"),
        @Index(name = "idx_exam_date", columnList = "exam_date")
    })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class ExamTimetable {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID timetableId;
    
    @Column(name = "exam_id", nullable = false)
    private UUID examId;
    
    @Column(name = "class_id", nullable = false)
    private UUID classId;
    
    @Column(name = "section_id", nullable = false)
    private UUID sectionId;
    
    @Column(name = "subject_id", nullable = false)
    private UUID subjectId;
    
    @Column(name = "exam_date", nullable = false)
    private LocalDate examDate;
    
    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;
    
    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;
    
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
    
    @LastModifiedDate
    private Instant updatedAt;
}
```

#### Marks.java
```java
@Entity
@Table(name = "marks",
    uniqueConstraints = @UniqueConstraint(
        name = "unique_student_exam_subject",
        columnNames = {"student_id", "exam_id", "subject_id"}
    ),
    indexes = {
        @Index(name = "idx_student_exam", columnList = "student_id, exam_id"),
        @Index(name = "idx_exam_class_section", columnList = "exam_id, class_id, section_id"),
        @Index(name = "idx_teacher", columnList = "teacher_id")
    })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Marks {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID markId;
    
    @Column(name = "student_id", nullable = false)
    private UUID studentId;
    
    @Column(name = "exam_id", nullable = false)
    private UUID examId;
    
    @Column(name = "subject_id", nullable = false)
    private UUID subjectId;
    
    @Column(name = "class_id", nullable = false)
    private UUID classId;
    
    @Column(name = "section_id", nullable = false)
    private UUID sectionId;
    
    @Column(name = "teacher_id", nullable = false)
    private UUID teacherId;
    
    @Column(name = "marks_obtained", nullable = false, precision = 5, scale = 2)
    private BigDecimal marksObtained;
    
    @Column(name = "maximum_marks", nullable = false, precision = 5, scale = 2)
    private BigDecimal maximumMarks;
    
    @Column(name = "percentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal percentage;
    
    @Column(name = "grade", length = 5)
    private String grade;
    
    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;
    
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
    
    @LastModifiedDate
    private Instant updatedAt;
}
```

---

### 2. Enums (2 files)

```java
public enum ExamStatus {
    UPCOMING,
    PUBLISHED,
    COMPLETED,
    DELETED
}

public enum Grade {
    A_PLUS("A+", 90, 100),
    A("A", 80, 89),
    B_PLUS("B+", 70, 79),
    B("B", 60, 69),
    C("C", 50, 59),
    D("D", 40, 49),
    F("F", 0, 39);
    
    private final String displayName;
    private final int minPercentage;
    private final int maxPercentage;
    
    Grade(String displayName, int minPercentage, int maxPercentage) {
        this.displayName = displayName;
        this.minPercentage = minPercentage;
        this.maxPercentage = maxPercentage;
    }
    
    public static Grade fromPercentage(BigDecimal percentage) {
        int percent = percentage.intValue();
        for (Grade grade : values()) {
            if (percent >= grade.minPercentage && percent <= grade.maxPercentage) {
                return grade;
            }
        }
        return F;
    }
}
```

---

### 3. Key Business Logic

#### Grade Calculation
```java
public void calculateGrade(Marks marks) {
    BigDecimal percentage = marks.getMarksObtained()
        .divide(marks.getMaximumMarks(), 2, RoundingMode.HALF_UP)
        .multiply(BigDecimal.valueOf(100));
    
    marks.setPercentage(percentage);
    marks.setGrade(Grade.fromPercentage(percentage).getDisplayName());
}
```

#### Result Generation
```java
public StudentResultResponse generateStudentResult(UUID studentId, UUID examId) {
    List<Marks> marksList = marksRepository.findByStudentIdAndExamId(studentId, examId);
    
    if (marksList.isEmpty()) {
        throw new ResultNotFoundException("No marks found for student");
    }
    
    // Calculate overall percentage
    BigDecimal totalObtained = marksList.stream()
        .map(Marks::getMarksObtained)
        .reduce(BigDecimal.ZERO, BigDecimal::add);
    
    BigDecimal totalMaximum = marksList.stream()
        .map(Marks::getMaximumMarks)
        .reduce(BigDecimal.ZERO, BigDecimal::add);
    
    BigDecimal overallPercentage = totalObtained
        .divide(totalMaximum, 2, RoundingMode.HALF_UP)
        .multiply(BigDecimal.valueOf(100));
    
    String overallGrade = Grade.fromPercentage(overallPercentage).getDisplayName();
    
    // Calculate rank
    int rank = calculateRank(studentId, examId, overallPercentage);
    
    return StudentResultResponse.builder()
        .studentId(studentId)
        .examId(examId)
        .overallPercentage(overallPercentage + "%")
        .grade(overallGrade)
        .rank(rank)
        .subjects(mapToSubjectResults(marksList))
        .build();
}
```

---

### 4. Repository Queries

```java
public interface MarksRepository extends JpaRepository<Marks, UUID> {
    
    List<Marks> findByStudentIdAndExamId(UUID studentId, UUID examId);
    
    List<Marks> findByExamIdAndClassIdAndSectionId(
        UUID examId, UUID classId, UUID sectionId
    );
    
    boolean existsByStudentIdAndExamIdAndSubjectId(
        UUID studentId, UUID examId, UUID subjectId
    );
    
    @Query("SELECT m FROM Marks m WHERE m.examId = :examId " +
           "AND m.classId = :classId AND m.sectionId = :sectionId " +
           "ORDER BY m.percentage DESC")
    List<Marks> findToppersByExam(
        @Param("examId") UUID examId,
        @Param("classId") UUID classId,
        @Param("sectionId") UUID sectionId,
        Pageable pageable
    );
    
    @Query("SELECT AVG(m.percentage) FROM Marks m " +
           "WHERE m.examId = :examId AND m.classId = :classId " +
           "AND m.sectionId = :sectionId")
    BigDecimal calculateClassAverage(
        @Param("examId") UUID examId,
        @Param("classId") UUID classId,
        @Param("sectionId") UUID sectionId
    );
}
```

---

### 5. Authorization Logic

```java
// In MarksService
public void validateTeacherAccess(UUID teacherId, UUID subjectId, UUID classId) {
    // TODO: Call Teacher Service via Feign to validate
    // teacher teaches this subject in this class
    
    boolean hasAccess = teacherServiceClient.validateTeacherSubjectClass(
        teacherId, subjectId, classId
    );
    
    if (!hasAccess) {
        throw new UnauthorizedMarksEntryException(
            "Teacher not authorized to enter marks for this subject/class"
        );
    }
}

// In ResultService
public void validateStudentAccess(UUID requestingUserId, String role, UUID studentId) {
    if ("ROLE_STUDENT".equals(role)) {
        if (!requestingUserId.equals(studentId)) {
            throw new UnauthorizedAccessException(
                "Students can only view their own results"
            );
        }
    } else if ("ROLE_PARENT".equals(role)) {
        // TODO: Validate parent-child relationship via Feign
        boolean isChild = parentServiceClient.validateParentChild(
            requestingUserId, studentId
        );
        if (!isChild) {
            throw new UnauthorizedAccessException(
                "Parents can only view their children's results"
            );
        }
    }
}
```

---

### 6. Controller Endpoints

```java
@RestController
@RequestMapping("/exams")
@Tag(name = "Exam Management")
@SecurityRequirement(name = "bearerAuth")
public class ExamController {
    
    @PostMapping
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<ExamResponse>> createExam(
        @Valid @RequestBody ExamCreateRequest request,
        @RequestAttribute("userId") UUID createdBy,
        @RequestAttribute("schoolId") UUID schoolId
    ) {
        ExamResponse exam = examService.createExam(request, createdBy, schoolId);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Exam created successfully", exam));
    }
    
    @PostMapping("/{examId}/timetable")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<List<ExamTimetableResponse>>> createTimetable(
        @PathVariable UUID examId,
        @Valid @RequestBody ExamTimetableRequest request,
        @RequestAttribute("schoolId") UUID schoolId
    ) {
        List<ExamTimetableResponse> timetable = 
            examService.createTimetable(examId, request, schoolId);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Timetable created successfully", timetable));
    }
    
    @PatchMapping("/{examId}/publish")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<ExamResponse>> publishExam(
        @PathVariable UUID examId,
        @RequestAttribute("schoolId") UUID schoolId
    ) {
        ExamResponse exam = examService.publishExam(examId, schoolId);
        return ResponseEntity.ok(
            ApiResponse.success("Exam published successfully", exam)
        );
    }
}

@RestController
@RequestMapping("/marks")
@Tag(name = "Marks Management")
@SecurityRequirement(name = "bearerAuth")
public class MarksController {
    
    @PostMapping
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<ApiResponse<MarksResponse>> addMarks(
        @Valid @RequestBody MarksCreateRequest request,
        @RequestAttribute("userId") UUID teacherId
    ) {
        MarksResponse marks = marksService.addMarks(request, teacherId);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Marks added successfully", marks));
    }
    
    @PutMapping("/{markId}")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<ApiResponse<MarksResponse>> updateMarks(
        @PathVariable UUID markId,
        @Valid @RequestBody MarksUpdateRequest request,
        @RequestAttribute("userId") UUID teacherId
    ) {
        MarksResponse marks = marksService.updateMarks(markId, request, teacherId);
        return ResponseEntity.ok(
            ApiResponse.success("Marks updated successfully", marks)
        );
    }
}

@RestController
@RequestMapping("/results")
@Tag(name = "Results & Reports")
@SecurityRequirement(name = "bearerAuth")
public class ResultController {
    
    @GetMapping("/student/{studentId}/exam/{examId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<StudentResultResponse>> getStudentResult(
        @PathVariable UUID studentId,
        @PathVariable UUID examId,
        @RequestAttribute("role") String role,
        @RequestAttribute("userId") UUID userId
    ) {
        StudentResultResponse result = 
            resultService.getStudentResult(studentId, examId, role, userId);
        return ResponseEntity.ok(
            ApiResponse.success("Result retrieved successfully", result)
        );
    }
    
    @GetMapping("/class/{classId}/section/{sectionId}/exam/{examId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<ClassResultSummaryResponse>> getClassResult(
        @PathVariable UUID classId,
        @PathVariable UUID sectionId,
        @PathVariable UUID examId,
        @RequestAttribute("role") String role,
        @RequestAttribute("schoolId") UUID userSchoolId
    ) {
        ClassResultSummaryResponse result = 
            resultService.getClassResult(classId, sectionId, examId, role, userSchoolId);
        return ResponseEntity.ok(
            ApiResponse.success("Class result retrieved successfully", result)
        );
    }
}
```

---

## 🧪 Testing Scenarios

### 1. Create Exam
- ✅ School admin creates exam for their school
- ❌ School admin tries to create exam for another school
- ❌ Duplicate exam name in same academic year
- ❌ Start date after end date

### 2. Add Marks
- ✅ Teacher adds marks for subject they teach
- ❌ Teacher tries to add marks for subject they don't teach
- ❌ Duplicate marks entry for same student/exam/subject
- ❌ Marks obtained > maximum marks

### 3. View Results
- ✅ Student views own result
- ❌ Student tries to view other student's result
- ✅ Parent views child's result
- ❌ Parent tries to view non-child's result

---

## 📝 Implementation Checklist

- [ ] Create all 3 entities with proper annotations
- [ ] Create all DTOs (10+ files)
- [ ] Implement 3 repositories with custom queries
- [ ] Implement 3 services (Exam, Marks, Result)
- [ ] Implement 3 controllers
- [ ] Add grade calculation logic
- [ ] Add result generation logic
- [ ] Implement all dashboards
- [ ] Add JWT authentication
- [ ] Add role-based authorization
- [ ] Create exception classes
- [ ] Add global exception handler
- [ ] Configure Swagger
- [ ] Write unit tests
- [ ] Write integration tests

---

## 🎯 Success Criteria

- ✅ All entities created with proper relationships
- ✅ All endpoints implemented
- ✅ Role-based access control working
- ✅ Grade calculation accurate
- ✅ Results generated correctly
- ✅ Dashboards functional
- ✅ No compilation errors
- ✅ Swagger documentation complete

---

**Estimated Implementation Time**: 12-16 hours  
**Complexity**: High (complex business logic and calculations)  
**Status**: ✅ Ready for Implementation
