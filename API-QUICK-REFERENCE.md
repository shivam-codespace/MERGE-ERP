# 🚀 API QUICK REFERENCE GUIDE

## Service Ports & URLs

| Service | Port | Base URL | Swagger UI |
|---------|------|----------|------------|
| Auth | 9070 | http://localhost:9070/api/v1 | [Link](http://localhost:9070/api/v1/swagger-ui.html) |
| User | 9071 | http://localhost:9071/api/v1 | [Link](http://localhost:9071/api/v1/swagger-ui.html) |
| School | 9072 | http://localhost:9072/api/v1 | [Link](http://localhost:9072/api/v1/swagger-ui.html) |
| Teacher | 9073 | http://localhost:9073/api/v1 | [Link](http://localhost:9073/api/v1/swagger-ui.html) |
| Student | 9074 | http://localhost:9074/api/v1 | [Link](http://localhost:9074/api/v1/swagger-ui.html) |
| Parent | 9075 | http://localhost:9075/api/v1 | [Link](http://localhost:9075/api/v1/swagger-ui.html) |
| Attendance | 9076 | http://localhost:9076/api/v1 | [Link](http://localhost:9076/api/v1/swagger-ui.html) |
| Exam | 9077 | http://localhost:9077/api/v1 | [Link](http://localhost:9077/api/v1/swagger-ui.html) |
| Grades | 9078 | http://localhost:9078/api/v1 | [Link](http://localhost:9078/api/v1/swagger-ui.html) |
| Fee | 9079 | http://localhost:9079/api/v1 | [Link](http://localhost:9079/api/v1/swagger-ui.html) |
| Library | 9080 | http://localhost:9080/api/v1 | [Link](http://localhost:9080/api/v1/swagger-ui.html) |
| Assignment | 9081 | http://localhost:9081/api/v1 | [Link](http://localhost:9081/api/v1/swagger-ui.html) |
| Utils | 9082 | http://localhost:9082 | [Link](http://localhost:9082/swagger-ui.html) |
| Transport | 9083 | http://localhost:9083/api/v1 | [Link](http://localhost:9083/api/v1/swagger-ui.html) |
| Document | 9084 | http://localhost:9084/api/v1 | [Link](http://localhost:9084/api/v1/swagger-ui.html) |
| Notification | 9085 | http://localhost:9085 | [Link](http://localhost:9085/swagger-ui.html) |

---

## 🔐 Authentication Endpoints

```bash
# Register
POST /auth/register
Body: { email, password, confirmPassword, firstName, lastName, role, schoolId }

# Login
POST /auth/login
Body: { email, password, rememberMe }

# Refresh Token
POST /auth/refresh-token
Body: { refreshToken }

# Logout
POST /auth/logout
Body: { refreshToken }

# Get Current User
GET /auth/me
Header: Authorization: Bearer <token>
```

---

## 👤 User Management

```bash
# Create User
POST /users
Body: { email, role, firstName, lastName, phone, dateOfBirth, gender, address, city, state, pincode, schoolId }

# Get User
GET /users/{id}
GET /users/email/{email}

# List Users
GET /users?page=0&size=20&sortBy=createdAt&sortDir=DESC

# Search Users
GET /users/search?query=john&page=0&size=20

# Update User
PUT /users/{id}
Body: { firstName, lastName, phone, address, city, state, pincode }

# Delete User
DELETE /users/{id}
```

---

## 🏫 School Management

```bash
# Create School (SUPER_ADMIN only)
POST /schools
Body: { schoolName, schoolType, email, phone, address, city, state, pincode, website, establishedYear, affiliationNumber }

# Get School
GET /schools/{id}

# List Schools
GET /schools?page=0&size=20&status=ACTIVE&schoolType=CBSE&city=Noida&search=Springfield

# Update School
PUT /schools/{id}

# Update Status (SUPER_ADMIN only)
PATCH /schools/{id}/status
Body: { status }

# Delete School (SUPER_ADMIN only)
DELETE /schools/{id}

# Assign Admin (SUPER_ADMIN only)
POST /schools/{id}/assign-admin/{adminId}

# Get Dashboard
GET /schools/{id}/dashboard
```

---

## 👨‍🎓 Student Management

