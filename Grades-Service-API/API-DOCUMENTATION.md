# Grades Service API - Complete Documentation

## Base URL
```
http://localhost:8085/api/v1/grades
```

## Authentication
All endpoints require JWT Bearer token in the Authorization header:
```
Authorization: Bearer <your-jwt-token>
```

---

## 1. Create Grade

**Endpoint:** `POST /api/v1/grades`

**Description:** Create a new grade record for a student

**Access:** Teacher, School Admin, Super Admin

**Request Body:**
```json
{
  "studentId": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
  "examId": "3fa85f64-5717-4562-b3fc-2c963f66afa7",
  "subjectId": "3fa85f64-5717-4562-b3fc-2c963f66afa8",
  "teacherId": "3fa85f64-5717-4562-b3fc-2c963f66afa9",
  "schoolId": "3fa85f64-5717-4562-b3fc-2c963f66afaa",
  "marksObtained": 85.0,
  "totalMarks": 100.0,
  "remarks": "Excellent performance in mathematics"
}
```

**Success Response (201 Created):**
```json
{
  "id": "3fa85f64-5717-4562-b3fc-2c963f66afab",
  "studentId": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
  "examId": "3fa85f64-5717-4562-b3fc-2c963f66afa7",
  "subjectId": "3fa85f64-5717-4562-b3fc-2c963f66afa8",
  "teacherId": "3fa85f64-5717-4562-b3fc-2c963f66afa9",
  "schoolId": "3fa85f64-5717-4562-b3fc-2c963f66afaa",
  "marksObtained": 85.0,
  "totalMarks": 100.0,
  "percentage": 85.0,
  "gradeValue": "A",
  "remarks": "Excellent performance in mathematics",
  "status": "ACTIVE",
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T10:30:00",
  "createdBy": "3fa85f64-5717-4562-b3fc-2c963f66afa9"
}
```

**Error Responses:**

409 Conflict - Duplicate Entry:
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 409,
  "error": "Conflict",
  "message": "Grade already exists for this student, exam, and subject combination"
}
```

403 Forbidden - Unauthorized:
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 403,
  "error": "Forbidden",
  "message": "Teachers can only create grades for their own classes"
}
```

400 Bad Request - Validation Error:
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 400,
  "error": "Validation Failed",
  "errors": {
    "marksObtained": "Marks obtained must be zero or positive",
    "totalMarks": "Total marks must be positive"
  }
}
```

---

## 2. Update Grade

**Endpoint:** `PUT /api/v1/grades/{gradeId}`

**Description:** Update an existing grade record

**Access:** Teacher (own grades), School Admin, Super Admin

**Path Parameters:**
- `gradeId` (UUID) - The ID of the grade to update

**Request Body:**
```json
{
  "marksObtained": 90.0,
  "totalMarks": 100.0,
  "remarks": "Outstanding improvement"
}
```

**Success Response (200 OK):**
```json
{
  "id": "3fa85f64-5717-4562-b3fc-2c963f66afab",
  "studentId": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
  "examId": "3fa85f64-5717-4562-b3fc-2c963f66afa7",
  "subjectId": "3fa85f64-5717-4562-b3fc-2c963f66afa8",
  "teacherId": "3fa85f64-5717-4562-b3fc-2c963f66afa9",
  "schoolId": "3fa85f64-5717-4562-b3fc-2c963f66afaa",
  "marksObtained": 90.0,
  "totalMarks": 100.0,
  "percentage": 90.0,
  "gradeValue": "A+",
  "remarks": "Outstanding improvement",
  "status": "ACTIVE",
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T11:45:00",
  "createdBy": "3fa85f64-5717-4562-b3fc-2c963f66afa9"
}
```

**Error Responses:**

404 Not Found:
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Grade not found with ID: 3fa85f64-5717-4562-b3fc-2c963f66afab"
}
```

---

## 3. Delete Grade (Soft Delete)

**Endpoint:** `DELETE /api/v1/grades/{gradeId}`

**Description:** Soft delete a grade record

**Access:** School Admin, Super Admin

**Path Parameters:**
- `gradeId` (UUID) - The ID of the grade to delete

**Success Response (204 No Content)**

**Error Responses:**

