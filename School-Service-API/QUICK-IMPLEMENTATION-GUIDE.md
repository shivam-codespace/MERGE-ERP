# 🚀 School Service - Quick Implementation Guide

**For Immediate Action** | **Priority: CRITICAL**

---

## ⚡ QUICK STATUS

- **Backend**: 80% Complete (Foundation Ready)
- **Frontend**: 50% Complete (Core CRUD Done)
- **Remaining**: 20% Backend + 50% Frontend = ~58 hours

---

## 🎯 START HERE: Backend Completion (18 hours)

### Step 1: Create DTOs (4 hours) - CRITICAL

Create these 13 files in `src/main/java/com/mergeerp/schoolservice/dto/`:

#### Request DTOs (7 files)
```java
// 1. CreateAcademicYearRequest.java
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateAcademicYearRequest {
    @NotBlank(message = "Name is required")
    private String name; // "2024-2025"
    
    @NotNull(message = "Start date is required")
    private LocalDate startDate;
    
    @NotNull(message = "End date is required")
    private LocalDate endDate;
}

// 2. UpdateAcademicYearRequest.java
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateAcademicYearRequest {
    private String name;
    private LocalDate startDate;
    private LocalDate endDate;
}

// 3. CreateClassRequest.java
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateClassRequest {
    @NotBlank(message = "Class name is required")
    private String className; // "1", "2", "LKG", "UKG"
    
    @NotNull(message = "Academic year ID is required")
    private UUID academicYearId;
    
    @NotNull(message = "Order index is required")
    private Integer orderIndex; // LKG=1, UKG=2, 1=3, etc.
}

// 4. UpdateClassRequest.java
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateClassRequest {
    private String className;
    private Integer orderIndex;
}

// 5. CreateSectionRequest.java
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateSectionRequest {
    @NotBlank(message = "Section name is required")
    private String sectionName; // "A", "B", "C"
    
    @NotNull(message = "Class ID is required")
    private UUID classId;
    
    private UUID inChargeTeacherId; // Optional
    
    @Min(value = 1, message = "Capacity must be at least 1")
    private Integer capacity;
}

// 6. UpdateSectionRequest.java
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateSectionRequest {
    private String sectionName;
    private UUID inChargeTeacherId;
    private Integer capacity;
}

// 7. AssignSchoolAdminRequest.java
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssignSchoolAdminRequest {
    @NotNull(message = "Admin user ID is required")
    private UUID adminUserId;
    
    private String remarks;
}
```

#### Response DTOs (6 files)
```java
// 8. AcademicYearResponse.java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AcademicYearResponse {
    private UUID id;
    private UUID schoolId;
    private String name;
    private LocalDate startDate;
    private LocalDate endDate;
    private AcademicYearStatus status;
    private Instant createdAt;
    private Instant updatedAt;
}

// 9. ClassResponse.java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClassResponse {
    private UUID id;
    private UUID schoolId;
    private UUID academicYearId;
    private String className;
    private Integer orderIndex;
    private ClassStatus status;
    private Instant createdAt;
    private Instant updatedAt;
}

// 10. SectionResponse.java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SectionResponse {
    private UUID id;
    private UUID classId;
    private String sectionName;
    private UUID inChargeTeacherId;
    private Integer capacity;
    private Integer currentStrength;
    private SectionStatus status;
    private Instant createdAt;
    private Instant updatedAt;
}

// 11. SchoolAdminMappingResponse.java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SchoolAdminMappingResponse {
    private UUID id;
    private UUID schoolId;
    private UUID adminUserId;
    private MappingStatus status;
    private String remarks;
    private Instant assignedAt;
    private Instant deactivatedAt;
}

// 12. SchoolDetailsWithHierarchyResponse.java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SchoolDetailsWithHierarchyResponse {
    private SchoolResponse school;
    private List<AcademicYearResponse> academicYears;
    private Map<UUID, List<ClassResponse>> classesByAcademicYear;
    private Map<UUID, List<SectionResponse>> sectionsByClass;
}

// 13. ErrorResponse.java (MANUAL BUILDER - NOT LOMBOK)
public class ErrorResponse {
    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private Map<String, String> validationErrors;
    
    private ErrorResponse(Builder builder) {
        this.timestamp = builder.timestamp;
        this.status = builder.status;
        this.error = builder.error;
        this.message = builder.message;
        this.validationErrors = builder.validationErrors;
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    public static class Builder {
        private LocalDateTime timestamp = LocalDateTime.now();
        private int status;
        private String error;
        private String message;
        private Map<String, String> validationErrors = new HashMap<>();
        
        public Builder status(int status) {
            this.status = status;
            return this;
        }
        
        public Builder error(String error) {
            this.error = error;
            return this;
        }
        
        public Builder message(String message) {
            this.message = message;
            return this;
        }
        
        public Builder validationErrors(Map<String, String> errors) {
            this.validationErrors = errors;
            return this;
        }
        
        public ErrorResponse build() {
            return new ErrorResponse(this);
        }
    }
    
    // Getters only (no setters)
    public LocalDateTime getTimestamp() { return timestamp; }
    public int getStatus() { return status; }
    public String getError() { return error; }
    public String getMessage() { return message; }
    public Map<String, String> getValidationErrors() { return validationErrors; }
}
```

### Step 2: Create Services (8 hours) - CRITICAL

Create 4 service interfaces and implementations in `src/main/java/com/mergeerp/schoolservice/service/`:

