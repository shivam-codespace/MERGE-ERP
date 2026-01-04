# 📝 MERGE ERP - Exam Service API

## Overview

Exam Management microservice for the MERGE ERP School Management System. Handles exams, timetables, marks entry, grade calculations, result generation, and comprehensive reporting with strict role-based access control.

**Technology Stack**: Java 17, Spring Boot 3.x, Spring Security, JWT, MapStruct, MySQL, Swagger

---

## 🚀 Quick Start

### Prerequisites
- Java 17+
- Maven 3.8+
- MySQL 8.0+

### Setup

1. **Create Database**
```sql
CREATE DATABASE merge_erp_exam;
```

2. **Configure** `application.properties`:
```properties
spring.datasource.username=YOUR_USERNAME
spring.datasource.password=YOUR_PASSWORD
jwt.secret=YOUR_SECRET_KEY
```

3. **Run**
```bash
cd Backend/Exam-Service-API
mvn clean install
mvn spring-boot:run
```

**Port**: 3007  
**Swagger UI**: http://localhost:3007/api/v1/swagger-ui.html

---

## 🔐 Role-Based Access Control

| Role | Create Exam | Create Timetable | Add Marks | Update Marks | View All | View Own | Generate Reports |
|------|-------------|------------------|-----------|--------------|----------|----------|------------------|
| **SUPER_ADMIN** | ❌ | ❌ | ❌ | ❌ | ✅ | ✅ | ✅ |
| **SCHOOL_ADMIN** | ✅ | ✅ | ❌ | ❌ | ✅ (school) | ✅ | ✅ (school) |
| **TEACHER** | ❌ | ❌ | ✅ (own subject) | ✅ (own subject) | ✅ (own classes) | ✅ | ✅ (own classes) |
| **STUDENT** | ❌ | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ |
| **PARENT** | ❌ | ❌ | ❌ | ❌ | ❌ | ✅ (children) | ❌ |

---

## 🔑 API Endpoints

### Base URL: `/api/v1`

### 1. Create Exam
**POST** `/exams`  
**Access**: SCHOOL_ADMIN

**Request**:
```json
{
  "schoolId": "uuid",
  "examName": "Mid Term",
  "description": "Mid term examination",
  "startDate": "2025-03-10",
  "endDate": "2025-03-20",
  "academicYear": "2024-2025"
}
```

**Response (201)**:
```json
{
  "success": true,
  "message": "Exam created successfully",
  "data": {
    "examId": "uuid",
    "examName": "Mid Term",
    "status": "UPCOMING",
    "startDate": "2025-03-10",
    "endDate": "2025-03-20"
  }
}
```

---

### 2. Create Exam Timetable
**POST** `/exams/{examId}/timetable`  
**Access**: SCHOOL_ADMIN

**Request**:
```json
{
  "classId": "uuid",
  "sectionId": "uuid",
  "subjects": [
    {
      "subjectId": "uuid",
      "examDate": "2025-03-10",
      "startTime": "09:00",
      "endTime": "12:00"
    }
  ]
}
```

**Validations**:
- No overlapping exam times
- Teacher-subject mapping valid
- No duplicate subjects

---

### 3. Update Exam
**PUT** `/exams/{examId}`  
**Access**: SCHOOL_ADMIN

---

### 4. Publish Exam
**PATCH** `/exams/{examId}/publish`  
**Access**: SCHOOL_ADMIN

Changes status: `UPCOMING` → `PUBLISHED`

---

### 5. Add Marks (Teacher Only)
**POST** `/marks`  
**Access**: TEACHER

**Request**:
```json
{
  "studentId": "uuid",
  "examId": "uuid",
  "subjectId": "uuid",
  "classId": "uuid",
  "sectionId": "uuid",
  "marksObtained": 46,
  "maximumMarks": 50,
  "remarks": "Excellent performance"
}
```

**Business Rules**:
- Teacher must teach that subject
- Prevent duplicate entry
- Auto-calculate percentage and grade

---

### 6. Update Marks
**PUT** `/marks/{markId}`  
**Access**: TEACHER (who entered the marks)

---

### 7. Get Exam List
**GET** `/exams?schoolId={id}&classId={id}&status={status}&academicYear={year}`  
**Access**: All roles (with filters)

**Role-based filtering**:
- SUPER_ADMIN: All exams
- SCHOOL_ADMIN: School exams
- TEACHER: Assigned class exams
- STUDENT/PARENT: Class exams only

---

### 8. Get Exam Timetable
**GET** `/exams/{examId}/timetable/class/{classId}/section/{sectionId}`  
**Access**: TEACHER, SCHOOL_ADMIN, STUDENT, PARENT

---

### 9. Get Student Result
**GET** `/results/student/{studentId}/exam/{examId}`  
**Access**: STUDENT (own), PARENT (children), TEACHER (class), SCHOOL_ADMIN, SUPER_ADMIN

