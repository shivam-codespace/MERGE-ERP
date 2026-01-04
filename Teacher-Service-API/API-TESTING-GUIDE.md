# 🧪 Teacher Service API - Testing Guide

## Prerequisites

1. Teacher Service running on `http://localhost:3005`
2. Auth Service running on `http://localhost:9081`
3. MySQL database `merge_erp_teacher` created
4. Valid JWT tokens for different roles

---

## 🔐 Step 1: Get JWT Tokens

### Get School Admin Token
```bash
curl -X POST http://localhost:9081/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "schooladmin@school.com",
    "password": "password123"
  }'
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "role": "ROLE_SCHOOL_ADMIN",
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "schoolId": "550e8400-e29b-41d4-a716-446655440001"
}
```

### Get Super Admin Token
```bash
curl -X POST http://localhost:9081/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "superadmin@mergeerp.com",
    "password": "admin123"
  }'
```

### Get Teacher Token
```bash
curl -X POST http://localhost:9081/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "teacher@school.com",
    "password": "teacher123"
  }'
```

---

## 📝 Test Scenarios

### 1. Create Teacher (as School Admin)

**Test Case 1: Valid Teacher Creation**
```bash
curl -X POST http://localhost:3005/api/v1/teachers \
  -H "Authorization: Bearer SCHOOL_ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@school.com",
    "phone": "+1234567890",
    "gender": "MALE",
    "dob": "1985-05-15",
    "schoolId": "550e8400-e29b-41d4-a716-446655440001",
    "subjectSpecialization": "Mathematics, Physics",
    "joinDate": "2024-01-15"
  }'
```

**Expected Response:** `201 Created`
```json
{
  "success": true,
  "message": "Teacher created successfully",
  "data": {
    "id": "generated-uuid",
    "firstName": "John",
    "lastName": "Doe",
    "fullName": "John Doe",
    "email": "john.doe@school.com",
    "teacherCode": "TCH202400001",
    "status": "ACTIVE"
  },
  "timestamp": 1705315800000
}
```

---

**Test Case 2: Duplicate Email**
```bash
curl -X POST http://localhost:3005/api/v1/teachers \
  -H "Authorization: Bearer SCHOOL_ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Jane",
    "lastName": "Smith",
    "email": "john.doe@school.com",
    "phone": "+1234567891",
    "gender": "FEMALE",
    "schoolId": "550e8400-e29b-41d4-a716-446655440001"
  }'
```

**Expected Response:** `409 Conflict`
```json
{
  "success": false,
  "message": "Teacher with email john.doe@school.com already exists",
  "data": null,
  "timestamp": 1705315800000
}
```

---

**Test Case 3: School Mismatch**
```bash
curl -X POST http://localhost:3005/api/v1/teachers \
  -H "Authorization: Bearer SCHOOL_ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Jane",
    "lastName": "Smith",
    "email": "jane.smith@school.com",
    "phone": "+1234567892",
    "gender": "FEMALE",
    "schoolId": "different-school-id"
  }'
```

**Expected Response:** `403 Forbidden`
```json
{
  "success": false,
  "message": "School admin can only create teachers for their own school",
  "data": null,
  "timestamp": 1705315800000
}
```

---

**Test Case 4: Missing Required Fields**
```bash
curl -X POST http://localhost:3005/api/v1/teachers \
  -H "Authorization: Bearer SCHOOL_ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John"
  }'
```

**Expected Response:** `400 Bad Request`
```json
{
  "success": false,
  "message": "Validation failed",
  "data": {
    "lastName": "Last name is required",
    "email": "Email is required",
    "phone": "Phone is required",
    "gender": "Gender is required",
    "schoolId": "School ID is required"
  },
  "timestamp": 1705315800000
}
```

---

**Test Case 5: Super Admin Cannot Create**
```bash
curl -X POST http://localhost:3005/api/v1/teachers \
  -H "Authorization: Bearer SUPER_ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "email": "john@school.com",
    "phone": "+1234567890",
    "gender": "MALE",
    "schoolId": "550e8400-e29b-41d4-a716-446655440001"
  }'
```

**Expected Response:** `403 Forbidden`

---

### 2. Get Teacher by ID

