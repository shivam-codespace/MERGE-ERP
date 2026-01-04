# 🧪 Student Service API - Testing Guide

## Prerequisites

1. Student Service running on `http://localhost:3004`
2. MySQL database `merge_erp_student` created
3. Valid JWT token (if authentication is enabled)

---

## 🔧 Setup Test Data

Before testing, ensure you have:
- Valid User IDs from User Service
- Valid School IDs from School Service
- Valid Class and Section IDs
- Valid Guardian IDs from Parent Service

---

## 📝 Test Scenarios

### 1. Create Student Profile

**Endpoint:** `POST /api/v1/students/create`

**Test Case 1: Valid Student Creation**
```bash
curl -X POST http://localhost:3004/api/v1/students/create \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "550e8400-e29b-41d4-a716-446655440001",
    "enrollmentNumber": "STU2024001",
    "classId": "550e8400-e29b-41d4-a716-446655440002",
    "sectionId": "550e8400-e29b-41d4-a716-446655440003",
    "schoolId": "550e8400-e29b-41d4-a716-446655440004",
    "guardianId": "550e8400-e29b-41d4-a716-446655440005",
    "rollNumber": "001",
    "admissionDate": "2024-04-01",
    "academicYear": "2024-2025"
  }'
```

**Expected Response:** `201 Created`
```json
{
  "success": true,
  "message": "Student created successfully",
  "data": {
    "id": "generated-uuid",
    "enrollmentNumber": "STU2024001",
    ...
  },
  "timestamp": 1705315800000
}
```

---

**Test Case 2: Duplicate Enrollment Number**
```bash
curl -X POST http://localhost:3004/api/v1/students/create \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "550e8400-e29b-41d4-a716-446655440006",
    "enrollmentNumber": "STU2024001",
    "classId": "550e8400-e29b-41d4-a716-446655440002",
    "sectionId": "550e8400-e29b-41d4-a716-446655440003",
    "schoolId": "550e8400-e29b-41d4-a716-446655440004"
  }'
```

**Expected Response:** `409 Conflict`
```json
{
  "success": false,
  "message": "Student with enrollment number STU2024001 already exists",
  "data": null,
  "timestamp": 1705315800000
}
```

---

**Test Case 3: Invalid Enrollment Number Format**
```bash
curl -X POST http://localhost:3004/api/v1/students/create \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "550e8400-e29b-41d4-a716-446655440001",
    "enrollmentNumber": "abc",
    "classId": "550e8400-e29b-41d4-a716-446655440002",
    "sectionId": "550e8400-e29b-41d4-a716-446655440003",
    "schoolId": "550e8400-e29b-41d4-a716-446655440004"
  }'
```

**Expected Response:** `400 Bad Request`
```json
{
  "success": false,
  "message": "Validation failed",
  "data": {
    "enrollmentNumber": "Enrollment number must be 6-20 alphanumeric characters"
  },
  "timestamp": 1705315800000
}
```

---

**Test Case 4: Missing Required Fields**
```bash
curl -X POST http://localhost:3004/api/v1/students/create \
  -H "Content-Type: application/json" \
  -d '{
    "enrollmentNumber": "STU2024002"
  }'
```

**Expected Response:** `400 Bad Request`
```json
{
  "success": false,
  "message": "Validation failed",
  "data": {
    "userId": "User ID is required",
    "classId": "Class ID is required",
    "sectionId": "Section ID is required",
    "schoolId": "School ID is required"
  },
  "timestamp": 1705315800000
}
```

---

### 2. Get Student by ID

**Endpoint:** `GET /api/v1/students/{id}`

**Test Case 1: Valid Student ID**
```bash
curl -X GET http://localhost:3004/api/v1/students/550e8400-e29b-41d4-a716-446655440000
```

**Expected Response:** `200 OK`
```json
{
  "success": true,
  "message": "Student retrieved successfully",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "enrollmentNumber": "STU2024001",
    "fullName": "John Doe",
    ...
  },
  "timestamp": 1705315800000
}
```

---

**Test Case 2: Non-existent Student ID**
```bash
curl -X GET http://localhost:3004/api/v1/students/550e8400-e29b-41d4-a716-999999999999
```

**Expected Response:** `404 Not Found`
```json
{
  "success": false,
  "message": "Student not found with ID: 550e8400-e29b-41d4-a716-999999999999",
  "data": null,
  "timestamp": 1705315800000
}
```

---

### 3. Get Student by Enrollment Number

**Endpoint:** `GET /api/v1/students/enrollment/{enrollmentNumber}`

**Test Case 1: Valid Enrollment Number**
```bash
curl -X GET http://localhost:3004/api/v1/students/enrollment/STU2024001
```

**Expected Response:** `200 OK`

---

**Test Case 2: Non-existent Enrollment Number**
```bash
curl -X GET http://localhost:3004/api/v1/students/enrollment/STU9999999
```

**Expected Response:** `404 Not Found`

---

### 4. Get Student by User ID