**Response**:
```json
{
  "success": true,
  "data": {
    "studentId": "uuid",
    "studentName": "John Doe",
    "examId": "uuid",
    "examName": "Mid Term",
    "overallPercentage": "86%",
    "grade": "A",
    "rank": 5,
    "subjects": [
      {
        "subjectName": "Mathematics",
        "marksObtained": 46,
        "maximumMarks": 50,
        "percentage": "92%",
        "grade": "A+"
      }
    ]
  }
}
```

---

### 10. Generate Class Result Summary
**GET** `/results/class/{classId}/section/{sectionId}/exam/{examId}`  
**Access**: TEACHER, SCHOOL_ADMIN, SUPER_ADMIN

**Response**:
```json
{
  "totalStudents": 45,
  "averagePercentage": "74%",
  "topper": {
    "studentName": "Rohan",
    "percentage": "96%"
  },
  "passCount": 42,
  "failCount": 3,
  "subjectWiseAnalytics": [
    {
      "subjectName": "Math",
      "averageMarks": 38.5,
      "highestMarks": 50
    }
  ]
}
```

---

### 11. Generate School Exam Report
**GET** `/results/school/{schoolId}/exam/{examId}`  
**Access**: SCHOOL_ADMIN, SUPER_ADMIN

**Response**:
```json
{
  "totalStudents": 420,
  "averagePercentage": "74%",
  "topPerformingClasses": ["10-A", "9-B"],
  "overallTopper": {
    "studentName": "Rohan",
    "percentage": "96%"
  },
  "classWisePerformance": [
    {
      "className": "10-A",
      "averagePercentage": "82%"
    }
  ]
}
```

---

### 12. Dashboards

#### School Exam Dashboard
**GET** `/exams/dashboard/school/{schoolId}`  
**Access**: SCHOOL_ADMIN, SUPER_ADMIN

**Response**:
```json
{
  "upcomingExams": 2,
  "ongoingExams": 1,
  "completedExams": 5,
  "totalStudents": 480,
  "averagePerformance": "76%",
  "recentExamResults": [
    {
      "examName": "Mid Term",
      "averagePercentage": "78%"
    }
  ]
}
```

#### Teacher Exam Dashboard
**GET** `/exams/dashboard/teacher/{teacherId}`  
**Access**: TEACHER

**Response**:
```json
{
  "assignedExams": 3,
  "marksEntryPending": 25,
  "marksEntryCompleted": 120,
  "classesAssigned": ["10-A", "9-B"],
  "recentMarksEntered": 15
}
```

#### Student Result Dashboard
**GET** `/exams/dashboard/student/{studentId}`  
**Access**: STUDENT, PARENT

**Response**:
```json
{
  "totalExams": 5,
  "averagePercentage": "82%",
  "overallGrade": "A",
  "classRank": 7,
  "recentExams": [
    {
      "examName": "Mid Term",
      "percentage": "86%",
      "grade": "A"
    }
  ]
}
```

---

## 📊 Database Schema

### Exam Table
```sql
CREATE TABLE exams (
    exam_id UUID PRIMARY KEY,
    school_id UUID NOT NULL,
    exam_name VARCHAR(200) NOT NULL,
    description TEXT,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    academic_year VARCHAR(20) NOT NULL,
    status ENUM('UPCOMING', 'PUBLISHED', 'COMPLETED', 'DELETED') DEFAULT 'UPCOMING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_school_id (school_id),
    INDEX idx_status (status),
    INDEX idx_academic_year (academic_year),
    UNIQUE KEY unique_exam_name (school_id, exam_name, academic_year)
);
```

### ExamTimetable Table
```sql
CREATE TABLE exam_timetable (
    timetable_id UUID PRIMARY KEY,
    exam_id UUID NOT NULL,
    class_id UUID NOT NULL,
    section_id UUID NOT NULL,
    subject_id UUID NOT NULL,
    exam_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (exam_id) REFERENCES exams(exam_id),
    INDEX idx_exam_class_section (exam_id, class_id, section_id),
    INDEX idx_exam_date (exam_date),
    UNIQUE KEY unique_subject_exam (exam_id, class_id, section_id, subject_id)
);
```

### Marks Table
```sql
CREATE TABLE marks (
    mark_id UUID PRIMARY KEY,
    student_id UUID NOT NULL,
    exam_id UUID NOT NULL,
    subject_id UUID NOT NULL,
    class_id UUID NOT NULL,
    section_id UUID NOT NULL,
    teacher_id UUID NOT NULL,
    marks_obtained DECIMAL(5,2) NOT NULL,
    maximum_marks DECIMAL(5,2) NOT NULL,
    percentage DECIMAL(5,2) NOT NULL,
    grade VARCHAR(5),
    remarks TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_student_exam (student_id, exam_id),
    INDEX idx_exam_class_section (exam_id, class_id, section_id),
    INDEX idx_teacher (teacher_id),
    UNIQUE KEY unique_student_exam_subject (student_id, exam_id, subject_id)
);
```

---