**Test Case 1: School Admin Gets Own School Teacher**
```bash
curl -X GET http://localhost:3005/api/v1/teachers/{teacherId} \
  -H "Authorization: Bearer SCHOOL_ADMIN_TOKEN"
```

**Expected Response:** `200 OK`

---

**Test Case 2: School Admin Gets Other School Teacher**
```bash
curl -X GET http://localhost:3005/api/v1/teachers/{other-school-teacher-id} \
  -H "Authorization: Bearer SCHOOL_ADMIN_TOKEN"
```

**Expected Response:** `403 Forbidden`

---

**Test Case 3: Teacher Gets Own Profile**
```bash
curl -X GET http://localhost:3005/api/v1/teachers/{own-teacher-id} \
  -H "Authorization: Bearer TEACHER_TOKEN"
```

**Expected Response:** `200 OK`

---

**Test Case 4: Teacher Gets Other Teacher Profile**
```bash
curl -X GET http://localhost:3005/api/v1/teachers/{other-teacher-id} \
  -H "Authorization: Bearer TEACHER_TOKEN"
```

**Expected Response:** `403 Forbidden`

---

**Test Case 5: Super Admin Gets Any Teacher**
```bash
curl -X GET http://localhost:3005/api/v1/teachers/{any-teacher-id} \
  -H "Authorization: Bearer SUPER_ADMIN_TOKEN"
```

**Expected Response:** `200 OK`

---

### 3. List Teachers

**Test Case 1: School Admin Lists Own School Teachers**
```bash
curl -X GET "http://localhost:3005/api/v1/teachers?page=0&size=20" \
  -H "Authorization: Bearer SCHOOL_ADMIN_TOKEN"
```

**Expected Response:** `200 OK` with teachers from their school only

---

**Test Case 2: Super Admin Lists All Teachers**
```bash
curl -X GET "http://localhost:3005/api/v1/teachers?page=0&size=20" \
  -H "Authorization: Bearer SUPER_ADMIN_TOKEN"
```

**Expected Response:** `200 OK` with all teachers

---

**Test Case 3: Filter by Status**
```bash
curl -X GET "http://localhost:3005/api/v1/teachers?status=ACTIVE&page=0&size=20" \
  -H "Authorization: Bearer SCHOOL_ADMIN_TOKEN"
```

**Expected Response:** `200 OK` with active teachers only

---

**Test Case 4: Filter by Subject**
```bash
curl -X GET "http://localhost:3005/api/v1/teachers?subject=Mathematics&page=0&size=20" \
  -H "Authorization: Bearer SCHOOL_ADMIN_TOKEN"
```

**Expected Response:** `200 OK` with mathematics teachers

---

**Test Case 5: Search by Name**
```bash
curl -X GET "http://localhost:3005/api/v1/teachers?search=John&page=0&size=20" \
  -H "Authorization: Bearer SCHOOL_ADMIN_TOKEN"
```

**Expected Response:** `200 OK` with matching teachers

---

**Test Case 6: Teacher Tries to List**
```bash
curl -X GET "http://localhost:3005/api/v1/teachers?page=0&size=20" \
  -H "Authorization: Bearer TEACHER_TOKEN"
```

**Expected Response:** `403 Forbidden`

---

### 4. Update Teacher

**Test Case 1: Teacher Updates Own Profile**
```bash
curl -X PUT http://localhost:3005/api/v1/teachers/{own-teacher-id} \
  -H "Authorization: Bearer TEACHER_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Smith",
    "phone": "+1234567899"
  }'
```

**Expected Response:** `200 OK`

---

**Test Case 2: Teacher Tries to Update Other Teacher**
```bash
curl -X PUT http://localhost:3005/api/v1/teachers/{other-teacher-id} \
  -H "Authorization: Bearer TEACHER_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Jane"
  }'
```

**Expected Response:** `403 Forbidden`

---

**Test Case 3: School Admin Updates Own School Teacher**
```bash
curl -X PUT http://localhost:3005/api/v1/teachers/{teacher-id} \
  -H "Authorization: Bearer SCHOOL_ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "subjectSpecialization": "Mathematics, Physics, Chemistry"
  }'
```

**Expected Response:** `200 OK`

---

**Test Case 4: School Admin Tries to Update Other School Teacher**
```bash
curl -X PUT http://localhost:3005/api/v1/teachers/{other-school-teacher-id} \
  -H "Authorization: Bearer SCHOOL_ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Jane"
  }'
```