**Endpoint:** `GET /api/v1/students/user/{userId}`

**Test Case 1: Valid User ID**
```bash
curl -X GET http://localhost:3004/api/v1/students/user/550e8400-e29b-41d4-a716-446655440001
```

**Expected Response:** `200 OK`

---

### 5. List Students with Pagination

**Endpoint:** `GET /api/v1/students/list`

**Test Case 1: Default Pagination**
```bash
curl -X GET "http://localhost:3004/api/v1/students/list"
```

**Expected Response:** `200 OK` with page 0, size 20

---

**Test Case 2: Custom Pagination**
```bash
curl -X GET "http://localhost:3004/api/v1/students/list?page=1&size=10"
```

**Expected Response:** `200 OK` with page 1, size 10

---

**Test Case 3: Filter by School**
```bash
curl -X GET "http://localhost:3004/api/v1/students/list?schoolId=550e8400-e29b-41d4-a716-446655440004"
```

**Expected Response:** `200 OK` with students from specified school

---

**Test Case 4: Filter by Class**
```bash
curl -X GET "http://localhost:3004/api/v1/students/list?classId=550e8400-e29b-41d4-a716-446655440002"
```

**Expected Response:** `200 OK` with students from specified class

---

**Test Case 5: Multiple Filters**
```bash
curl -X GET "http://localhost:3004/api/v1/students/list?schoolId=550e8400-e29b-41d4-a716-446655440004&classId=550e8400-e29b-41d4-a716-446655440002&sectionId=550e8400-e29b-41d4-a716-446655440003"
```

**Expected Response:** `200 OK` with filtered students

---

### 6. Get Students by Guardian

**Endpoint:** `GET /api/v1/students/guardian/{guardianId}`

**Test Case 1: Valid Guardian with Students**
```bash
curl -X GET "http://localhost:3004/api/v1/students/guardian/550e8400-e29b-41d4-a716-446655440005?page=0&size=20"
```

**Expected Response:** `200 OK` with guardian's children

---

**Test Case 2: Guardian with No Students**
```bash
curl -X GET "http://localhost:3004/api/v1/students/guardian/550e8400-e29b-41d4-a716-999999999999"
```

**Expected Response:** `200 OK` with empty content array

---

### 7. Search Students

**Endpoint:** `GET /api/v1/students/search`

**Test Case 1: Search by Enrollment Number**
```bash
curl -X GET "http://localhost:3004/api/v1/students/search?query=STU2024"
```

**Expected Response:** `200 OK` with matching students

---

**Test Case 2: Search by Roll Number**
```bash
curl -X GET "http://localhost:3004/api/v1/students/search?query=001"
```

**Expected Response:** `200 OK` with matching students

---

**Test Case 3: Search by Academic Year**
```bash
curl -X GET "http://localhost:3004/api/v1/students/search?query=2024-2025"
```

**Expected Response:** `200 OK` with matching students

---

**Test Case 4: No Results**
```bash
curl -X GET "http://localhost:3004/api/v1/students/search?query=NONEXISTENT"
```

**Expected Response:** `200 OK` with empty content array

---

### 8. Update Student

**Endpoint:** `PUT /api/v1/students/{id}/update`

**Test Case 1: Update Single Field**
```bash
curl -X PUT http://localhost:3004/api/v1/students/550e8400-e29b-41d4-a716-446655440000/update \
  -H "Content-Type: application/json" \
  -d '{
    "rollNumber": "002"
  }'
```

**Expected Response:** `200 OK`

---

**Test Case 2: Update Multiple Fields**
```bash
curl -X PUT http://localhost:3004/api/v1/students/550e8400-e29b-41d4-a716-446655440000/update \
  -H "Content-Type: application/json" \
  -d '{
    "rollNumber": "003",
    "classId": "550e8400-e29b-41d4-a716-446655440007",
    "academicYear": "2025-2026"
  }'
```

**Expected Response:** `200 OK`

---

**Test Case 3: Update with Duplicate Enrollment Number**
```bash
curl -X PUT http://localhost:3004/api/v1/students/550e8400-e29b-41d4-a716-446655440000/update \
  -H "Content-Type: application/json" \
  -d '{
    "enrollmentNumber": "STU2024002"
  }'
```

**Expected Response:** `409 Conflict` (if STU2024002 already exists)

---

**Test Case 4: Update Non-existent Student**
```bash
curl -X PUT http://localhost:3004/api/v1/students/550e8400-e29b-41d4-a716-999999999999/update \
  -H "Content-Type: application/json" \
  -d '{
    "rollNumber": "999"
  }'
```

**Expected Response:** `404 Not Found`

---

### 9. Get Student Count by School

**Endpoint:** `GET /api/v1/students/count/school/{schoolId}`

**Test Case 1: Valid School ID**
```bash
curl -X GET http://localhost:3004/api/v1/students/count/school/550e8400-e29b-41d4-a716-446655440004
```

