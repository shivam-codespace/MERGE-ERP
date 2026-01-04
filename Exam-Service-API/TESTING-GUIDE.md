# 🧪 Exam Service API - Testing Guide

## Test Scenarios & Expected Results

### 1. Exam Management Tests

#### ✅ Test 1.1: Create Exam (Success)
**Role**: School Admin
**Endpoint**: POST /api/v1/exams

```json
{
  "examName": "Final Exam 2024",
  "description": "Year end examination",
  "startDate": "2024-12-15",
  "endDate": "2024-12-25",
  "academicYear": "2024-2025"
}
```

**Expected**: 201 Created
- Exam created with status UPCOMING
- Returns examId, schoolId, timestamps

#### ❌ Test 1.2: Create Duplicate Exam (Fail)
**Role**: School Admin
**Endpoint**: POST /api/v1/exams

```json
{
  "examName": "Final Exam 2024",
  "description": "Duplicate",
  "startDate": "2024-12-15",
  "endDate": "2024-12-25",
  "academicYear": "2024-2025"
}
```

**Expected**: 400 Bad Request
- Error: "Exam with this name already exists for the academic year"

#### ❌ Test 1.3: Invalid Date Range (Fail)
**Role**: School Admin
**Endpoint**: POST /api/v1/exams

```json
{
  "examName": "Invalid Exam",
  "startDate": "2024-12-25",
  "endDate": "2024-12-15",
  "academicYear": "2024-2025"
}
```

**Expected**: 400 Bad Request
- Error: "Start date cannot be after end date"

#### ✅ Test 1.4: Publish Exam (Success)
**Role**: School Admin
**Endpoint**: PATCH /api/v1/exams/{examId}/publish

**Expected**: 200 OK
- Exam status changed to PUBLISHED

#### ✅ Test 1.5: List Exams with Filters
**Role**: Any authenticated user
**Endpoint**: GET /api/v1/exams?status=PUBLISHED&academicYear=2024-2025&page=0&size=10

**Expected**: 200 OK
- Returns paginated list of exams
- Only PUBLISHED exams for 2024-2025

---

### 2. Timetable Management Tests

#### ✅ Test 2.1: Create Timetable (Success)
**Role**: School Admin
**Endpoint**: POST /api/v1/exams/{examId}/timetable

```json
[
  {
    "classId": "class-uuid-1",
    "sectionId": "section-uuid-1",
    "subjectId": "math-uuid",
    "examDate": "2024-12-16",
    "startTime": "09:00:00",
    "endTime": "11:00:00"
  },
  {
    "classId": "class-uuid-1",
    "sectionId": "section-uuid-1",
    "subjectId": "science-uuid",
    "examDate": "2024-12-17",
    "startTime": "09:00:00",
    "endTime": "11:00:00"
  }
]
```

**Expected**: 201 Created
- Returns list of created timetable entries

#### ❌ Test 2.2: Duplicate Subject (Fail)
**Role**: School Admin
**Endpoint**: POST /api/v1/exams/{examId}/timetable

```json
[
  {
    "classId": "class-uuid-1",
    "sectionId": "section-uuid-1",
    "subjectId": "math-uuid",
    "examDate": "2024-12-18",
    "startTime": "14:00:00",
    "endTime": "16:00:00"
  }
]
```

**Expected**: 400 Bad Request
- Error: "Timetable entry already exists for this subject"

#### ❌ Test 2.3: Invalid Time Range (Fail)
**Role**: School Admin
**Endpoint**: POST /api/v1/exams/{examId}/timetable

```json
[
  {
    "classId": "class-uuid-1",
    "sectionId": "section-uuid-1",
    "subjectId": "english-uuid",
    "examDate": "2024-12-19",
    "startTime": "14:00:00",
    "endTime": "12:00:00"
  }
]
```

**Expected**: 400 Bad Request
- Error: "Start time cannot be after end time"

---

### 3. Marks Management Tests

#### ✅ Test 3.1: Add Marks (Success)
**Role**: Teacher
**Endpoint**: POST /api/v1/marks

```json
{
  "studentId": "student-uuid-1",
  "examId": "exam-uuid-1",
  "subjectId": "math-uuid",
  "classId": "class-uuid-1",
  "sectionId": "section-uuid-1",
  "marksObtained": 85,
  "maximumMarks": 100,
  "remarks": "Excellent performance"
}
```