**Expected Response:** `403 Forbidden`

---

### 5. Change Teacher Status

**Test Case 1: School Admin Changes Status**
```bash
curl -X PATCH http://localhost:3005/api/v1/teachers/{teacher-id}/status \
  -H "Authorization: Bearer SCHOOL_ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "status": "INACTIVE"
  }'
```

**Expected Response:** `200 OK`

---

**Test Case 2: Teacher Tries to Change Status**
```bash
curl -X PATCH http://localhost:3005/api/v1/teachers/{own-teacher-id}/status \
  -H "Authorization: Bearer TEACHER_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "status": "INACTIVE"
  }'
```

**Expected Response:** `403 Forbidden`

---

**Test Case 3: Super Admin Changes Any Status**
```bash
curl -X PATCH http://localhost:3005/api/v1/teachers/{any-teacher-id}/status \
  -H "Authorization: Bearer SUPER_ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "status": "SUSPENDED"
  }'
```

**Expected Response:** `200 OK`

---

### 6. Delete Teacher

**Test Case 1: School Admin Deletes Own School Teacher**
```bash
curl -X DELETE http://localhost:3005/api/v1/teachers/{teacher-id} \
  -H "Authorization: Bearer SCHOOL_ADMIN_TOKEN"
```

**Expected Response:** `200 OK`

---

**Test Case 2: School Admin Tries to Delete Other School Teacher**
```bash
curl -X DELETE http://localhost:3005/api/v1/teachers/{other-school-teacher-id} \
  -H "Authorization: Bearer SCHOOL_ADMIN_TOKEN"
```

**Expected Response:** `403 Forbidden`

---

**Test Case 3: Teacher Tries to Delete**
```bash
curl -X DELETE http://localhost:3005/api/v1/teachers/{any-teacher-id} \
  -H "Authorization: Bearer TEACHER_TOKEN"
```

**Expected Response:** `403 Forbidden`

---

### 7. Teacher Dashboard

**Test Case 1: Teacher Gets Own Dashboard**
```bash
curl -X GET http://localhost:3005/api/v1/teachers/{own-teacher-id}/dashboard \
  -H "Authorization: Bearer TEACHER_TOKEN"
```

**Expected Response:** `200 OK`
```json
{
  "success": true,
  "message": "Dashboard data retrieved successfully",
  "data": {
    "classesAssigned": 4,
    "totalStudents": 160,
    "attendanceToday": "89%",
    "upcomingAssignments": 5,
    "recentGradesSubmitted": 12
  },
  "timestamp": 1705315800000
}
```

---

**Test Case 2: Teacher Tries to Get Other Dashboard**
```bash
curl -X GET http://localhost:3005/api/v1/teachers/{other-teacher-id}/dashboard \
  -H "Authorization: Bearer TEACHER_TOKEN"
```

**Expected Response:** `403 Forbidden`

---

**Test Case 3: School Admin Tries to Get Dashboard**
```bash
curl -X GET http://localhost:3005/api/v1/teachers/{teacher-id}/dashboard \
  -H "Authorization: Bearer SCHOOL_ADMIN_TOKEN"
```

**Expected Response:** `403 Forbidden`

---

### 8. Count Operations

**Test Case 1: Get Teacher Count by School**
```bash
curl -X GET http://localhost:3005/api/v1/teachers/count/school/{schoolId} \
  -H "Authorization: Bearer SCHOOL_ADMIN_TOKEN"
```

**Expected Response:** `200 OK`
```json
{
  "success": true,
  "message": "Teacher count retrieved successfully",
  "data": 25,
  "timestamp": 1705315800000
}
```

---

**Test Case 2: Get Teacher Count by Status (Super Admin Only)**
```bash
curl -X GET http://localhost:3005/api/v1/teachers/count/status/ACTIVE \
  -H "Authorization: Bearer SUPER_ADMIN_TOKEN"
```

**Expected Response:** `200 OK`

---

**Test Case 3: School Admin Tries to Get Count by Status**
```bash
curl -X GET http://localhost:3005/api/v1/teachers/count/status/ACTIVE \
  -H "Authorization: Bearer SCHOOL_ADMIN_TOKEN"
```

**Expected Response:** `403 Forbidden`

---

