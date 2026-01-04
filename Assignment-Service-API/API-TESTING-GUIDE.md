# 🧪 Assignment Service - API Testing Guide

## Quick Start

### Base URL
```
http://localhost:3012/api/v1
```

### Authentication
All APIs require JWT token in header:
```
Authorization: Bearer <your-jwt-token>
```

---

## 📝 Assignment APIs

### 1. Create Assignment
```http
POST /api/v1/assignments
Content-Type: multipart/form-data

Form Data:
- title: "Math Homework Chapter 5"
- description: "Complete exercises 1-20"
- dueDate: "2025-12-10T23:59:59"
- classId: "uuid-of-class"
- subjectId: "uuid-of-subject"
- schoolId: "uuid-of-school"
- attachment: [file] (optional)
```

**Response**: 201 Created
```json
{
  "id": "assignment-uuid",
  "title": "Math Homework Chapter 5",
  "status": "DRAFT",
  "createdAt": "2025-12-02T10:00:00"
}
```

### 2. Update Assignment
```http
PUT /api/v1/assignments/{id}
Content-Type: multipart/form-data

Form Data:
- title: "Updated Title" (optional)
- description: "Updated Description" (optional)
- dueDate: "2025-12-15T23:59:59" (optional)
- attachment: [file] (optional)
```

### 3. Publish Assignment
```http
PATCH /api/v1/assignments/{id}/publish
```

**Response**: Status changes from DRAFT to PUBLISHED

### 4. Delete Assignment
```http
DELETE /api/v1/assignments/{id}
```

**Response**: 204 No Content

### 5. Get Assignment
```http
GET /api/v1/assignments/{id}
```

### 6. List by Class
```http
GET /api/v1/assignments/class/{classId}?page=0&size=20&sortBy=createdAt&sortDir=DESC
```

### 7. List by Teacher
```http
GET /api/v1/assignments/teacher/{teacherId}?page=0&size=20
```

### 8. Search Assignments
```http
GET /api/v1/assignments/search?title=Math&classId={uuid}&status=PUBLISHED&page=0&size=20
```

---

## 📤 Submission APIs

### 1. Submit Assignment
```http
POST /api/v1/submissions/assignment/{assignmentId}
Content-Type: multipart/form-data

Form Data:
- submissionText: "Here is my completed homework..."
- file: [file] (optional)
```

**Response**: 201 Created
```json
{
  "id": "submission-uuid",
  "assignmentId": "assignment-uuid",
  "studentId": "student-uuid",
  "status": "SUBMITTED",
  "submittedAt": "2025-12-02T10:30:00"
}
```

### 2. Update Submission
```http
PUT /api/v1/submissions/{id}
Content-Type: multipart/form-data

Form Data:
- submissionText: "Updated submission text"
- file: [file] (optional)
```

**Note**: Cannot update after grading

### 3. Grade Submission
```http
PATCH /api/v1/submissions/{id}/grade
Content-Type: application/json

{
  "grade": 85.5,
  "remarks": "Good work! Needs improvement in section 3."
}
```

**Response**: Status changes to GRADED

### 4. Get Submission
```http
GET /api/v1/submissions/{id}
```

### 5. List by Assignment
```http
GET /api/v1/submissions/assignment/{assignmentId}?page=0&size=20
```

### 6. List by Student
```http
GET /api/v1/submissions/student/{studentId}?page=0&size=20
```

---

## 🧪 Testing Scenarios

### Scenario 1: Teacher Creates and Publishes Assignment
1. POST /assignments (create as DRAFT)
2. PATCH /assignments/{id}/publish (publish)
3. GET /assignments/class/{classId} (verify visible to students)

### Scenario 2: Student Submits Assignment
1. GET /assignments/class/{classId} (find assignment)
2. POST /submissions/assignment/{id} (submit)
3. GET /submissions/student/{studentId} (verify submission)

### Scenario 3: Teacher Grades Submission
1. GET /submissions/assignment/{assignmentId} (list all submissions)
2. PATCH /submissions/{id}/grade (grade submission)
3. GET /submissions/{id} (verify grade)

### Scenario 4: Student Updates Submission
1. POST /submissions/assignment/{id} (initial submit)
2. PUT /submissions/{id} (update before grading)
3. Try PUT after grading (should fail)

---

## ⚠️ Error Cases to Test

### 1. Unauthorized Access
- Student tries to update another student's submission → 403
- Teacher tries to grade assignment they don't own → 403

### 2. Not Found
- GET /assignments/{invalid-uuid} → 404
- GET /submissions/{invalid-uuid} → 404

### 3. Validation Errors
- Create assignment with past due date → 400
- Grade with value > 100 → 400
- Submit without required text → 400

### 4. Business Logic Errors
- Submit same assignment twice → 400
- Update submission after grading → 400

---

## 📊 Swagger UI

Access interactive API documentation:
```
http://localhost:3012/api/v1/swagger-ui.html
```

Features:
- Try out APIs directly
- See request/response schemas
- View all endpoints
- Test with JWT token

---

## 🔍 Health Check

```http
GET /api/v1/actuator/health
```

**Response**:
```json
{
  "status": "UP",
  "components": {
    "db": { "status": "UP" },
    "diskSpace": { "status": "UP" }
  }
}
```

---

## 💡 Tips

1. **Get JWT Token**: Call Auth Service first to get token
2. **Use Postman**: Import collection for easier testing
3. **Check Logs**: Monitor console for detailed error messages
4. **File Upload**: Use form-data, not JSON for file uploads
5. **Pagination**: Default page size is 20, max is 100