**Expected Response:** `200 OK`
```json
{
  "success": true,
  "message": "Student count retrieved successfully",
  "data": 150,
  "timestamp": 1705315800000
}
```

---

### 10. Get Student Count by Class

**Endpoint:** `GET /api/v1/students/count/class/{classId}`

**Test Case 1: Valid Class ID**
```bash
curl -X GET http://localhost:3004/api/v1/students/count/class/550e8400-e29b-41d4-a716-446655440002
```

**Expected Response:** `200 OK`
```json
{
  "success": true,
  "message": "Student count retrieved successfully",
  "data": 30,
  "timestamp": 1705315800000
}
```

---

### 11. Delete Student

**Endpoint:** `DELETE /api/v1/students/{id}`

**Test Case 1: Valid Student ID**
```bash
curl -X DELETE http://localhost:3004/api/v1/students/550e8400-e29b-41d4-a716-446655440000
```

**Expected Response:** `200 OK`
```json
{
  "success": true,
  "message": "Student deleted successfully",
  "data": null,
  "timestamp": 1705315800000
}
```

---

**Test Case 2: Non-existent Student ID**
```bash
curl -X DELETE http://localhost:3004/api/v1/students/550e8400-e29b-41d4-a716-999999999999
```

**Expected Response:** `404 Not Found`

---

## 🔄 Complete Test Flow

### Scenario: Student Lifecycle

1. **Create a student**
```bash
curl -X POST http://localhost:3004/api/v1/students/create \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "550e8400-e29b-41d4-a716-446655440001",
    "enrollmentNumber": "STU2024TEST",
    "classId": "550e8400-e29b-41d4-a716-446655440002",
    "sectionId": "550e8400-e29b-41d4-a716-446655440003",
    "schoolId": "550e8400-e29b-41d4-a716-446655440004",
    "rollNumber": "TEST001"
  }'
```
*Save the returned student ID*

2. **Retrieve the student**
```bash
curl -X GET http://localhost:3004/api/v1/students/{STUDENT_ID}
```

3. **Update the student**
```bash
curl -X PUT http://localhost:3004/api/v1/students/{STUDENT_ID}/update \
  -H "Content-Type: application/json" \
  -d '{
    "rollNumber": "TEST002"
  }'
```

4. **Search for the student**
```bash
curl -X GET "http://localhost:3004/api/v1/students/search?query=TEST"
```

5. **Delete the student**
```bash
curl -X DELETE http://localhost:3004/api/v1/students/{STUDENT_ID}
```

6. **Verify deletion**
```bash
curl -X GET http://localhost:3004/api/v1/students/{STUDENT_ID}
```
*Should return 404*

---

## 📊 Postman Collection

Import this JSON into Postman for easy testing:

```json
{
  "info": {
    "name": "Student Service API",
    "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
  },
  "item": [
    {
      "name": "Create Student",
      "request": {
        "method": "POST",
        "header": [{"key": "Content-Type", "value": "application/json"}],
        "url": "http://localhost:3004/api/v1/students/create",
        "body": {
          "mode": "raw",
          "raw": "{\n  \"userId\": \"550e8400-e29b-41d4-a716-446655440001\",\n  \"enrollmentNumber\": \"STU2024001\",\n  \"classId\": \"550e8400-e29b-41d4-a716-446655440002\",\n  \"sectionId\": \"550e8400-e29b-41d4-a716-446655440003\",\n  \"schoolId\": \"550e8400-e29b-41d4-a716-446655440004\"\n}"
        }
      }
    }
  ]
}
```

---

## ✅ Test Checklist

- [ ] Create student with all fields
- [ ] Create student with only required fields
- [ ] Create student with duplicate enrollment number (should fail)
- [ ] Create student with invalid enrollment format (should fail)
- [ ] Get student by ID
- [ ] Get student by enrollment number
- [ ] Get student by user ID
- [ ] List students with default pagination
- [ ] List students with custom pagination
- [ ] List students filtered by school
- [ ] List students filtered by class
- [ ] List students filtered by section
- [ ] Get students by guardian
- [ ] Search students by enrollment number
- [ ] Search students by roll number
- [ ] Update student single field
- [ ] Update student multiple fields
- [ ] Delete student
- [ ] Get student count by school
- [ ] Get student count by class

---

## 🐛 Common Issues

### Issue 1: Connection Refused
**Solution:** Ensure Student Service is running on port 3004

### Issue 2: 404 Not Found
**Solution:** Check the base URL includes `/api/v1`

### Issue 3: Validation Errors
**Solution:** Verify all required fields are provided and formats are correct

### Issue 4: 409 Conflict
**Solution:** Enrollment number must be unique, use a different value

---

## 📝 Notes

- All UUIDs must be valid UUID format
- Enrollment numbers must be 6-20 alphanumeric characters
- Roll numbers must be 1-10 alphanumeric characters
- Academic year format: YYYY-YYYY (e.g., 2024-2025)
- Date format: yyyy-MM-dd (e.g., 2024-04-01)