## 🔄 Complete Test Flow

### Scenario: Teacher Lifecycle

1. **School Admin creates teacher**
```bash
curl -X POST http://localhost:3005/api/v1/teachers \
  -H "Authorization: Bearer SCHOOL_ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Test",
    "lastName": "Teacher",
    "email": "test.teacher@school.com",
    "phone": "+1234567890",
    "gender": "MALE",
    "schoolId": "550e8400-e29b-41d4-a716-446655440001",
    "subjectSpecialization": "Mathematics"
  }'
```
*Save the returned teacher ID*

2. **Retrieve the teacher**
```bash
curl -X GET http://localhost:3005/api/v1/teachers/{TEACHER_ID} \
  -H "Authorization: Bearer SCHOOL_ADMIN_TOKEN"
```

3. **Update the teacher**
```bash
curl -X PUT http://localhost:3005/api/v1/teachers/{TEACHER_ID} \
  -H "Authorization: Bearer SCHOOL_ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "subjectSpecialization": "Mathematics, Physics"
  }'
```

4. **Change status to INACTIVE**
```bash
curl -X PATCH http://localhost:3005/api/v1/teachers/{TEACHER_ID}/status \
  -H "Authorization: Bearer SCHOOL_ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "status": "INACTIVE"
  }'
```

5. **Delete the teacher**
```bash
curl -X DELETE http://localhost:3005/api/v1/teachers/{TEACHER_ID} \
  -H "Authorization: Bearer SCHOOL_ADMIN_TOKEN"
```

6. **Verify deletion (status should be DELETED)**
```bash
curl -X GET http://localhost:3005/api/v1/teachers/{TEACHER_ID} \
  -H "Authorization: Bearer SUPER_ADMIN_TOKEN"
```

---

## ✅ Test Checklist

### Creation Tests
- [ ] Create teacher with all fields
- [ ] Create teacher with only required fields
- [ ] Create with duplicate email (should fail)
- [ ] Create with duplicate phone (should fail)
- [ ] Create for different school (should fail for school admin)
- [ ] Create as super admin (should fail)
- [ ] Create as teacher (should fail)

### Retrieval Tests
- [ ] Get teacher by ID (own school)
- [ ] Get teacher by ID (other school - should fail for school admin)
- [ ] Get own profile (as teacher)
- [ ] Get other profile (as teacher - should fail)
- [ ] List teachers (school admin sees own school only)
- [ ] List teachers (super admin sees all)
- [ ] List teachers (teacher - should fail)

### Update Tests
- [ ] Update own profile (as teacher)
- [ ] Update other profile (as teacher - should fail)
- [ ] Update own school teacher (as school admin)
- [ ] Update other school teacher (as school admin - should fail)
- [ ] Update any teacher (as super admin)

### Status Tests
- [ ] Change status (as school admin)
- [ ] Change status (as teacher - should fail)
- [ ] Change status (as super admin)

### Delete Tests
- [ ] Delete own school teacher (as school admin)
- [ ] Delete other school teacher (as school admin - should fail)
- [ ] Delete as teacher (should fail)
- [ ] Delete as super admin

### Dashboard Tests
- [ ] Get own dashboard (as teacher)
- [ ] Get other dashboard (as teacher - should fail)
- [ ] Get dashboard (as admin - should fail)

### Search & Filter Tests
- [ ] Search by name
- [ ] Search by email
- [ ] Search by phone
- [ ] Filter by status
- [ ] Filter by subject
- [ ] Pagination

---

## 🐛 Common Issues

### Issue 1: 401 Unauthorized
**Solution:** Ensure JWT token is valid and not expired

### Issue 2: 403 Forbidden
**Solution:** Check your role has permission for the endpoint

### Issue 3: 409 Conflict
**Solution:** Email or phone already exists, use different values

### Issue 4: School Mismatch
**Solution:** School admin can only manage their own school's teachers

---

## 📝 Notes

- All UUIDs must be valid UUID format
- Email must be unique across all teachers
- Phone must be unique across all teachers
- Teacher code is auto-generated (TCH{YEAR}{SEQUENCE})
- Status values: ACTIVE, INACTIVE, SUSPENDED, DELETED
- Gender values: MALE, FEMALE, OTHER
- Date format: yyyy-MM-dd (e.g., 1985-05-15)
