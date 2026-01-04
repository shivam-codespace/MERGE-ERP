# 📚 COMPLETE API DOCUMENTATION - MergeERP Backend

## Document Information
**Date:** December 2, 2024  
**Version:** 1.0.0  
**Total Services:** 16 Microservices  
**Base URL Pattern:** `http://localhost:{PORT}/api/v1`  
**Authentication:** JWT Bearer Token

---

## 📋 TABLE OF CONTENTS

1. [Auth-Service (Port 9070)](#1-auth-service-port-9070)
2. [User-Service (Port 9071)](#2-user-service-port-9071)
3. [School-Service (Port 9072)](#3-school-service-port-9072)
4. [Teacher-Service (Port 9073)](#4-teacher-service-port-9073)
5. [Student-Service (Port 9074)](#5-student-service-port-9074)
6. [Parent-Service (Port 9075)](#6-parent-service-port-9075)
7. [Attendance-Service (Port 9076)](#7-attendance-service-port-9076)
8. [Exam-Service (Port 9077)](#8-exam-service-port-9077)
9. [Grades-Service (Port 9078)](#9-grades-service-port-9078)
10. [Fee-Service (Port 9079)](#10-fee-service-port-9079)
11. [Library-Service (Port 9080)](#11-library-service-port-9080)
12. [Assignment-Service (Port 9081)](#12-assignment-service-port-9081)
13. [Utils-Service (Port 9082)](#13-utils-service-port-9082)
14. [Transport-Service (Port 9083)](#14-transport-service-port-9083)
15. [Document-Service (Port 9084)](#15-document-service-port-9084)
16. [Notification-Service (Port 9085)](#16-notification-service-port-9085)

---

## 🔐 Authentication Overview

All services (except Auth-Service public endpoints) require JWT authentication.

### Headers Required:
```
Authorization: Bearer <JWT_TOKEN>
Content-Type: application/json
```

### User Roles:
- `SUPER_ADMIN` - System administrator
- `SCHOOL_ADMIN` - School administrator
- `TEACHER` - Teacher
- `STUDENT` - Student
- `PARENT` - Parent/Guardian

---


## 1. Auth-Service (Port 9070)

**Base URL:** `http://localhost:9070/api/v1`  
**Purpose:** Authentication and authorization management  
**Swagger UI:** http://localhost:9070/api/v1/swagger-ui.html

### Features:
- User registration
- User login
- Token refresh
- User logout
- Get current user profile

### Endpoints:

#### 1.1 Register User
**POST** `/auth/register`

**Description:** Create a new user account with role-based permissions

**Request Body:**
```json
{
  "email": "admin@greenwood.edu",
  "password": "password123",
  "confirmPassword": "password123",
  "firstName": "John",
  "lastName": "Anderson",
  "role": "ADMIN",
  "schoolId": "550e8400-e29b-41d4-a716-446655440001"
}
```

**Response (201 Created):**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "expiresIn": 900000,
  "user": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "email": "admin@greenwood.edu",
    "role": "ADMIN",
    "firstName": "John",
    "lastName": "Anderson",
    "avatarUrl": null,
    "schoolId": "550e8400-e29b-41d4-a716-446655440001",
    "permissions": ["dashboard:view", "students:view", "students:create"]
  }
}
```

**Validation Rules:**
- Email: Required, valid email format
- Password: Required, minimum 8 characters
- Confirm Password: Must match password
- First Name: Required, 2-100 characters
- Last Name: Required, 2-100 characters
- Role: Required (SUPER_ADMIN, SCHOOL_ADMIN, TEACHER, STUDENT, PARENT)
- School ID: Optional (assigned by admin)


#### 1.2 Login
**POST** `/auth/login`

**Description:** Authenticate user and return JWT tokens

**Request Body:**
```json
{
  "email": "admin@greenwood.edu",
  "password": "password123",
  "rememberMe": false
}
```

**Response (200 OK):**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "expiresIn": 900000,
  "user": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "email": "admin@greenwood.edu",
    "role": "ADMIN",
    "firstName": "John",
    "lastName": "Anderson",
    "avatarUrl": null,
    "schoolId": "550e8400-e29b-41d4-a716-446655440001",
    "permissions": ["dashboard:view", "students:view"]
  }
}
```

#### 1.3 Refresh Token
**POST** `/auth/refresh-token`

**Description:** Get a new access token using refresh token

**Request Body:**
```json
{
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

**Response (200 OK):**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "expiresIn": 900000,
  "user": { ... }
}
```

#### 1.4 Logout
**POST** `/auth/logout`

**Description:** Revoke refresh token and logout user

**Request Body:**
```json
{
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

**Response (200 OK):**
```json
"Logout successful"
```

#### 1.5 Get Current User
**GET** `/auth/me`

**Description:** Get authenticated user information

**Headers:**
```
Authorization: Bearer <JWT_TOKEN>
```

**Response (200 OK):**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "email": "admin@greenwood.edu",
  "role": "ADMIN",
  "firstName": "John",
  "lastName": "Anderson",
  "avatarUrl": null,
  "schoolId": "550e8400-e29b-41d4-a716-446655440001",
  "permissions": ["dashboard:view", "students:view"],
  "isActive": true,
  "emailVerified": false
}
```

---


## 2. User-Service (Port 9071)

**Base URL:** `http://localhost:9071/api/v1`  
**Purpose:** User profile management  
**Swagger UI:** http://localhost:9071/api/v1/swagger-ui.html

### Features:
- Create user profiles
- Get user by ID or email
- List all users with pagination
- Search users
- Update user profiles
- Delete user profiles

### Endpoints:

#### 2.1 Create User Profile
**POST** `/users`

**Description:** Create a new user profile

**Request Body:**
```json
{
  "email": "john.doe@greenwood.edu",
  "role": "TEACHER",
  "firstName": "John",
  "lastName": "Doe",
  "phone": "+1234567890",
  "dateOfBirth": "1990-01-15",
  "gender": "MALE",
  "address": "123 Main St",
  "city": "Springfield",
  "state": "IL",
  "pincode": "62701",
  "schoolId": "550e8400-e29b-41d4-a716-446655440001"
}
```

**Response (201 Created):**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "email": "john.doe@greenwood.edu",
  "role": "TEACHER",
  "firstName": "John",
  "lastName": "Doe",
  "fullName": "John Doe",
  "phone": "+1234567890",
  "dateOfBirth": "1990-01-15",
  "gender": "MALE",
  "address": "123 Main St",
  "city": "Springfield",
  "state": "IL",
  "pincode": "62701",
  "schoolId": "550e8400-e29b-41d4-a716-446655440001",
  "isActive": true,
  "createdAt": "2024-12-02T10:30:00Z",
  "updatedAt": "2024-12-02T10:30:00Z"
}
```

#### 2.2 Get User by ID
**GET** `/users/{id}`

**Parameters:**
- `id` (path): User UUID

**Response (200 OK):**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "email": "john.doe@greenwood.edu",
  "role": "TEACHER",
  "firstName": "John",
  "lastName": "Doe",
  "fullName": "John Doe",
  "phone": "+1234567890",
  "dateOfBirth": "1990-01-15",
  "gender": "MALE",
  "address": "123 Main St",
  "city": "Springfield",
  "state": "IL",
  "pincode": "62701",
  "schoolId": "550e8400-e29b-41d4-a716-446655440001",
  "isActive": true,
  "createdAt": "2024-12-02T10:30:00Z",
  "updatedAt": "2024-12-02T10:30:00Z"
}
```

#### 2.3 Get User by Email
**GET** `/users/email/{email}`

**Parameters:**
- `email` (path): User email address

**Response:** Same as Get User by ID

#### 2.4 List All Users
**GET** `/users`

**Query Parameters:**
- `page` (optional): Page number (default: 0)
- `size` (optional): Page size (default: 20)
- `sortBy` (optional): Sort field (default: createdAt)
- `sortDir` (optional): Sort direction ASC/DESC (default: DESC)

**Response (200 OK):**
```json
{
  "content": [
    {
      "id": "550e8400-e29b-41d4-a716-446655440000",
      "email": "john.doe@greenwood.edu",
      "fullName": "John Doe",
      "role": "TEACHER"
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 100,
  "totalPages": 5,
  "last": false
}
```

#### 2.5 Search Users
**GET** `/users/search`

**Query Parameters:**
- `query` (required): Search term (name or email)
- `page` (optional): Page number (default: 0)
- `size` (optional): Page size (default: 20)

**Response:** Same as List All Users

#### 2.6 Update User Profile
**PUT** `/users/{id}`

**Parameters:**
- `id` (path): User UUID

**Request Body:**
```json
{
  "firstName": "John",
  "lastName": "Doe",
  "phone": "+1234567890",
  "address": "456 New St",
  "city": "Springfield",
  "state": "IL",
  "pincode": "62701"
}
```

**Response (200 OK):** Updated user profile

#### 2.7 Delete User Profile
**DELETE** `/users/{id}`

**Parameters:**
- `id` (path): User UUID

**Response (204 No Content)**

---


## 3. School-Service (Port 9072)

**Base URL:** `http://localhost:9072/api/v1`  
**Purpose:** School management  
**Swagger UI:** http://localhost:9072/api/v1/swagger-ui.html

### Features:
- Create, read, update, delete schools
- School status management
- Assign admin to school
- School dashboard
- Filter schools by status, type, city
- Get school counts

### Key Endpoints:

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | `/schools` | Create school | SUPER_ADMIN |
| GET | `/schools/{id}` | Get school by ID | SUPER_ADMIN, SCHOOL_ADMIN |
| GET | `/schools` | List all schools | SUPER_ADMIN, SCHOOL_ADMIN |
| PUT | `/schools/{id}` | Update school | SUPER_ADMIN, SCHOOL_ADMIN |
| PATCH | `/schools/{id}/status` | Update status | SUPER_ADMIN |
| DELETE | `/schools/{id}` | Delete school | SUPER_ADMIN |
| POST | `/schools/{id}/assign-admin/{adminId}` | Assign admin | SUPER_ADMIN |
| GET | `/schools/{id}/dashboard` | Get dashboard | SUPER_ADMIN, SCHOOL_ADMIN |
| GET | `/schools/count/status/{status}` | Count by status | SUPER_ADMIN |
| GET | `/schools/count/type/{type}` | Count by type | SUPER_ADMIN |

### Sample Request - Create School:
```json
{
  "schoolName": "Springfield International",
  "schoolType": "CBSE",
  "email": "admin@springfield.edu",
  "phone": "+1234567890",
  "address": "123 School St",
  "city": "Springfield",
  "state": "IL",
  "pincode": "62701",
  "website": "https://springfield.edu",
  "establishedYear": 2000,
  "affiliationNumber": "AFF123456"
}
```

### Sample Response - School Details:
```json
{
  "success": true,
  "message": "School created successfully",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "schoolName": "Springfield International",
    "schoolType": "CBSE",
    "schoolCode": "SCH202400001",
    "status": "ACTIVE",
    "email": "admin@springfield.edu",
    "phone": "+1234567890",
    "address": "123 School St",
    "city": "Springfield",
    "state": "IL",
    "pincode": "62701",
    "website": "https://springfield.edu",
    "establishedYear": 2000,
    "affiliationNumber": "AFF123456",
    "createdAt": "2024-12-02T10:30:00Z"
  },
  "timestamp": 1705315800000
}
```

### School Types:
- CBSE
- ICSE
- STATE_BOARD
- IB
- IGCSE

### School Status:
- ACTIVE
- INACTIVE
- SUSPENDED
- PENDING

---


## 4. Teacher-Service (Port 9073)

**Base URL:** `http://localhost:9073/api/v1`  
**Purpose:** Teacher management  
**Swagger UI:** http://localhost:9073/api/v1/swagger-ui.html

### Features:
- Create, read, update, delete teachers
- Assign teachers to subjects/classes
- Get teachers by school, subject, class
- Teacher qualifications management
- Teacher attendance tracking

### Key Endpoints:

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | `/teachers` | Create teacher | SUPER_ADMIN, SCHOOL_ADMIN |
| GET | `/teachers/{id}` | Get teacher by ID | All authenticated |
| GET | `/teachers` | List teachers | All authenticated |
| PUT | `/teachers/{id}` | Update teacher | SUPER_ADMIN, SCHOOL_ADMIN |
| DELETE | `/teachers/{id}` | Delete teacher | SUPER_ADMIN, SCHOOL_ADMIN |
| GET | `/teachers/school/{schoolId}` | Get by school | All authenticated |
| GET | `/teachers/subject/{subjectId}` | Get by subject | All authenticated |
| POST | `/teachers/{id}/assign-subject` | Assign subject | SCHOOL_ADMIN |
| POST | `/teachers/{id}/assign-class` | Assign class | SCHOOL_ADMIN |

### Sample Request - Create Teacher:
```json
{
  "userId": "550e8400-e29b-41d4-a716-446655440001",
  "employeeId": "EMP2024001",
  "schoolId": "550e8400-e29b-41d4-a716-446655440002",
  "department": "Science",
  "designation": "Senior Teacher",
  "qualification": "M.Sc. Physics",
  "experience": 10,
  "joiningDate": "2024-01-15",
  "salary": 50000,
  "subjects": ["Physics", "Mathematics"]
}
```

### Sample Response:
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "userId": "550e8400-e29b-41d4-a716-446655440001",
  "employeeId": "EMP2024001",
  "fullName": "John Doe",
  "email": "john.doe@school.edu",
  "schoolId": "550e8400-e29b-41d4-a716-446655440002",
  "department": "Science",
  "designation": "Senior Teacher",
  "qualification": "M.Sc. Physics",
  "experience": 10,
  "joiningDate": "2024-01-15",
  "subjects": ["Physics", "Mathematics"],
  "isActive": true,
  "createdAt": "2024-12-02T10:30:00Z"
}
```

---


## 5. Student-Service (Port 9074)

**Base URL:** `http://localhost:9074/api/v1`  
**Purpose:** Student management  
**Swagger UI:** http://localhost:9074/api/v1/swagger-ui.html

### Features:
- Create, read, update, delete students
- Student enrollment management
- Get students by class, section, guardian
- Student search
- Student count by school/class

### Key Endpoints:

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | `/students/create` | Create student | SUPER_ADMIN, SCHOOL_ADMIN |
| PUT | `/students/{id}/update` | Update student | SUPER_ADMIN, SCHOOL_ADMIN |
| GET | `/students/{id}` | Get by ID | Role-based |
| GET | `/students/enrollment/{number}` | Get by enrollment | All authenticated |
| GET | `/students/user/{userId}` | Get by user ID | All authenticated |
| GET | `/students/list` | List students | All authenticated |
| GET | `/students/guardian/{guardianId}` | Get by guardian | PARENT, ADMIN |
| GET | `/students/search` | Search students | All authenticated |
| DELETE | `/students/{id}` | Delete student | SUPER_ADMIN, SCHOOL_ADMIN |
| GET | `/students/count/school/{schoolId}` | Count by school | ADMIN |
| GET | `/students/count/class/{classId}` | Count by class | ADMIN, TEACHER |

### Sample Request - Create Student:
```json
{
  "userId": "550e8400-e29b-41d4-a716-446655440001",
  "enrollmentNumber": "STU2024001",
  "classId": "550e8400-e29b-41d4-a716-446655440002",
  "sectionId": "550e8400-e29b-41d4-a716-446655440003",
  "schoolId": "550e8400-e29b-41d4-a716-446655440004",
  "guardianId": "550e8400-e29b-41d4-a716-446655440005",
  "rollNumber": "001",
  "admissionDate": "2024-04-01",
  "academicYear": "2024-2025"
}
```

### Sample Response:
```json
{
  "success": true,
  "message": "Student created successfully",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "userId": "550e8400-e29b-41d4-a716-446655440001",
    "enrollmentNumber": "STU2024001",
    "classId": "550e8400-e29b-41d4-a716-446655440002",
    "sectionId": "550e8400-e29b-41d4-a716-446655440003",
    "schoolId": "550e8400-e29b-41d4-a716-446655440004",
    "rollNumber": "001",
    "guardianId": "550e8400-e29b-41d4-a716-446655440005",
    "admissionDate": "2024-04-01",
    "academicYear": "2024-2025",
    "fullName": "John Doe",
    "email": "john.doe@student.greenwood.edu",
    "isActive": true,
    "createdAt": "2024-12-02T10:30:00Z"
  },
  "timestamp": 1705315800000
}
```

---


## 6. Parent-Service (Port 9075)

**Base URL:** `http://localhost:9075/api/v1`  
**Purpose:** Parent/Guardian management  
**Swagger UI:** http://localhost:9075/api/v1/swagger-ui.html

### Features:
- Create, read, update, delete parents
- Link parents to students
- Get parent's children
- Parent communication management

### Key Endpoints:

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/parents` | Create parent |
| GET | `/api/v1/parents/{id}` | Get parent by ID |
| GET | `/api/v1/parents` | List parents |
| PUT | `/api/v1/parents/{id}` | Update parent |
| DELETE | `/api/v1/parents/{id}` | Delete parent |
| POST | `/api/v1/parents/{id}/link-student/{studentId}` | Link student |
| GET | `/api/v1/parents/{id}/children` | Get children |

### Sample Request:
```json
{
  "userId": "550e8400-e29b-41d4-a716-446655440001",
  "schoolId": "550e8400-e29b-41d4-a716-446655440002",
  "occupation": "Engineer",
  "annualIncome": 1000000,
  "emergencyContact": "+1234567890",
  "relationship": "FATHER"
}
```

---

## 7. Attendance-Service (Port 9076)

**Base URL:** `http://localhost:9076/api/v1`  
**Purpose:** Attendance tracking and management  
**Swagger UI:** http://localhost:9076/api/v1/swagger-ui.html

### Features:
- Mark student attendance
- Mark teacher attendance
- Get attendance by date, class, student
- Attendance reports
- Attendance statistics

### Key Endpoints:

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/attendance/student` | Mark student attendance |
| POST | `/api/v1/attendance/teacher` | Mark teacher attendance |
| GET | `/api/v1/attendance/student/{studentId}` | Get student attendance |
| GET | `/api/v1/attendance/class/{classId}` | Get class attendance |
| GET | `/api/v1/attendance/date/{date}` | Get by date |
| GET | `/api/v1/attendance/report` | Generate report |
| GET | `/api/v1/attendance/statistics` | Get statistics |

### Sample Request - Mark Attendance:
```json
{
  "studentId": "550e8400-e29b-41d4-a716-446655440001",
  "classId": "550e8400-e29b-41d4-a716-446655440002",
  "date": "2024-12-02",
  "status": "PRESENT",
  "remarks": "On time"
}
```

### Attendance Status:
- PRESENT
- ABSENT
- LATE
- HALF_DAY
- SICK_LEAVE
- AUTHORIZED_LEAVE

---

## 8. Exam-Service (Port 9077)

**Base URL:** `http://localhost:9077/api/v1`  
**Purpose:** Exam and assessment management  
**Swagger UI:** http://localhost:9077/api/v1/swagger-ui.html

### Features:
- Create and manage exams
- Schedule exams
- Exam timetable
- Exam results
- Exam analytics

### Key Endpoints:

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/exams` | Create exam |
| GET | `/api/v1/exams/{id}` | Get exam by ID |
| GET | `/api/v1/exams` | List exams |
| PUT | `/api/v1/exams/{id}` | Update exam |
| DELETE | `/api/v1/exams/{id}` | Delete exam |
| POST | `/api/v1/exams/{id}/schedule` | Schedule exam |
| GET | `/api/v1/exams/timetable/{classId}` | Get timetable |
| POST | `/api/v1/exams/{id}/results` | Submit results |

### Sample Request - Create Exam:
```json
{
  "examName": "Mid-Term Exam",
  "examType": "MIDTERM",
  "classId": "550e8400-e29b-41d4-a716-446655440001",
  "subjectId": "550e8400-e29b-41d4-a716-446655440002",
  "totalMarks": 100,
  "passingMarks": 40,
  "examDate": "2024-12-15",
  "duration": 180,
  "academicYear": "2024-2025"
}
```

### Exam Types:
- UNIT_TEST
- MIDTERM
- FINAL
- PRACTICAL
- ASSIGNMENT
- PROJECT

---


## 9. Grades-Service (Port 9078)

**Base URL:** `http://localhost:9078/api/v1`  
**Purpose:** Grade and marks management  
**Swagger UI:** http://localhost:9078/api/v1/swagger-ui.html

### Features:
- Record student grades
- Calculate GPA/CGPA
- Generate report cards
- Grade analytics
- Performance tracking

### Key Endpoints:

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/grades` | Create grade entry |
| GET | `/api/v1/grades/{id}` | Get grade by ID |
| GET | `/api/v1/grades/student/{studentId}` | Get student grades |
| GET | `/api/v1/grades/exam/{examId}` | Get exam grades |
| PUT | `/api/v1/grades/{id}` | Update grade |
| DELETE | `/api/v1/grades/{id}` | Delete grade |
| GET | `/api/v1/grades/report-card/{studentId}` | Generate report card |
| GET | `/api/v1/grades/analytics/{classId}` | Get class analytics |

### Sample Request - Create Grade:
```json
{
  "studentId": "550e8400-e29b-41d4-a716-446655440001",
  "examId": "550e8400-e29b-41d4-a716-446655440002",
  "subjectId": "550e8400-e29b-41d4-a716-446655440003",
  "marksObtained": 85,
  "totalMarks": 100,
  "grade": "A",
  "remarks": "Excellent performance"
}
```

### Grading Scale:
- A+: 90-100
- A: 80-89
- B+: 70-79
- B: 60-69
- C: 50-59
- D: 40-49
- F: Below 40

---

## 10. Fee-Service (Port 9079)

**Base URL:** `http://localhost:9079/api/v1`  
**Purpose:** Fee management and payment tracking  
**Swagger UI:** http://localhost:9079/api/v1/swagger-ui.html

### Features:
- Fee structure management
- Fee collection
- Payment tracking
- Fee receipts
- Fee reports
- Pending fee alerts

### Key Endpoints:

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/fees/structure` | Create fee structure |
| GET | `/api/v1/fees/structure/{id}` | Get fee structure |
| POST | `/api/v1/fees/payment` | Record payment |
| GET | `/api/v1/fees/student/{studentId}` | Get student fees |
| GET | `/api/v1/fees/pending/{studentId}` | Get pending fees |
| GET | `/api/v1/fees/receipt/{paymentId}` | Get receipt |
| GET | `/api/v1/fees/report` | Generate report |
| POST | `/api/v1/fees/reminder/{studentId}` | Send reminder |

### Sample Request - Fee Structure:
```json
{
  "classId": "550e8400-e29b-41d4-a716-446655440001",
  "academicYear": "2024-2025",
  "tuitionFee": 50000,
  "admissionFee": 10000,
  "examFee": 5000,
  "libraryFee": 2000,
  "sportsFee": 3000,
  "totalFee": 70000,
  "dueDate": "2024-04-30"
}
```

### Sample Request - Payment:
```json
{
  "studentId": "550e8400-e29b-41d4-a716-446655440001",
  "amount": 70000,
  "paymentMethod": "ONLINE",
  "transactionId": "TXN123456789",
  "paymentDate": "2024-04-15",
  "remarks": "Full payment"
}
```

### Payment Methods:
- CASH
- ONLINE
- CHEQUE
- CARD
- UPI

---


## 11. Library-Service (Port 9080)

**Base URL:** `http://localhost:9080/api/v1`  
**Purpose:** Library management system  
**Swagger UI:** http://localhost:9080/api/v1/swagger-ui.html

### Features:
- Book catalog management
- Book issue/return
- Member management
- Fine calculation
- Library reports

### Key Endpoints:

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/library/books` | Add book |
| GET | `/api/v1/library/books/{id}` | Get book details |
| GET | `/api/v1/library/books` | List books |
| POST | `/api/v1/library/issue` | Issue book |
| POST | `/api/v1/library/return` | Return book |
| GET | `/api/v1/library/issued/{studentId}` | Get issued books |
| GET | `/api/v1/library/overdue` | Get overdue books |
| POST | `/api/v1/library/fine/{issueId}` | Calculate fine |

### Sample Request - Add Book:
```json
{
  "isbn": "978-3-16-148410-0",
  "title": "Introduction to Physics",
  "author": "John Smith",
  "publisher": "Academic Press",
  "category": "Science",
  "quantity": 10,
  "availableQuantity": 10,
  "price": 500,
  "publicationYear": 2023
}
```

### Sample Request - Issue Book:
```json
{
  "bookId": "550e8400-e29b-41d4-a716-446655440001",
  "studentId": "550e8400-e29b-41d4-a716-446655440002",
  "issueDate": "2024-12-02",
  "dueDate": "2024-12-16"
}
```

---

## 12. Assignment-Service (Port 9081)

**Base URL:** `http://localhost:9081/api/v1`  
**Purpose:** Assignment and homework management  
**Swagger UI:** http://localhost:9081/api/v1/swagger-ui.html

### Features:
- Create and manage assignments
- Submit assignments
- Grade assignments
- Assignment notifications
- Assignment analytics

### Key Endpoints:

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/assignments` | Create assignment |
| GET | `/api/v1/assignments/{id}` | Get assignment |
| GET | `/api/v1/assignments/class/{classId}` | Get class assignments |
| POST | `/api/v1/assignments/{id}/submit` | Submit assignment |
| GET | `/api/v1/assignments/student/{studentId}` | Get student assignments |
| POST | `/api/v1/assignments/{id}/grade` | Grade assignment |
| GET | `/api/v1/assignments/pending/{studentId}` | Get pending assignments |

### Sample Request - Create Assignment:
```json
{
  "title": "Physics Chapter 5 Problems",
  "description": "Solve problems 1-10 from chapter 5",
  "classId": "550e8400-e29b-41d4-a716-446655440001",
  "subjectId": "550e8400-e29b-41d4-a716-446655440002",
  "teacherId": "550e8400-e29b-41d4-a716-446655440003",
  "assignedDate": "2024-12-02",
  "dueDate": "2024-12-09",
  "totalMarks": 50,
  "attachments": ["problem_set.pdf"]
}
```

### Sample Request - Submit Assignment:
```json
{
  "assignmentId": "550e8400-e29b-41d4-a716-446655440001",
  "studentId": "550e8400-e29b-41d4-a716-446655440002",
  "submissionDate": "2024-12-08",
  "attachments": ["solution.pdf"],
  "comments": "Completed all problems"
}
```

---


## 13. Utils-Service (Port 9082)

**Base URL:** `http://localhost:9082`  
**Purpose:** Utility functions and common services  
**Swagger UI:** http://localhost:9082/swagger-ui.html

### Features:
- Timetable management
- Notice board
- Document management
- Calendar events
- Announcements

### Key Endpoints:

#### Timetable Management:
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/utils/timetable` | Create timetable |
| GET | `/api/v1/utils/timetable/{id}` | Get timetable |
| GET | `/api/v1/utils/timetable/class/{classId}` | Get class timetable |
| PUT | `/api/v1/utils/timetable/{id}` | Update timetable |
| DELETE | `/api/v1/utils/timetable/{id}` | Delete timetable |

#### Notice Board:
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/utils/notice` | Create notice |
| GET | `/api/v1/utils/notice/{id}` | Get notice |
| GET | `/api/v1/utils/notice` | List notices |
| PUT | `/api/v1/utils/notice/{id}` | Update notice |
| DELETE | `/api/v1/utils/notice/{id}` | Delete notice |

#### Document Management:
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/utils/documents` | Upload document |
| GET | `/api/v1/utils/documents/{id}` | Get document |
| GET | `/api/v1/utils/documents` | List documents |
| DELETE | `/api/v1/utils/documents/{id}` | Delete document |

### Sample Request - Create Timetable:
```json
{
  "classId": "550e8400-e29b-41d4-a716-446655440001",
  "day": "MONDAY",
  "periods": [
    {
      "periodNumber": 1,
      "subjectId": "550e8400-e29b-41d4-a716-446655440002",
      "teacherId": "550e8400-e29b-41d4-a716-446655440003",
      "startTime": "09:00",
      "endTime": "09:45"
    }
  ]
}
```

### Sample Request - Create Notice:
```json
{
  "title": "Holiday Announcement",
  "content": "School will remain closed on Friday",
  "category": "ANNOUNCEMENT",
  "priority": "HIGH",
  "targetAudience": "ALL",
  "publishDate": "2024-12-02",
  "expiryDate": "2024-12-06"
}
```

---

## 14. Transport-Service (Port 9083)

**Base URL:** `http://localhost:9083/api/v1`  
**Purpose:** Transport and bus management  
**Swagger UI:** http://localhost:9083/api/v1/swagger-ui.html

### Features:
- Bus route management
- Student transport allocation
- Driver management
- GPS tracking
- Transport fee management

### Key Endpoints:

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/transport/routes` | Create route |
| GET | `/api/v1/transport/routes/{id}` | Get route |
| GET | `/api/v1/transport/routes` | List routes |
| POST | `/api/v1/transport/buses` | Add bus |
| GET | `/api/v1/transport/buses/{id}` | Get bus details |
| POST | `/api/v1/transport/assign` | Assign student to bus |
| GET | `/api/v1/transport/student/{studentId}` | Get student transport |
| POST | `/api/v1/transport/drivers` | Add driver |
| GET | `/api/v1/transport/tracking/{busId}` | Track bus |

### Sample Request - Create Route:
```json
{
  "routeName": "Route A",
  "routeNumber": "R001",
  "startPoint": "Main Gate",
  "endPoint": "School",
  "stops": [
    {
      "stopName": "Stop 1",
      "stopTime": "07:00",
      "latitude": 28.6139,
      "longitude": 77.2090
    }
  ],
  "distance": 15.5,
  "estimatedTime": 45
}
```

### Sample Request - Add Bus:
```json
{
  "busNumber": "DL-01-AB-1234",
  "capacity": 50,
  "routeId": "550e8400-e29b-41d4-a716-446655440001",
  "driverId": "550e8400-e29b-41d4-a716-446655440002",
  "gpsDeviceId": "GPS123456",
  "insuranceExpiry": "2025-12-31",
  "fitnessExpiry": "2025-06-30"
}
```

---


## 15. Document-Service (Port 9084)

**Base URL:** `http://localhost:9084/api/v1`  
**Purpose:** Document storage and management  
**Swagger UI:** http://localhost:9084/api/v1/swagger-ui.html

### Features:
- Document upload/download
- Document categorization
- Access control
- Document versioning
- Document search

### Key Endpoints:

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/documents/upload` | Upload document |
| GET | `/api/v1/documents/{id}` | Get document |
| GET | `/api/v1/documents/{id}/download` | Download document |
| GET | `/api/v1/documents` | List documents |
| PUT | `/api/v1/documents/{id}` | Update metadata |
| DELETE | `/api/v1/documents/{id}` | Delete document |
| GET | `/api/v1/documents/search` | Search documents |
| GET | `/api/v1/documents/category/{category}` | Get by category |

### Sample Request - Upload Document:
```json
{
  "file": "<multipart-file>",
  "title": "Student Handbook 2024",
  "description": "Complete student handbook",
  "category": "HANDBOOK",
  "schoolId": "550e8400-e29b-41d4-a716-446655440001",
  "accessLevel": "PUBLIC",
  "tags": ["handbook", "2024", "students"]
}
```

### Document Categories:
- HANDBOOK
- POLICY
- CERTIFICATE
- REPORT
- ASSIGNMENT
- EXAM_PAPER
- CIRCULAR
- OTHER

### Access Levels:
- PUBLIC
- SCHOOL
- CLASS
- PRIVATE

---

## 16. Notification-Service (Port 9085)

**Base URL:** `http://localhost:9085`  
**Purpose:** Notification and messaging system  
**Swagger UI:** http://localhost:9085/swagger-ui.html

### Features:
- Send notifications
- Email notifications
- SMS notifications
- Push notifications
- Notification templates
- Notification history

### Key Endpoints:

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/notifications/send` | Send notification |
| GET | `/api/v1/notifications/{id}` | Get notification |
| GET | `/api/v1/notifications/user/{userId}` | Get user notifications |
| PUT | `/api/v1/notifications/{id}/read` | Mark as read |
| DELETE | `/api/v1/notifications/{id}` | Delete notification |
| POST | `/api/v1/notifications/bulk` | Send bulk notifications |
| GET | `/api/v1/notifications/unread/{userId}` | Get unread count |

### Sample Request - Send Notification:
```json
{
  "recipientId": "550e8400-e29b-41d4-a716-446655440001",
  "recipientType": "STUDENT",
  "title": "Assignment Due",
  "message": "Your Physics assignment is due tomorrow",
  "type": "ASSIGNMENT",
  "priority": "HIGH",
  "channels": ["EMAIL", "PUSH"],
  "data": {
    "assignmentId": "550e8400-e29b-41d4-a716-446655440002"
  }
}
```

### Notification Types:
- ASSIGNMENT
- EXAM
- FEE
- ATTENDANCE
- ANNOUNCEMENT
- ALERT
- REMINDER

### Notification Channels:
- EMAIL
- SMS
- PUSH
- IN_APP

---


## 📊 Common Response Formats

### Success Response Format:
```json
{
  "success": true,
  "message": "Operation successful",
  "data": { ... },
  "timestamp": 1705315800000
}
```

### Error Response Format:
```json
{
  "success": false,
  "message": "Error message",
  "error": "Detailed error description",
  "timestamp": 1705315800000,
  "path": "/api/v1/endpoint"
}
```

### Paginated Response Format:
```json
{
  "success": true,
  "message": "Data retrieved successfully",
  "data": {
    "content": [ ... ],
    "page": 0,
    "size": 20,
    "totalElements": 100,
    "totalPages": 5,
    "last": false,
    "first": true
  },
  "timestamp": 1705315800000
}
```

---

## 🔒 Security & Authentication

### JWT Token Structure:
```json
{
  "sub": "user@example.com",
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "role": "ADMIN",
  "schoolId": "550e8400-e29b-41d4-a716-446655440001",
  "iat": 1705315800,
  "exp": 1705402200
}
```

### Authorization Header:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

### Token Expiration:
- Access Token: 15 minutes (900000 ms)
- Refresh Token: 7 days (604800000 ms)

---

## 🌐 HTTP Status Codes

| Code | Description | Usage |
|------|-------------|-------|
| 200 | OK | Successful GET, PUT, PATCH |
| 201 | Created | Successful POST |
| 204 | No Content | Successful DELETE |
| 400 | Bad Request | Invalid input |
| 401 | Unauthorized | Missing/invalid token |
| 403 | Forbidden | Insufficient permissions |
| 404 | Not Found | Resource not found |
| 409 | Conflict | Duplicate resource |
| 500 | Internal Server Error | Server error |

---

## 📝 Common Query Parameters

### Pagination:
- `page`: Page number (0-based, default: 0)
- `size`: Page size (default: 20, max: 100)
- `sortBy`: Sort field (default: createdAt)
- `sortDir`: Sort direction (ASC/DESC, default: DESC)

### Filtering:
- `status`: Filter by status
- `type`: Filter by type
- `schoolId`: Filter by school
- `classId`: Filter by class
- `search`: Search query

### Date Range:
- `startDate`: Start date (ISO 8601 format)
- `endDate`: End date (ISO 8601 format)

---

## 🔄 Inter-Service Communication

### Service Dependencies:

```
Auth-Service → User-Service
User-Service → Auth-Service
School-Service → User-Service, Auth-Service
Teacher-Service → User-Service, School-Service
Student-Service → User-Service, School-Service
Parent-Service → Student-Service, User-Service
Attendance-Service → Student-Service, Teacher-Service, School-Service
Exam-Service → Student-Service, Teacher-Service, School-Service
Grades-Service → Student-Service, Exam-Service, Teacher-Service
Fee-Service → Student-Service, School-Service, Notification-Service
Library-Service → Student-Service, School-Service, Notification-Service
Assignment-Service → Student-Service, Teacher-Service, Notification-Service
Transport-Service → Student-Service, School-Service, Notification-Service
Document-Service → User-Service, School-Service, Notification-Service
Notification-Service → User-Service, School-Service
Utils-Service → Multiple services
```

---


## 🧪 Testing Guide

### Using Postman:

1. **Import Collection:**
   - Import `Backend/POSTMAN-COLLECTION.json`

2. **Set Environment Variables:**
   ```
   BASE_URL: http://localhost
   AUTH_PORT: 9070
   USER_PORT: 9071
   SCHOOL_PORT: 9072
   ...
   JWT_TOKEN: <your-token>
   ```

3. **Authentication Flow:**
   ```
   1. POST {{BASE_URL}}:{{AUTH_PORT}}/api/v1/auth/register
   2. POST {{BASE_URL}}:{{AUTH_PORT}}/api/v1/auth/login
   3. Copy accessToken
   4. Set JWT_TOKEN variable
   5. Use in other requests
   ```

### Using cURL:

#### Register:
```bash
curl -X POST http://localhost:9070/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@test.com",
    "password": "admin123",
    "confirmPassword": "admin123",
    "firstName": "Admin",
    "lastName": "User",
    "role": "SCHOOL_ADMIN"
  }'
```

#### Login:
```bash
curl -X POST http://localhost:9070/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@test.com",
    "password": "admin123"
  }'
```

#### Authenticated Request:
```bash
curl -X GET http://localhost:9071/api/v1/users \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

---

## 📚 Data Models

### User Profile:
```json
{
  "id": "UUID",
  "email": "string",
  "role": "enum",
  "firstName": "string",
  "lastName": "string",
  "fullName": "string",
  "phone": "string",
  "dateOfBirth": "date",
  "gender": "enum",
  "address": "string",
  "city": "string",
  "state": "string",
  "pincode": "string",
  "schoolId": "UUID",
  "isActive": "boolean",
  "createdAt": "timestamp",
  "updatedAt": "timestamp"
}
```

### School:
```json
{
  "id": "UUID",
  "schoolName": "string",
  "schoolType": "enum",
  "schoolCode": "string",
  "status": "enum",
  "email": "string",
  "phone": "string",
  "address": "string",
  "city": "string",
  "state": "string",
  "pincode": "string",
  "website": "string",
  "establishedYear": "integer",
  "affiliationNumber": "string",
  "createdAt": "timestamp",
  "updatedAt": "timestamp"
}
```

### Student:
```json
{
  "id": "UUID",
  "userId": "UUID",
  "enrollmentNumber": "string",
  "classId": "UUID",
  "sectionId": "UUID",
  "schoolId": "UUID",
  "rollNumber": "string",
  "guardianId": "UUID",
  "admissionDate": "date",
  "academicYear": "string",
  "fullName": "string",
  "email": "string",
  "isActive": "boolean",
  "createdAt": "timestamp",
  "updatedAt": "timestamp"
}
```

### Teacher:
```json
{
  "id": "UUID",
  "userId": "UUID",
  "employeeId": "string",
  "schoolId": "UUID",
  "department": "string",
  "designation": "string",
  "qualification": "string",
  "experience": "integer",
  "joiningDate": "date",
  "subjects": "array",
  "isActive": "boolean",
  "createdAt": "timestamp",
  "updatedAt": "timestamp"
}
```

---

## 🎯 Best Practices

### API Usage:
1. Always include JWT token in Authorization header
2. Use pagination for list endpoints
3. Handle errors gracefully
4. Implement retry logic for failed requests
5. Cache frequently accessed data
6. Use appropriate HTTP methods
7. Validate input before sending requests

### Security:
1. Never expose JWT tokens in logs
2. Refresh tokens before expiration
3. Use HTTPS in production
4. Implement rate limiting
5. Validate all user inputs
6. Use strong passwords
7. Enable CORS properly

### Performance:
1. Use pagination for large datasets
2. Implement caching strategies
3. Minimize API calls
4. Use bulk operations when possible
5. Optimize database queries
6. Monitor API response times
7. Use CDN for static assets

---

## 🐛 Common Issues & Solutions

### Issue 1: 401 Unauthorized
**Cause:** Missing or expired JWT token  
**Solution:** Login again and get new token

### Issue 2: 403 Forbidden
**Cause:** Insufficient permissions  
**Solution:** Check user role and permissions

### Issue 3: 404 Not Found
**Cause:** Invalid endpoint or resource ID  
**Solution:** Verify endpoint URL and resource ID

### Issue 4: 409 Conflict
**Cause:** Duplicate resource (email, enrollment number)  
**Solution:** Use unique values

### Issue 5: 500 Internal Server Error
**Cause:** Server-side error  
**Solution:** Check server logs, contact support

---

## 📞 Support & Resources

### Documentation:
- Swagger UI: Available on each service
- Postman Collection: `Backend/POSTMAN-COLLECTION.json`
- API Guide: This document

### Quick Links:
- Auth Service: http://localhost:9070/api/v1/swagger-ui.html
- User Service: http://localhost:9071/api/v1/swagger-ui.html
- School Service: http://localhost:9072/api/v1/swagger-ui.html

### Health Checks:
```bash
# Check all services
./Backend/check-all-services.bat

# Check individual service
curl http://localhost:9070/api/v1/actuator/health
```

---

## 📝 Changelog

### Version 1.0.0 (December 2, 2024)
- Initial API documentation
- All 16 services documented
- Complete endpoint specifications
- Request/response examples
- Authentication guide
- Testing guide

---

**Document Status:** ✅ COMPLETE  
**Last Updated:** December 2, 2024  
**Total Endpoints:** 150+  
**Total Services:** 16  
**Maintained By:** MergeERP Team