**Expected**: 201 Created
- Marks saved with auto-calculated percentage (85.00%)
- Grade auto-assigned (A)
- Returns markId

#### ❌ Test 3.2: Marks Exceed Maximum (Fail)
**Role**: Teacher
**Endpoint**: POST /api/v1/marks

```json
{
  "studentId": "student-uuid-1",
  "examId": "exam-uuid-1",
  "subjectId": "science-uuid",
  "classId": "class-uuid-1",
  "sectionId": "section-uuid-1",
  "marksObtained": 105,
  "maximumMarks": 100
}
```

**Expected**: 400 Bad Request
- Error: "Marks obtained cannot be greater than maximum marks"

#### ❌ Test 3.3: Duplicate Marks Entry (Fail)
**Role**: Teacher
**Endpoint**: POST /api/v1/marks

```json
{
  "studentId": "student-uuid-1",
  "examId": "exam-uuid-1",
  "subjectId": "math-uuid",
  "classId": "class-uuid-1",
  "sectionId": "section-uuid-1",
  "marksObtained": 90,
  "maximumMarks": 100
}
```

**Expected**: 409 Conflict
- Error: "Marks already exist for this student, exam, and subject"

#### ✅ Test 3.4: Update Marks (Success)
**Role**: Teacher (who entered the marks)
**Endpoint**: PUT /api/v1/marks/{markId}

```json
{
  "marksObtained": 90,
  "maximumMarks": 100,
  "remarks": "Improved performance"
}
```

**Expected**: 200 OK
- Marks updated
- Percentage recalculated (90.00%)
- Grade updated (A+)

#### ❌ Test 3.5: Update Other Teacher's Marks (Fail)
**Role**: Different Teacher
**Endpoint**: PUT /api/v1/marks/{markId}

**Expected**: 400 Bad Request
- Error: "You can only update marks you entered"

---

### 4. Result & Report Tests

#### ✅ Test 4.1: Student Views Own Result (Success)
**Role**: Student
**Endpoint**: GET /api/v1/results/student/{studentId}/exam/{examId}

**Expected**: 200 OK
```json
{
  "success": true,
  "message": "Result retrieved successfully",
  "data": {
    "studentId": "student-uuid-1",
    "examId": "exam-uuid-1",
    "examName": "Final Exam 2024",
    "overallPercentage": "87.50%",
    "grade": "A",
    "rank": 2,
    "totalStudents": 30,
    "subjects": [
      {
        "subjectId": "math-uuid",
        "subjectName": "Mathematics",
        "marksObtained": "85",
        "maximumMarks": "100",
        "percentage": "85.00%",
        "grade": "A",
        "remarks": "Excellent"
      },
      {
        "subjectId": "science-uuid",
        "subjectName": "Science",
        "marksObtained": "90",
        "maximumMarks": "100",
        "percentage": "90.00%",
        "grade": "A+",
        "remarks": "Outstanding"
      }
    ]
  }
}
```

#### ❌ Test 4.2: Student Views Other's Result (Fail)
**Role**: Student
**Endpoint**: GET /api/v1/results/student/{otherStudentId}/exam/{examId}

**Expected**: 403 Forbidden
- Error: "Students can only view their own results"

#### ✅ Test 4.3: Teacher Views Class Result (Success)
**Role**: Teacher
**Endpoint**: GET /api/v1/results/class/{classId}/section/{sectionId}/exam/{examId}

**Expected**: 200 OK
```json
{
  "success": true,
  "message": "Class result retrieved successfully",
  "data": {
    "examId": "exam-uuid-1",
    "examName": "Final Exam 2024",
    "classId": "class-uuid-1",
    "sectionId": "section-uuid-1",
    "totalStudents": 30,
    "classAverage": 75.50,
    "highestPercentage": 95.00,
    "lowestPercentage": 45.00,
    "toppers": [
      {
        "studentId": "student-uuid-5",
        "studentName": "Student 5",
        "percentage": 95.00,
        "grade": "A+",
        "rank": 1
      },
      {
        "studentId": "student-uuid-1",
        "studentName": "Student 1",
        "percentage": 87.50,
        "grade": "A",
        "rank": 2
      },
      {
        "studentId": "student-uuid-3",
        "studentName": "Student 3",
        "percentage": 82.00,
        "grade": "A",
        "rank": 3
      }
    ]
  }
}
```