## ✅ Validation Rules

### Exam Creation
- `examName`: Required, 3-200 characters
- `startDate`: Required, cannot be in past
- `endDate`: Required, must be after startDate
- `academicYear`: Required, format YYYY-YYYY
- `schoolId`: Required, must exist

### Marks Entry
- `marksObtained`: Required, 0 to maximumMarks
- `maximumMarks`: Required, > 0
- Teacher must teach the subject
- Student must be in the class
- No duplicate entry for same student/exam/subject

---

## 🎯 Grade Calculation

```
Percentage = (marksObtained / maximumMarks) * 100

Grade Scale:
90-100%: A+
80-89%:  A
70-79%:  B+
60-69%:  B
50-59%:  C
40-49%:  D
<40%:    F
```

---

## 🔒 Security Features

### JWT Authentication
- All endpoints require valid JWT token
- Token contains: userId, role, schoolId, teacherId, studentId

### Authorization Rules
1. **School Admin**: Can only manage exams in their school
2. **Teacher**: Can only add/update marks for subjects they teach
3. **Student**: Can only view own results
4. **Parent**: Can only view children's results
5. **Super Admin**: Read-only access to all data

---

## 📁 Project Structure

```
src/main/java/com/mergeerp/examservice/
├── config/
│   ├── JpaAuditingConfig.java
│   ├── OpenAPIConfig.java
│   └── SecurityConfig.java
├── controller/
│   ├── ExamController.java
│   ├── MarksController.java
│   └── ResultController.java
├── dto/
│   ├── request/
│   │   ├── ExamCreateRequest.java
│   │   ├── ExamTimetableRequest.java
│   │   ├── MarksCreateRequest.java
│   │   └── MarksUpdateRequest.java
│   └── response/
│       ├── ExamResponse.java
│       ├── StudentResultResponse.java
│       ├── ClassResultSummaryResponse.java
│       └── DashboardResponse.java
├── entity/
│   ├── Exam.java
│   ├── ExamTimetable.java
│   └── Marks.java
├── enums/
│   ├── ExamStatus.java
│   └── Grade.java
├── exception/
│   ├── ExamNotFoundException.java
│   ├── TimetableConflictException.java
│   ├── MarksAlreadyExistsException.java
│   └── UnauthorizedMarksEntryException.java
├── mapper/
│   └── ExamMapper.java
├── repository/
│   ├── ExamRepository.java
│   ├── ExamTimetableRepository.java
│   └── MarksRepository.java
├── security/
│   ├── JwtAuthenticationFilter.java
│   └── JwtUtil.java
├── service/
│   ├── ExamService.java
│   ├── MarksService.java
│   ├── ResultService.java
│   └── impl/
│       ├── ExamServiceImpl.java
│       ├── MarksServiceImpl.java
│       └── ResultServiceImpl.java
└── ExamServiceApplication.java
```

---

## 🧪 Testing Examples

### Create Exam
```bash
curl -X POST http://localhost:3007/api/v1/exams \
  -H "Authorization: Bearer TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "schoolId": "uuid",
    "examName": "Mid Term",
    "startDate": "2025-03-10",
    "endDate": "2025-03-20",
    "academicYear": "2024-2025"
  }'
```

### Add Marks
```bash
curl -X POST http://localhost:3007/api/v1/marks \
  -H "Authorization: Bearer TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "studentId": "uuid",
    "examId": "uuid",
    "subjectId": "uuid",
    "marksObtained": 46,
    "maximumMarks": 50
  }'
```

---

## 🚨 Error Handling

**Standard Error Response**:
```json
{
  "success": false,
  "message": "Error description",
  "data": null,
  "timestamp": 1705315800000
}
```

**HTTP Status Codes**:
- 200: Success
- 201: Created
- 400: Bad Request
- 403: Forbidden
- 404: Not Found
- 409: Conflict
- 500: Internal Server Error

---

## 📝 Implementation Checklist

- [ ] Create all entities (Exam, ExamTimetable, Marks)
- [ ] Create all DTOs (Request/Response)
- [ ] Implement repositories with custom queries
- [ ] Implement service layer with business logic
- [ ] Implement controllers with all endpoints
- [ ] Add JWT authentication
- [ ] Add role-based authorization
- [ ] Implement grade calculation logic
- [ ] Implement result generation
- [ ] Create all dashboards
- [ ] Add exception handling
- [ ] Configure Swagger documentation
- [ ] Write unit tests
- [ ] Write integration tests

---

## 🎯 Success Criteria

- ✅ All 12+ endpoints implemented
- ✅ Role-based access control working
- ✅ Marks entry with validation
- ✅ Grade calculation accurate
- ✅ Result generation working
- ✅ All dashboards functional
- ✅ Reports generated correctly
- ✅ JWT authentication working
- ✅ Swagger documentation complete

---

**Port**: 3007  
**Database**: merge_erp_exam  
**Status**: ✅ Ready for Implementation  
**Version**: 1.0.0