403 Forbidden:
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 403,
  "error": "Forbidden",
  "message": "You don't have permission to delete grades"
}
```

---

## 4. Get Grade by ID

**Endpoint:** `GET /api/v1/grades/{gradeId}`

**Description:** Retrieve a specific grade record

**Access:** Role-based (see access rules)

**Path Parameters:**
- `gradeId` (UUID) - The ID of the grade

**Success Response (200 OK):**
```json
{
  "id": "3fa85f64-5717-4562-b3fc-2c963f66afab",
  "studentId": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
  "examId": "3fa85f64-5717-4562-b3fc-2c963f66afa7",
  "subjectId": "3fa85f64-5717-4562-b3fc-2c963f66afa8",
  "teacherId": "3fa85f64-5717-4562-b3fc-2c963f66afa9",
  "schoolId": "3fa85f64-5717-4562-b3fc-2c963f66afaa",
  "marksObtained": 85.0,
  "totalMarks": 100.0,
  "percentage": 85.0,
  "gradeValue": "A",
  "remarks": "Excellent performance",
  "status": "ACTIVE",
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T10:30:00",
  "createdBy": "3fa85f64-5717-4562-b3fc-2c963f66afa9"
}
```

---

## 5. Get Grades by Student

**Endpoint:** `GET /api/v1/grades/student/{studentId}`

**Description:** Retrieve all grades for a specific student with pagination

**Access:** Student (own), Parent (child), Teacher (assigned), Admins

**Path Parameters:**
- `studentId` (UUID) - The ID of the student

**Query Parameters:**
- `page` (int, default: 0) - Page number
- `size` (int, default: 20) - Page size
- `sort` (string, default: "createdAt,desc") - Sort field and direction

**Example Request:**
```
GET /api/v1/grades/student/3fa85f64-5717-4562-b3fc-2c963f66afa6?page=0&size=10&sort=createdAt,desc
```

**Success Response (200 OK):**
```json
{
  "content": [
    {
      "id": "3fa85f64-5717-4562-b3fc-2c963f66afab",
      "studentId": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
      "examId": "3fa85f64-5717-4562-b3fc-2c963f66afa7",
      "subjectId": "3fa85f64-5717-4562-b3fc-2c963f66afa8",
      "teacherId": "3fa85f64-5717-4562-b3fc-2c963f66afa9",
      "schoolId": "3fa85f64-5717-4562-b3fc-2c963f66afaa",
      "marksObtained": 85.0,
      "totalMarks": 100.0,
      "percentage": 85.0,
      "gradeValue": "A",
      "remarks": "Excellent performance",
      "status": "ACTIVE",
      "createdAt": "2024-01-15T10:30:00",
      "updatedAt": "2024-01-15T10:30:00",
      "createdBy": "3fa85f64-5717-4562-b3fc-2c963f66afa9"
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 10,
    "sort": {
      "sorted": true,
      "unsorted": false,
      "empty": false
    }
  },
  "totalElements": 25,
  "totalPages": 3,
  "last": false,
  "first": true,
  "size": 10,
  "number": 0
}
```

---

## 6. List All Grades with Filters

**Endpoint:** `GET /api/v1/grades`

**Description:** List all grades with optional filters and pagination

**Access:** Role-based

**Query Parameters:**
- `schoolId` (UUID, optional) - Filter by school
- `classId` (UUID, optional) - Filter by class
- `examId` (UUID, optional) - Filter by exam
- `subjectId` (UUID, optional) - Filter by subject
- `teacherId` (UUID, optional) - Filter by teacher
- `gradeValue` (string, optional) - Filter by grade (A+, A, B, C, D, F)
- `page` (int, default: 0) - Page number
- `size` (int, default: 20) - Page size
- `sort` (string, default: "createdAt,desc") - Sort field and direction

**Example Request:**
```
GET /api/v1/grades?schoolId=3fa85f64-5717-4562-b3fc-2c963f66afaa&gradeValue=A&page=0&size=20
```

**Success Response (200 OK):** Same structure as "Get Grades by Student"

---

## 7. Student Grade Dashboard

**Endpoint:** `GET /api/v1/grades/student/{studentId}/dashboard`

**Description:** Get comprehensive grade statistics for a student

**Access:** Student (own), Parent (child), Admins

**Path Parameters:**
- `studentId` (UUID) - The ID of the student

**Success Response (200 OK):**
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
      "subject": "Mathematics",
      "percentage": 92.0,
      "gradeValue": "A+"
    },
    {
      "subject": "Science",
      "percentage": 85.0,
      "gradeValue": "A"
    },
    {
      "subject": "English",
      "percentage": 88.0,
      "gradeValue": "A"
    },
    {
      "subject": "History",
      "percentage": 78.0,
      "gradeValue": "B"
    },
    {
      "subject": "Geography",
      "percentage": 82.0,
      "gradeValue": "A"
    }
  ]
}
```

---

## 8. Teacher Grade Dashboard

**Endpoint:** `GET /api/v1/grades/teacher/{teacherId}/dashboard`

**Description:** Get comprehensive statistics for a teacher's graded students

**Access:** Teacher (own), Admins

**Path Parameters:**
- `teacherId` (UUID) - The ID of the teacher

**Success Response (200 OK):**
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
      "subject": "Mathematics",
      "percentage": 92.0,
      "gradeValue": "A+"
    },
    {
      "studentName": "Jane Smith",
      "subject": "Mathematics",
      "percentage": 88.0,
      "gradeValue": "A"
    },
    {
      "studentName": "Bob Johnson",
      "subject": "Science",
      "percentage": 85.0,
      "gradeValue": "A"
    },
    {
      "studentName": "Alice Williams",
      "subject": "English",
      "percentage": 90.0,
      "gradeValue": "A+"
    },
    {
      "studentName": "Charlie Brown",
      "subject": "History",
      "percentage": 75.0,
      "gradeValue": "B"
    }
  ]
}
```

---

## Role-Based Access Matrix

| Endpoint | Super Admin | School Admin | Teacher | Student | Parent |
|----------|-------------|--------------|---------|---------|--------|
| Create Grade | ✅ All | ✅ School only | ✅ Assigned students | ❌ | ❌ |
| Update Grade | ✅ All | ✅ School only | ✅ Own grades | ❌ | ❌ |
| Delete Grade | ✅ All | ✅ School only | ❌ | ❌ | ❌ |
| Get Grade by ID | ✅ All | ✅ School only | ✅ Assigned students | ✅ Own only | ✅ Child only |
| Get Student Grades | ✅ All | ✅ School students | ✅ Assigned students | ✅ Own only | ✅ Child only |
| List Grades | ✅ All | ✅ School only | ✅ Assigned students | ❌ | ❌ |
| Student Dashboard | ✅ All | ✅ School students | ✅ Assigned students | ✅ Own only | ✅ Child only |
| Teacher Dashboard | ✅ All | ✅ School teachers | ✅ Own only | ❌ | ❌ |

---

## Common HTTP Status Codes

- **200 OK** - Request successful
- **201 Created** - Resource created successfully
- **204 No Content** - Resource deleted successfully
- **400 Bad Request** - Validation error or invalid data
- **401 Unauthorized** - Missing or invalid JWT token
- **403 Forbidden** - Insufficient permissions
- **404 Not Found** - Resource not found
- **409 Conflict** - Duplicate entry or constraint violation
- **500 Internal Server Error** - Server error

---

## Validation Rules

### GradeCreateRequest
- `studentId`: Required, must be valid UUID
- `examId`: Required, must be valid UUID
- `subjectId`: Required, must be valid UUID
- `teacherId`: Required, must be valid UUID
- `schoolId`: Required, must be valid UUID
- `marksObtained`: Required, must be ≥ 0
- `totalMarks`: Required, must be > 0
- `remarks`: Optional, max 500 characters

### GradeUpdateRequest
- `marksObtained`: Optional, must be ≥ 0
- `totalMarks`: Optional, must be > 0
- `remarks`: Optional, max 500 characters

---

## Business Rules

1. **Duplicate Prevention**: One student cannot have multiple grade entries for the same exam-subject combination
2. **Automatic Calculation**: Percentage and grade value are automatically calculated
3. **Marks Validation**: Marks obtained cannot exceed total marks
4. **Soft Delete**: Deleted grades are marked as DELETED, not physically removed
5. **Multi-School Isolation**: School Admins can only access their school's data
6. **Teacher Assignment**: Teachers can only grade their assigned students

---

## Testing with cURL

### Create Grade
```bash
curl -X POST http://localhost:8085/api/v1/grades \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "studentId": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
    "examId": "3fa85f64-5717-4562-b3fc-2c963f66afa7",
    "subjectId": "3fa85f64-5717-4562-b3fc-2c963f66afa8",
    "teacherId": "3fa85f64-5717-4562-b3fc-2c963f66afa9",
    "schoolId": "3fa85f64-5717-4562-b3fc-2c963f66afaa",
    "marksObtained": 85.0,
    "totalMarks": 100.0,
    "remarks": "Excellent performance"
  }'
```

### Get Student Grades
```bash
curl -X GET "http://localhost:8085/api/v1/grades/student/3fa85f64-5717-4562-b3fc-2c963f66afa6?page=0&size=10" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### Get Student Dashboard
```bash
curl -X GET http://localhost:8085/api/v1/grades/student/3fa85f64-5717-4562-b3fc-2c963f66afa6/dashboard \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```