```bash
# Create Student
POST /students/create
Body: { userId, enrollmentNumber, classId, sectionId, schoolId, guardianId, rollNumber, admissionDate, academicYear }

# Get Student
GET /students/{id}
GET /students/enrollment/{enrollmentNumber}
GET /students/user/{userId}

# List Students
GET /students/list?page=0&size=20&schoolId={id}&classId={id}&sectionId={id}

# Get by Guardian
GET /students/guardian/{guardianId}?page=0&size=20

# Search Students
GET /students/search?query=STU2024&page=0&size=20

# Update Student
PUT /students/{id}/update

# Delete Student
DELETE /students/{id}

# Get Counts
GET /students/count/school/{schoolId}
GET /students/count/class/{classId}
```

---

## 👨‍🏫 Teacher Management

```bash
# Create Teacher
POST /teachers
Body: { userId, employeeId, schoolId, department, designation, qualification, experience, joiningDate, salary, subjects }

# Get Teacher
GET /teachers/{id}

# List Teachers
GET /teachers?page=0&size=20

# Get by School
GET /teachers/school/{schoolId}

# Get by Subject
GET /teachers/subject/{subjectId}

# Update Teacher
PUT /teachers/{id}

# Delete Teacher
DELETE /teachers/{id}

# Assign Subject
POST /teachers/{id}/assign-subject

# Assign Class
POST /teachers/{id}/assign-class
```

---

## 📊 Attendance Management

```bash
# Mark Student Attendance
POST /api/v1/attendance/student
Body: { studentId, classId, date, status, remarks }

# Mark Teacher Attendance
POST /api/v1/attendance/teacher
Body: { teacherId, date, status, remarks }

# Get Student Attendance
GET /api/v1/attendance/student/{studentId}?startDate=2024-12-01&endDate=2024-12-31

# Get Class Attendance
GET /api/v1/attendance/class/{classId}?date=2024-12-02

# Get by Date
GET /api/v1/attendance/date/{date}

# Generate Report
GET /api/v1/attendance/report?classId={id}&startDate=2024-12-01&endDate=2024-12-31

# Get Statistics
GET /api/v1/attendance/statistics?schoolId={id}&month=12&year=2024
```

---

## 📝 Exam Management

```bash
# Create Exam
POST /api/v1/exams
Body: { examName, examType, classId, subjectId, totalMarks, passingMarks, examDate, duration, academicYear }

# Get Exam
GET /api/v1/exams/{id}

# List Exams
GET /api/v1/exams?page=0&size=20&classId={id}&examType=MIDTERM

# Update Exam
PUT /api/v1/exams/{id}

# Delete Exam
DELETE /api/v1/exams/{id}

# Schedule Exam
POST /api/v1/exams/{id}/schedule

# Get Timetable
GET /api/v1/exams/timetable/{classId}

# Submit Results
POST /api/v1/exams/{id}/results
```

---

## 🎓 Grades Management

```bash
# Create Grade
POST /api/v1/grades
Body: { studentId, examId, subjectId, marksObtained, totalMarks, grade, remarks }

# Get Grade
GET /api/v1/grades/{id}

# Get Student Grades
GET /api/v1/grades/student/{studentId}?academicYear=2024-2025

# Get Exam Grades
GET /api/v1/grades/exam/{examId}

# Update Grade
PUT /api/v1/grades/{id}

# Delete Grade
DELETE /api/v1/grades/{id}

# Generate Report Card
GET /api/v1/grades/report-card/{studentId}?academicYear=2024-2025

# Get Class Analytics
GET /api/v1/grades/analytics/{classId}?examId={id}
```

---

## 💰 Fee Management

```bash
# Create Fee Structure
POST /api/v1/fees/structure
Body: { classId, academicYear, tuitionFee, admissionFee, examFee, libraryFee, sportsFee, totalFee, dueDate }

# Get Fee Structure
GET /api/v1/fees/structure/{id}

# Record Payment
POST /api/v1/fees/payment
Body: { studentId, amount, paymentMethod, transactionId, paymentDate, remarks }

# Get Student Fees
GET /api/v1/fees/student/{studentId}?academicYear=2024-2025

# Get Pending Fees
GET /api/v1/fees/pending/{studentId}

# Get Receipt
GET /api/v1/fees/receipt/{paymentId}

# Generate Report
GET /api/v1/fees/report?schoolId={id}&startDate=2024-04-01&endDate=2024-12-31

# Send Reminder
POST /api/v1/fees/reminder/{studentId}
```

---

## 📚 Library Management

```bash
# Add Book
POST /api/v1/library/books
Body: { isbn, title, author, publisher, category, quantity, availableQuantity, price, publicationYear }

# Get Book
GET /api/v1/library/books/{id}

# List Books
GET /api/v1/library/books?page=0&size=20&category=Science&search=Physics

# Issue Book
POST /api/v1/library/issue
Body: { bookId, studentId, issueDate, dueDate }

# Return Book
POST /api/v1/library/return
Body: { issueId, returnDate }

# Get Issued Books
GET /api/v1/library/issued/{studentId}

# Get Overdue Books
GET /api/v1/library/overdue

# Calculate Fine
POST /api/v1/library/fine/{issueId}
```