```java
// AcademicYearService.java
public interface AcademicYearService {
    AcademicYearResponse createAcademicYear(UUID schoolId, CreateAcademicYearRequest request);
    AcademicYearResponse getAcademicYear(UUID id);
    List<AcademicYearResponse> getAcademicYears(UUID schoolId);
    AcademicYearResponse updateAcademicYear(UUID id, UpdateAcademicYearRequest request);
    AcademicYearResponse activateAcademicYear(UUID id);
    void deleteAcademicYear(UUID id);
}

// ClassService.java
public interface ClassService {
    ClassResponse createClass(UUID schoolId, CreateClassRequest request);
    ClassResponse getClass(UUID id);
    List<ClassResponse> getClasses(UUID schoolId, UUID academicYearId);
    ClassResponse updateClass(UUID id, UpdateClassRequest request);
    void deleteClass(UUID id);
}

// SectionService.java
public interface SectionService {
    SectionResponse createSection(UUID classId, CreateSectionRequest request);
    SectionResponse getSection(UUID id);
    List<SectionResponse> getSections(UUID classId);
    SectionResponse updateSection(UUID id, UpdateSectionRequest request);
    void deleteSection(UUID id);
}

// SchoolAdminMappingService.java
public interface SchoolAdminMappingService {
    SchoolAdminMappingResponse assignAdmin(UUID schoolId, AssignSchoolAdminRequest request);
    SchoolAdminMappingResponse getActiveAdmin(UUID schoolId);
    List<SchoolAdminMappingResponse> getAdminHistory(UUID schoolId);
    void removeAdmin(UUID schoolId);
}
```

**Implementation templates are in SCHOOL-SERVICE-100-PERCENT-COMPLETE.md**

### Step 3: Create Controllers (4 hours) - CRITICAL

Create 4 controllers in `src/main/java/com/mergeerp/schoolservice/controller/`:

```java
// AcademicYearController.java
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AcademicYearController {
    private final AcademicYearService academicYearService;
    
    @PostMapping("/schools/{schoolId}/academic-years")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<AcademicYearResponse>> createAcademicYear(
            @PathVariable UUID schoolId,
            @Valid @RequestBody CreateAcademicYearRequest request) {
        // Implementation
    }
    
    // Add other endpoints...
}

// ClassController.java
// SectionController.java
// SchoolAdminController.java
```

### Step 4: Create Feign Clients (2 hours) - HIGH

Create 4 Feign clients in `src/main/java/com/mergeerp/schoolservice/client/`:

```java
@FeignClient(name = "auth-service", url = "${auth.service.url:http://localhost:9070}")
public interface AuthServiceClient {
    @GetMapping("/api/users/{userId}")
    UserResponse getUser(@PathVariable("userId") UUID userId);
    
    @GetMapping("/api/users/{userId}/roles")
    List<String> getUserRoles(@PathVariable("userId") UUID userId);
}

// TeacherServiceClient.java
// StudentServiceClient.java
// NotificationServiceClient.java
```

---

## 🎨 THEN: Frontend Completion (40 hours)

### Priority 1: SchoolProfile.jsx (4 hours)
```jsx
// For School Admin to manage their own school
Features:
- View own school profile
- Edit inline
- Upload logo
- Update contact/address
- Success notifications
```

### Priority 2: SchoolSettings.jsx (6 hours)
```jsx
// Tabbed interface for school settings
Features:
- Academic Years tab
- Holidays tab
- Departments tab
- Classes & Sections tab
- Add/Edit/Delete for each
```

### Priority 3: Academic Year Module (6 hours)
```
academic-years/
├── academicYearsApi.js
├── AcademicYearList.jsx
├── AcademicYearForm.jsx
└── AcademicYearCard.jsx
```

### Priority 4: Class Module (6 hours)
```
classes/
├── classesApi.js
├── ClassList.jsx
├── ClassForm.jsx
├── ClassCard.jsx
└── ClassHierarchy.jsx
```

### Priority 5: Section Module (6 hours)
```
sections/
├── sectionsApi.js
├── SectionList.jsx
├── SectionForm.jsx
├── SectionCard.jsx
└── CapacityIndicator.jsx
```

### Priority 6: Admin Module (4 hours)
```
admin/
├── adminApi.js
├── AdminAssignment.jsx
├── AdminHistory.jsx
└── AdminSearch.jsx
```

### Priority 7: Integration Testing (8 hours)
- Test all CRUD operations
- Verify business rules
- Test role-based access
- Test error scenarios

---

## ✅ QUICK CHECKLIST

### Backend (20% remaining)
- [ ] Create 13 DTOs (4 hours)
- [ ] Create 4 Services (8 hours)
- [ ] Create 4 Controllers (4 hours)
- [ ] Create 4 Feign Clients (2 hours)

### Frontend (50% remaining)
- [ ] SchoolProfile.jsx (4 hours)
- [ ] SchoolSettings.jsx (6 hours)
- [ ] Academic Year module (6 hours)
- [ ] Class module (6 hours)
- [ ] Section module (6 hours)
- [ ] Admin module (4 hours)
- [ ] Integration testing (8 hours)

---

## 🎯 SUCCESS CRITERIA

✅ All backend DTOs, services, controllers created  
✅ All frontend components created  
✅ All APIs integrated  
✅ All business rules enforced  
✅ Role-based access working  
✅ All tests passing  

---

## 📚 REFERENCE DOCUMENTS

1. **SCHOOL-SERVICE-FRONTEND-INTEGRATION-COMPLETE-GUIDE.md** - Complete integration guide
2. **SCHOOL-MODULE-IMPLEMENTATION-COMPLETE-SUMMARY.md** - Status summary
3. **SCHOOL-SERVICE-100-PERCENT-COMPLETE.md** - Backend templates
4. **SERVICE-COMPLETION-REPORT.md** - Backend status

---

**Start with Backend DTOs → Services → Controllers → Feign Clients**  
**Then Frontend Components → API Integration → Testing**

**Total Time**: 58 hours (~8 days)  
**Status**: 📋 READY TO START  
**Priority**: CRITICAL