---

### 5. Grade Calculation Tests

#### Test 5.1: Grade Boundaries
| Percentage | Expected Grade |
|------------|----------------|
| 95% | A+ |
| 85% | A |
| 75% | B+ |
| 65% | B |
| 55% | C |
| 45% | D |
| 35% | F |

#### Test 5.2: Rank Calculation
**Scenario**: 5 students with percentages
- Student A: 95% → Rank 1
- Student B: 87% → Rank 2
- Student C: 87% → Rank 2 (tied)
- Student D: 75% → Rank 4
- Student E: 60% → Rank 5

---

### 6. Authorization Tests

#### Test 6.1: Role-Based Access Matrix

| Endpoint | Super Admin | School Admin | Teacher | Student | Parent |
|----------|-------------|--------------|---------|---------|--------|
| POST /exams | ✅ | ✅ | ❌ 403 | ❌ 403 | ❌ 403 |
| POST /marks | ✅ | ✅ | ✅ | ❌ 403 | ❌ 403 |
| GET /results/student/{id} | ✅ | ✅ | ✅ | ✅ (own) | ✅ (child) |
| GET /results/class/{id} | ✅ | ✅ | ✅ | ❌ 403 | ❌ 403 |

#### Test 6.2: Missing JWT Token
**Endpoint**: Any protected endpoint
**Headers**: No Authorization header

**Expected**: 401 Unauthorized

#### Test 6.3: Invalid JWT Token
**Endpoint**: Any protected endpoint
**Headers**: Authorization: Bearer invalid-token

**Expected**: 401 Unauthorized

---

### 7. Pagination Tests

#### Test 7.1: Default Pagination
**Endpoint**: GET /api/v1/exams

**Expected**: 
- Default page size: 20
- Returns page metadata (totalElements, totalPages, etc.)

#### Test 7.2: Custom Pagination
**Endpoint**: GET /api/v1/exams?page=1&size=5&sortBy=examName&sortDir=ASC

**Expected**:
- Returns 5 exams
- Page 1 (second page)
- Sorted by examName ascending

---

### 8. Validation Tests

#### Test 8.1: Missing Required Fields
**Endpoint**: POST /api/v1/exams

```json
{
  "examName": ""
}
```

**Expected**: 400 Bad Request
```json
{
  "success": false,
  "message": "Validation failed",
  "validationErrors": {
    "examName": "Exam name is required",
    "startDate": "Start date is required",
    "endDate": "End date is required",
    "academicYear": "Academic year is required"
  }
}
```

---

## Test Execution Checklist

### Setup
- [ ] Database running
- [ ] Service started on port 9077
- [ ] Valid JWT tokens for each role
- [ ] Test data prepared

### Exam Management
- [ ] Create exam (success)
- [ ] Create duplicate exam (fail)
- [ ] Invalid date range (fail)
- [ ] Publish exam (success)
- [ ] List exams with filters (success)
- [ ] Soft delete exam (success)

### Timetable Management
- [ ] Create timetable (success)
- [ ] Duplicate subject (fail)
- [ ] Invalid time range (fail)
- [ ] Get timetable (success)

### Marks Management
- [ ] Add marks (success)
- [ ] Marks exceed maximum (fail)
- [ ] Duplicate marks (fail)
- [ ] Update own marks (success)
- [ ] Update other's marks (fail)
- [ ] Delete own marks (success)

### Results & Reports
- [ ] Student views own result (success)
- [ ] Student views other's result (fail)
- [ ] Teacher views class result (success)
- [ ] Grade calculation correct
- [ ] Rank calculation correct

### Security
- [ ] All role-based access rules enforced
- [ ] Missing token rejected
- [ ] Invalid token rejected
- [ ] School data isolation working

### Performance
- [ ] Pagination working
- [ ] Sorting working
- [ ] Response time < 500ms for simple queries
- [ ] Response time < 2s for complex calculations

---

## Automated Testing

### Unit Tests (TODO)
```bash
mvn test
```

### Integration Tests (TODO)
```bash
mvn verify
```

### Load Testing (TODO)
```bash
# Using Apache JMeter or similar
# Test concurrent marks entry by multiple teachers
# Test concurrent result viewing by students
```

---

**Testing Status**: ✅ Manual testing scenarios defined
**Next Steps**: Implement automated tests
