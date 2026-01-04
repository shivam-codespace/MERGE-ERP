# 📮 POSTMAN TESTING GUIDE - MergeERP Backend

## 🎯 Complete API Testing Documentation

**Last Updated**: December 1, 2024  
**Total Services**: 16  
**Total Endpoints**: 150+

---

## 📋 TABLE OF CONTENTS

1. [Setup Instructions](#setup-instructions)
2. [Environment Variables](#environment-variables)
3. [Authentication Flow](#authentication-flow)
4. [Service-by-Service Testing](#service-by-service-testing)
5. [Common Test Scenarios](#common-test-scenarios)
6. [Troubleshooting](#troubleshooting)

---

## 🔧 SETUP INSTRUCTIONS

### Step 1: Import Postman Collection

1. Open Postman
2. Click **Import** button
3. Select **Raw Text** tab
4. Copy the JSON collection from `POSTMAN-COLLECTION.json` (see below)
5. Click **Import**

### Step 2: Create Environment

1. Click **Environments** (left sidebar)
2. Click **+** to create new environment
3. Name it: `MergeERP - Local`
4. Add variables (see Environment Variables section)
5. Click **Save**

### Step 3: Select Environment

1. Click environment dropdown (top right)
2. Select `MergeERP - Local`

---

## 🌍 ENVIRONMENT VARIABLES

Create these variables in your Postman environment:

```javascript
// Base URLs
auth_url = http://localhost:9081/api/v1
user_url = http://localhost:3002/api/v1
school_url = http://localhost:3003/api/v1
teacher_url = http://localhost:3004/api/v1
student_url = http://localhost:3005/api/v1
parent_url = http://localhost:3006/api/v1
attendance_url = http://localhost:3007/api/v1
exam_url = http://localhost:3008/api/v1
grades_url = http://localhost:3009/api/v1
fee_url = http://localhost:3010/api/v1
library_url = http://localhost:3011/api/v1
assignment_url = http://localhost:3012/api/v1
utils_url = http://localhost:3013/api/v1
transport_url = http://localhost:3014/api/v1
document_url = http://localhost:3015/api/v1
notification_url = http://localhost:8087

// Authentication
access_token = (will be set automatically)
refresh_token = (will be set automatically)
user_id = (will be set automatically)
school_id = (will be set automatically)

// Test Data
test_email = admin@school.com
test_password = admin123
```

---

## 🔐 AUTHENTICATION FLOW

### 1. Register New User

**Endpoint**: `POST {{auth_url}}/auth/register`

**Request Body**:
```json
{
  "email": "admin@school.com",
  "password": "admin123",
  "firstName": "Admin",
  "lastName": "User",
  "role": "SUPER_ADMIN",
  "phoneNumber": "+1234567890"
}
```

**Expected Response** (201 Created):
```json
{
  "success": true,
  "message": "User registered successfully",
  "data": {
    "userId": "uuid-here",
    "email": "admin@school.com",
    "role": "SUPER_ADMIN"
  }
}
```

**Postman Test Script**:
```javascript
// Save user_id for later use
if (pm.response.code === 201) {
    const response = pm.response.json();
    pm.environment.set("user_id", response.data.userId);
    pm.test("User registered successfully", () => {
        pm.expect(response.success).to.be.true;
    });
}
```

---

### 2. Login

**Endpoint**: `POST {{auth_url}}/auth/login`

**Request Body**:
```json
{
  "email": "{{test_email}}",
  "password": "{{test_password}}"
}
```

**Expected Response** (200 OK):
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "expiresIn": 900000,
    "user": {
      "id": "uuid-here",
      "email": "admin@school.com",
      "role": "SUPER_ADMIN",
      "firstName": "Admin",
      "lastName": "User"
    }
  }
}
```

**Postman Test Script**:
```javascript
// Save tokens for authentication
if (pm.response.code === 200) {
    const response = pm.response.json();
    pm.environment.set("access_token", response.data.accessToken);
    pm.environment.set("refresh_token", response.data.refreshToken);
    pm.environment.set("user_id", response.data.user.id);
    
    pm.test("Login successful", () => {
        pm.expect(response.success).to.be.true;
        pm.expect(response.data.accessToken).to.exist;
    });
}
```

---

### 3. Refresh Token

**Endpoint**: `POST {{auth_url}}/auth/refresh`

**Request Body**:
```json
{
  "refreshToken": "{{refresh_token}}"
}
```

**Expected Response** (200 OK):
```json
{
  "success": true,
  "message": "Token refreshed successfully",
  "data": {
    "accessToken": "new-access-token-here",
    "tokenType": "Bearer",
    "expiresIn": 900000
  }
}
```

---

### 4. Logout

**Endpoint**: `POST {{auth_url}}/auth/logout`

**Headers**:
```
Authorization: Bearer {{access_token}}
```

**Expected Response** (200 OK):
```json
{
  "success": true,
  "message": "Logout successful"
}
```

---

## 🏫 SERVICE-BY-SERVICE TESTING

### 1️⃣ AUTH-SERVICE (Port 9081)

#### Health Check
```
GET {{auth_url}}/actuator/health
```

#### Swagger UI
```
GET http://localhost:9081/api/v1/swagger-ui.html
```

#### All Endpoints
- `POST /auth/register` - Register new user
- `POST /auth/login` - Login
- `POST /auth/refresh` - Refresh token
- `POST /auth/logout` - Logout
- `POST /auth/forgot-password` - Forgot password
- `POST /auth/reset-password` - Reset password
- `GET /auth/verify-email` - Verify email

---

### 2️⃣ USER-SERVICE (Port 3002)

#### Create User Profile

**Endpoint**: `POST {{user_url}}/users`

**Headers**:
```
Authorization: Bearer {{access_token}}
Content-Type: application/json
```

**Request Body**:
```json
{
  "email": "teacher@school.com",
  "firstName": "John",
  "lastName": "Doe",
  "role": "TEACHER",
  "phoneNumber": "+1234567890",
  "dateOfBirth": "1990-01-15",
  "gender": "MALE",
  "address": "123 Main St",
  "city": "New York",
  "state": "NY",
  "zipCode": "10001"
}
```

**Expected Response** (201 Created):
```json
{
  "success": true,
  "message": "User created successfully",
  "data": {
    "id": "uuid-here",
    "email": "teacher@school.com",
    "firstName": "John",
    "lastName": "Doe",
    "role": "TEACHER",
    "status": "ACTIVE",
    "createdAt": "2024-12-01T10:00:00"
  }
}
```

#### Get User by ID

**Endpoint**: `GET {{user_url}}/users/{{user_id}}`

**Headers**:
```
Authorization: Bearer {{access_token}}
```

#### Update User

**Endpoint**: `PUT {{user_url}}/users/{{user_id}}`

**Headers**:
```
Authorization: Bearer {{access_token}}
Content-Type: application/json
```

**Request Body**:
```json
{
  "firstName": "John Updated",
  "phoneNumber": "+1234567899"
}
```

#### Get All Users (Paginated)

**Endpoint**: `GET {{user_url}}/users?page=0&size=20`

**Headers**:
```
Authorization: Bearer {{access_token}}
```

#### Delete User

**Endpoint**: `DELETE {{user_url}}/users/{{user_id}}`

**Headers**:
```
Authorization: Bearer {{access_token}}
```

---

### 3️⃣ SCHOOL-SERVICE (Port 3003)

#### Create School

**Endpoint**: `POST {{school_url}}/schools`

**Headers**:
```
Authorization: Bearer {{access_token}}
Content-Type: application/json
```

**Request Body**:
```json
{
  "name": "Springfield High School",
  "code": "SHS001",
  "email": "info@springfield.edu",
  "phone": "+1234567890",
  "address": "123 School St",
  "city": "Springfield",
  "state": "IL",
  "zipCode": "62701",
  "principalName": "Dr. Smith",
  "establishedYear": 1990,
  "affiliationNumber": "AFF123456",
  "boardType": "CBSE"
}
```

**Expected Response** (201 Created):
```json
{
  "success": true,
  "message": "School created successfully",
  "data": {
    "id": "uuid-here",
    "name": "Springfield High School",
    "code": "SHS001",
    "status": "ACTIVE",
    "createdAt": "2024-12-01T10:00:00"
  }
}
```

**Postman Test Script**:
```javascript
if (pm.response.code === 201) {
    const response = pm.response.json();
    pm.environment.set("school_id", response.data.id);
}
```

#### Create Class

**Endpoint**: `POST {{school_url}}/schools/{{school_id}}/classes`

**Request Body**:
```json
{
  "name": "Class 10",
  "section": "A",
  "academicYear": "2024-2025",
  "capacity": 40,
  "classTeacherId": "teacher-uuid-here"
}
```

#### Get School by ID

**Endpoint**: `GET {{school_url}}/schools/{{school_id}}`

#### Get All Schools

**Endpoint**: `GET {{school_url}}/schools?page=0&size=20`

#### Update School

**Endpoint**: `PUT {{school_url}}/schools/{{school_id}}`

#### Delete School

**Endpoint**: `DELETE {{school_url}}/schools/{{school_id}}`

---

### 4️⃣ STUDENT-SERVICE (Port 3005)

#### Create Student

**Endpoint**: `POST {{student_url}}/students`

**Headers**:
```
Authorization: Bearer {{access_token}}
Content-Type: application/json
```

**Request Body**:
```json
{
  "schoolId": "{{school_id}}",
  "classId": "class-uuid-here",
  "rollNumber": "2024001",
  "admissionNumber": "ADM2024001",
  "firstName": "Alice",
  "lastName": "Johnson",
  "dateOfBirth": "2010-05-15",
  "gender": "FEMALE",
  "bloodGroup": "O+",
  "email": "alice.johnson@student.com",
  "phone": "+1234567890",
  "address": "456 Student Ave",
  "city": "Springfield",
  "state": "IL",
  "zipCode": "62701",
  "parentId": "parent-uuid-here",
  "admissionDate": "2024-04-01",
  "academicYear": "2024-2025"
}
```

**Expected Response** (201 Created):
```json
{
  "success": true,
  "message": "Student created successfully",
  "data": {
    "id": "uuid-here",
    "rollNumber": "2024001",
    "firstName": "Alice",
    "lastName": "Johnson",
    "status": "ACTIVE",
    "createdAt": "2024-12-01T10:00:00"
  }
}
```

#### Get Student by ID

**Endpoint**: `GET {{student_url}}/students/{{student_id}}`

#### Get Students by Class

**Endpoint**: `GET {{student_url}}/students?schoolId={{school_id}}&classId={{class_id}}&section=A`

#### Update Student

**Endpoint**: `PUT {{student_url}}/students/{{student_id}}`

#### Delete Student

**Endpoint**: `DELETE {{student_url}}/students/{{student_id}}`

---

### 5️⃣ TEACHER-SERVICE (Port 3004)

#### Create Teacher

**Endpoint**: `POST {{teacher_url}}/teachers`

**Request Body**:
```json
{
  "schoolId": "{{school_id}}",
  "employeeId": "EMP001",
  "firstName": "Robert",
  "lastName": "Brown",
  "email": "robert.brown@school.com",
  "phone": "+1234567890",
  "dateOfBirth": "1985-03-20",
  "gender": "MALE",
  "qualification": "M.Sc. Mathematics",
  "experience": 10,
  "joiningDate": "2020-06-01",
  "subjects": ["Mathematics", "Physics"],
  "address": "789 Teacher Rd",
  "city": "Springfield",
  "state": "IL",
  "zipCode": "62701"
}
```

#### Get Teacher by ID

**Endpoint**: `GET {{teacher_url}}/teachers/{{teacher_id}}`

#### Get Teachers by School

**Endpoint**: `GET {{teacher_url}}/teachers?schoolId={{school_id}}`

---

### 6️⃣ ATTENDANCE-SERVICE (Port 3007)

#### Mark Attendance

**Endpoint**: `POST {{attendance_url}}/attendance`

**Request Body**:
```json
{
  "schoolId": "{{school_id}}",
  "classId": "class-uuid-here",
  "section": "A",
  "date": "2024-12-01",
  "attendanceRecords": [
    {
      "studentId": "student-uuid-1",
      "status": "PRESENT",
      "remarks": ""
    },
    {
      "studentId": "student-uuid-2",
      "status": "ABSENT",
      "remarks": "Sick leave"
    }
  ]
}
```

#### Get Attendance by Date

**Endpoint**: `GET {{attendance_url}}/attendance?schoolId={{school_id}}&classId={{class_id}}&date=2024-12-01`

#### Get Student Attendance Report

**Endpoint**: `GET {{attendance_url}}/attendance/student/{{student_id}}?startDate=2024-11-01&endDate=2024-11-30`

---

### 7️⃣ EXAM-SERVICE (Port 3008)

#### Create Exam

**Endpoint**: `POST {{exam_url}}/exams`

**Request Body**:
```json
{
  "schoolId": "{{school_id}}",
  "name": "Mid-Term Examination",
  "examType": "MID_TERM",
  "academicYear": "2024-2025",
  "startDate": "2024-12-15",
  "endDate": "2024-12-20",
  "classes": ["class-uuid-1", "class-uuid-2"],
  "totalMarks": 100,
  "passingMarks": 40
}
```

#### Get Exam by ID

**Endpoint**: `GET {{exam_url}}/exams/{{exam_id}}`

#### Create Exam Schedule

**Endpoint**: `POST {{exam_url}}/exams/{{exam_id}}/schedule`

**Request Body**:
```json
{
  "schedules": [
    {
      "subjectId": "subject-uuid-1",
      "subjectName": "Mathematics",
      "date": "2024-12-15",
      "startTime": "09:00:00",
      "endTime": "12:00:00",
      "maxMarks": 100
    }
  ]
}
```

---

### 8️⃣ GRADES-SERVICE (Port 3009)

#### Submit Grades

**Endpoint**: `POST {{grades_url}}/grades`

**Request Body**:
```json
{
  "examId": "exam-uuid-here",
  "studentId": "student-uuid-here",
  "subjectId": "subject-uuid-here",
  "marksObtained": 85,
  "maxMarks": 100,
  "grade": "A",
  "remarks": "Excellent performance"
}
```

#### Get Student Grades

**Endpoint**: `GET {{grades_url}}/grades/student/{{student_id}}?examId={{exam_id}}`

#### Get Class Grades

**Endpoint**: `GET {{grades_url}}/grades/class/{{class_id}}?examId={{exam_id}}`

---

### 9️⃣ FEE-SERVICE (Port 3010)

#### Create Fee Structure

**Endpoint**: `POST {{fee_url}}/fees/structure`

**Request Body**:
```json
{
  "schoolId": "{{school_id}}",
  "classId": "class-uuid-here",
  "academicYear": "2024-2025",
  "feeComponents": [
    {
      "name": "Tuition Fee",
      "amount": 5000,
      "frequency": "MONTHLY"
    },
    {
      "name": "Library Fee",
      "amount": 500,
      "frequency": "ANNUAL"
    }
  ],
  "totalAmount": 5500
}
```

#### Generate Fee Invoice

**Endpoint**: `POST {{fee_url}}/fees/invoice`

**Request Body**:
```json
{
  "studentId": "student-uuid-here",
  "feeStructureId": "fee-structure-uuid",
  "month": "DECEMBER",
  "year": 2024,
  "dueDate": "2024-12-10"
}
```

#### Record Payment

**Endpoint**: `POST {{fee_url}}/fees/payment`

**Request Body**:
```json
{
  "invoiceId": "invoice-uuid-here",
  "amount": 5500,
  "paymentMethod": "ONLINE",
  "transactionId": "TXN123456",
  "paymentDate": "2024-12-01"
}
```

#### Get Student Fee Status

**Endpoint**: `GET {{fee_url}}/fees/student/{{student_id}}/status`

---

### 🔟 ASSIGNMENT-SERVICE (Port 3012)

#### Create Assignment

**Endpoint**: `POST {{assignment_url}}/assignments`

**Request Body**:
```json
{
  "schoolId": "{{school_id}}",
  "classId": "class-uuid-here",
  "subjectId": "subject-uuid-here",
  "teacherId": "teacher-uuid-here",
  "title": "Mathematics Assignment 1",
  "description": "Solve problems from Chapter 5",
  "dueDate": "2024-12-15",
  "maxMarks": 20,
  "attachmentUrl": "https://example.com/assignment.pdf"
}
```

#### Submit Assignment

**Endpoint**: `POST {{assignment_url}}/assignments/{{assignment_id}}/submit`

**Request Body**:
```json
{
  "studentId": "student-uuid-here",
  "submissionUrl": "https://example.com/submission.pdf",
  "remarks": "Completed all problems"
}
```

#### Grade Assignment

**Endpoint**: `POST {{assignment_url}}/assignments/submissions/{{submission_id}}/grade`

**Request Body**:
```json
{
  "marksObtained": 18,
  "feedback": "Good work! Minor calculation error in Q3."
}
```

---

### 1️⃣1️⃣ UTILS-SERVICE (Port 3013)

#### Generate Timetable

**Endpoint**: `POST {{utils_url}}/timetable/generate`

**Request Body**:
```json
{
  "schoolId": "{{school_id}}",
  "classId": "class-uuid-here",
  "section": "A",
  "academicYear": "2024-2025",
  "entries": [
    {
      "dayOfWeek": "MONDAY",
      "startTime": "09:00:00",
      "endTime": "10:00:00",
      "subjectId": "subject-uuid-1",
      "subjectName": "Mathematics",
      "teacherId": "teacher-uuid-1",
      "teacherName": "Mr. Smith",
      "roomNumber": "101"
    }
  ]
}
```

#### Generate Admit Card

**Endpoint**: `POST {{utils_url}}/exam/admit-card/generate`

**Request Body**:
```json
{
  "schoolId": "{{school_id}}",
  "examId": "exam-uuid-here",
  "studentId": "student-uuid-here",
  "includeQRCode": true,
  "includeBarcode": true
}
```

#### Generate Fee Slip

**Endpoint**: `POST {{utils_url}}/fees/slip/generate`

**Request Body**:
```json
{
  "schoolId": "{{school_id}}",
  "studentId": "student-uuid-here",
  "academicYear": "2024-2025",
  "month": "DECEMBER",
  "includePendingFees": true,
  "includeQRCode": true,
  "format": "PDF"
}
```

#### Generate ID Card

**Endpoint**: `POST {{utils_url}}/id-card/generate`

**Request Body**:
```json
{
  "schoolId": "{{school_id}}",
  "studentId": "student-uuid-here",
  "includePhoto": true,
  "includeQRCode": true,
  "academicYear": "2024-2025"
}
```

#### Generate Report Card

**Endpoint**: `POST {{utils_url}}/result/generate`

**Request Body**:
```json
{
  "schoolId": "{{school_id}}",
  "examId": "exam-uuid-here",
  "studentId": "student-uuid-here",
  "includeGrades": true,
  "includeRemarks": true,
  "includeQRCode": true
}
```

#### Download Document

**Endpoint**: `GET {{utils_url}}/documents/{{document_id}}/download`

---

### 1️⃣2️⃣ NOTIFICATION-SERVICE (Port 8087)

#### Send Email Notification

**Endpoint**: `POST {{notification_url}}/notifications/email`

**Request Body**:
```json
{
  "to": ["user@example.com"],
  "subject": "Welcome to MergeERP",
  "body": "Thank you for registering!",
  "priority": "HIGH"
}
```

#### Send SMS Notification

**Endpoint**: `POST {{notification_url}}/notifications/sms`

**Request Body**:
```json
{
  "phoneNumber": "+1234567890",
  "message": "Your OTP is 123456",
  "priority": "URGENT"
}
```

#### Send Push Notification

**Endpoint**: `POST {{notification_url}}/notifications/push`

**Request Body**:
```json
{
  "userId": "user-uuid-here",
  "title": "New Assignment",
  "body": "You have a new assignment in Mathematics",
  "data": {
    "assignmentId": "assignment-uuid-here"
  }
}
```

#### Get Notification History

**Endpoint**: `GET {{notification_url}}/notifications/history?userId={{user_id}}&page=0&size=20`

---

## 🧪 COMMON TEST SCENARIOS

### Scenario 1: Complete Student Enrollment Flow

```javascript
// 1. Register Admin
POST {{auth_url}}/auth/register

// 2. Login as Admin
POST {{auth_url}}/auth/login

// 3. Create School
POST {{school_url}}/schools

// 4. Create Class
POST {{school_url}}/schools/{{school_id}}/classes

// 5. Create Teacher
POST {{teacher_url}}/teachers

// 6. Create Student
POST {{student_url}}/students

// 7. Generate ID Card
POST {{utils_url}}/id-card/generate
```

### Scenario 2: Exam and Result Flow

```javascript
// 1. Create Exam
POST {{exam_url}}/exams

// 2. Create Exam Schedule
POST {{exam_url}}/exams/{{exam_id}}/schedule

// 3. Generate Admit Cards
POST {{utils_url}}/exam/admit-card/generate

// 4. Submit Grades
POST {{grades_url}}/grades

// 5. Generate Report Cards
POST {{utils_url}}/result/generate
```

### Scenario 3: Fee Management Flow

```javascript
// 1. Create Fee Structure
POST {{fee_url}}/fees/structure

// 2. Generate Fee Invoice
POST {{fee_url}}/fees/invoice

// 3. Generate Fee Slip
POST {{utils_url}}/fees/slip/generate

// 4. Record Payment
POST {{fee_url}}/fees/payment

// 5. Check Fee Status
GET {{fee_url}}/fees/student/{{student_id}}/status
```

---

## 🔍 TROUBLESHOOTING

### Issue: 401 Unauthorized

**Solution**:
1. Ensure you're logged in
2. Check if `access_token` is set in environment
3. Verify token hasn't expired
4. Try refreshing token

### Issue: 403 Forbidden

**Solution**:
1. Check user role permissions
2. Verify you have access to the resource
3. Ensure school_id matches user's school

### Issue: 404 Not Found

**Solution**:
1. Verify the endpoint URL is correct
2. Check if resource ID exists
3. Ensure service is running on correct port

### Issue: 500 Internal Server Error

**Solution**:
1. Check service logs
2. Verify database is running
3. Check if all required fields are provided
4. Verify Feign client URLs are correct

---

## 📊 POSTMAN TEST SCRIPTS

### Global Test Script (Add to Collection)

```javascript
// Automatically save tokens
pm.test("Status code is successful", function () {
    pm.expect(pm.response.code).to.be.oneOf([200, 201, 204]);
});

// Save access token if present
if (pm.response.json().data && pm.response.json().data.accessToken) {
    pm.environment.set("access_token", pm.response.json().data.accessToken);
}

// Save refresh token if present
if (pm.response.json().data && pm.response.json().data.refreshToken) {
    pm.environment.set("refresh_token", pm.response.json().data.refreshToken);
}

// Log response time
console.log("Response time: " + pm.response.responseTime + "ms");
```

### Pre-request Script (Add to Collection)

```javascript
// Automatically add Authorization header
if (pm.environment.get("access_token")) {
    pm.request.headers.add({
        key: "Authorization",
        value: "Bearer " + pm.environment.get("access_token")
    });
}

// Add timestamp
pm.environment.set("timestamp", new Date().toISOString());
```

---

## 📝 NOTES

1. **Always start with authentication** - Login first to get access token
2. **Use environment variables** - Don't hardcode IDs
3. **Check response status** - Verify 200/201 status codes
4. **Save important IDs** - Use test scripts to save IDs
5. **Test in order** - Some endpoints depend on others
6. **Check Swagger** - Use Swagger UI for detailed API docs
7. **Monitor logs** - Check service logs for errors

---

**Document Version**: 1.0  
**Last Updated**: December 1, 2024  
**Status**: ✅ Ready for Testing