---

## 📋 Assignment Management

```bash
# Create Assignment
POST /api/v1/assignments
Body: { title, description, classId, subjectId, teacherId, assignedDate, dueDate, totalMarks, attachments }

# Get Assignment
GET /api/v1/assignments/{id}

# Get Class Assignments
GET /api/v1/assignments/class/{classId}

# Submit Assignment
POST /api/v1/assignments/{id}/submit
Body: { assignmentId, studentId, submissionDate, attachments, comments }

# Get Student Assignments
GET /api/v1/assignments/student/{studentId}

# Grade Assignment
POST /api/v1/assignments/{id}/grade
Body: { submissionId, marksObtained, feedback }

# Get Pending Assignments
GET /api/v1/assignments/pending/{studentId}
```

---

## 🚌 Transport Management

```bash
# Create Route
POST /api/v1/transport/routes
Body: { routeName, routeNumber, startPoint, endPoint, stops, distance, estimatedTime }

# Get Route
GET /api/v1/transport/routes/{id}

# List Routes
GET /api/v1/transport/routes

# Add Bus
POST /api/v1/transport/buses
Body: { busNumber, capacity, routeId, driverId, gpsDeviceId, insuranceExpiry, fitnessExpiry }

# Get Bus
GET /api/v1/transport/buses/{id}

# Assign Student
POST /api/v1/transport/assign
Body: { studentId, busId, pickupStopId, dropStopId }

# Get Student Transport
GET /api/v1/transport/student/{studentId}

# Track Bus
GET /api/v1/transport/tracking/{busId}
```

---

## 📄 Document Management

```bash
# Upload Document
POST /api/v1/documents/upload
Body: multipart/form-data { file, title, description, category, schoolId, accessLevel, tags }

# Get Document
GET /api/v1/documents/{id}

# Download Document
GET /api/v1/documents/{id}/download

# List Documents
GET /api/v1/documents?page=0&size=20&category=HANDBOOK&schoolId={id}

# Update Metadata
PUT /api/v1/documents/{id}

# Delete Document
DELETE /api/v1/documents/{id}

# Search Documents
GET /api/v1/documents/search?query=handbook&page=0&size=20

# Get by Category
GET /api/v1/documents/category/{category}
```

---

## 🔔 Notification Management

```bash
# Send Notification
POST /api/v1/notifications/send
Body: { recipientId, recipientType, title, message, type, priority, channels, data }

# Get Notification
GET /api/v1/notifications/{id}

# Get User Notifications
GET /api/v1/notifications/user/{userId}?page=0&size=20

# Mark as Read
PUT /api/v1/notifications/{id}/read

# Delete Notification
DELETE /api/v1/notifications/{id}

# Send Bulk Notifications
POST /api/v1/notifications/bulk
Body: { recipientIds, title, message, type, priority, channels }

# Get Unread Count
GET /api/v1/notifications/unread/{userId}
```

---

## 🛠️ Utils Service

```bash
# Timetable
POST /api/v1/utils/timetable
GET /api/v1/utils/timetable/{id}
GET /api/v1/utils/timetable/class/{classId}

# Notice Board
POST /api/v1/utils/notice
GET /api/v1/utils/notice/{id}
GET /api/v1/utils/notice?page=0&size=20

# Documents
POST /api/v1/utils/documents
GET /api/v1/utils/documents/{id}
GET /api/v1/utils/documents
```

---

## 📝 Common Headers

```
Authorization: Bearer <JWT_TOKEN>
Content-Type: application/json
Accept: application/json
```

---

## 🎯 Quick Test Commands

### Register & Login:
```bash
# Register
curl -X POST http://localhost:9070/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@test.com","password":"admin123","confirmPassword":"admin123","firstName":"Admin","lastName":"User","role":"SCHOOL_ADMIN"}'

# Login
curl -X POST http://localhost:9070/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@test.com","password":"admin123"}'
```

### Health Checks:
```bash
# Check all services
./Backend/check-all-services.bat

# Check individual service
curl http://localhost:9070/api/v1/actuator/health
```

---

**Quick Reference Version:** 1.0.0  
**Last Updated:** December 2, 2024  
**For Full Documentation:** See COMPLETE-API-DOCUMENTATION.md
