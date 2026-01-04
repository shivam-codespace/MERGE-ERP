# 🧪 POSTMAN TEST SCENARIOS

## Complete Testing Scenarios for MergeERP Backend

---

## 📋 SCENARIO 1: Complete Student Enrollment

### Objective
Test the complete flow from user registration to student enrollment with ID card generation.

### Prerequisites
- All services running
- Databases created

### Steps

#### 1. Register Admin User
```
POST {{auth_url}}/auth/register
Body:
{
  "email": "admin@school.com",
  "password": "admin123",
  "firstName": "Admin",
  "lastName": "User",
  "role": "SUPER_ADMIN",
  "phoneNumber": "+1234567890"
}

✅ Expected: 201 Created
✅ Saves: user_id
```

#### 2. Login as Admin
```
POST {{auth_url}}/auth/login
Body:
{
  "email": "admin@school.com",
  "password": "admin123"
}

✅ Expected: 200 OK with access_token
✅ Saves: access_token, refresh_token
```

#### 3. Create School
```
POST {{school_url}}/schools
Headers: Authorization: Bearer {{access_token}}
Body:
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
  "establishedYear": 1990
}

✅ Expected: 201 Created
✅ Saves: school_id
```

#### 4. Create Class
```
POST {{school_url}}/schools/{{school_id}}/classes
Body:
{
  "name": "Class 10",
  "section": "A",
  "academicYear": "2024-2025",
  "capacity": 40
}

✅ Expected: 201 Created
✅ Saves: class_id
```

#### 5. Create Teacher
```
POST {{teacher_url}}/teachers
Body:
{
  "schoolId": "{{school_id}}",
  "employeeId": "EMP001",
  "firstName": "Robert",
  "lastName": "Brown",
  "email": "robert.brown@school.com",
  "phone": "+1234567890",
  "qualification": "M.Sc. Mathematics",
  "joiningDate": "2020-06-01"
}

✅ Expected: 201 Created
✅ Saves: teacher_id
```

#### 6. Create Parent
```
POST {{parent_url}}/parents
Body:
{
  "schoolId": "{{school_id}}",
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@parent.com",
  "phone": "+1234567890",
  "occupation": "Engineer"
}

✅ Expected: 201 Created
✅ Saves: parent_id
```

#### 7. Create Student
```
POST {{student_url}}/students
Body:
{
  "schoolId": "{{school_id}}",
  "classId": "{{class_id}}",
  "rollNumber": "2024001",
  "admissionNumber": "ADM2024001",
  "firstName": "Alice",
  "lastName": "Johnson",
  "dateOfBirth": "2010-05-15",
  "gender": "FEMALE",
  "email": "alice.johnson@student.com",
  "phone": "+1234567890",
  "parentId": "{{parent_id}}",
  "admissionDate": "2024-04-01",
  "academicYear": "2024-2025"
}

✅ Expected: 201 Created
✅ Saves: student_id
```

#### 8. Generate Student ID Card
```
POST {{utils_url}}/id-card/generate
Headers: X-User-Id: {{user_id}}
Body:
{
  "schoolId": "{{school_id}}",
  "studentId": "{{student_id}}",
  "includePhoto": true,
  "includeQRCode": true,
  "academicYear": "2024-2025"
}

✅ Expected: 200 OK with document_id
✅ Saves: document_id
```

#### 9. Download ID Card
```
GET {{utils_url}}/documents/{{document_id}}/download

✅ Expected: 200 OK with PDF file
```

### Success Criteria
- ✅ All requests return expected status codes
- ✅ Student enrolled successfully
- ✅ ID card generated and downloadable
- ✅ All IDs saved to environment

---

## 📋 SCENARIO 2: Exam and Result Management

### Objective
Test complete exam creation, admit card generation, grade submission, and report card generation.

### Prerequisites
- Scenario 1 completed (student exists)
- Teacher and subjects created

### Steps

#### 1. Create Exam
```
POST {{exam_url}}/exams
Body:
{
  "schoolId": "{{school_id}}",
  "name": "Mid-Term Examination",
  "examType": "MID_TERM",
  "academicYear": "2024-2025",
  "startDate": "2024-12-15",
  "endDate": "2024-12-20",
  "totalMarks": 100,
  "passingMarks": 40
}

✅ Expected: 201 Created
✅ Saves: exam_id
```

#### 2. Create Exam Schedule
```
POST {{exam_url}}/exams/{{exam_id}}/schedule
Body:
{
  "schedules": [
    {
      "subjectId": "{{subject_id}}",
      "subjectName": "Mathematics",
      "date": "2024-12-15",
      "startTime": "09:00:00",
      "endTime": "12:00:00",
      "maxMarks": 100
    },
    {
      "subjectId": "{{subject_id_2}}",
      "subjectName": "Science",
      "date": "2024-12-16",
      "startTime": "09:00:00",
      "endTime": "12:00:00",
      "maxMarks": 100
    }
  ]
}

✅ Expected: 201 Created
```

#### 3. Generate Admit Card
```
POST {{utils_url}}/exam/admit-card/generate
Headers: X-User-Id: {{user_id}}
Body:
{
  "schoolId": "{{school_id}}",
  "examId": "{{exam_id}}",
  "studentId": "{{student_id}}",
  "includeQRCode": true,
  "includeBarcode": true
}

✅ Expected: 200 OK with document_id
```

#### 4. Submit Grades - Mathematics
```
POST {{grades_url}}/grades
Body:
{
  "examId": "{{exam_id}}",
  "studentId": "{{student_id}}",
  "subjectId": "{{subject_id}}",
  "marksObtained": 85,
  "maxMarks": 100,
  "grade": "A",
  "remarks": "Excellent performance"
}

✅ Expected: 201 Created
```

#### 5. Submit Grades - Science
```
POST {{grades_url}}/grades
Body:
{
  "examId": "{{exam_id}}",
  "studentId": "{{student_id}}",
  "subjectId": "{{subject_id_2}}",
  "marksObtained": 78,
  "maxMarks": 100,
  "grade": "B+",
  "remarks": "Good work"
}

✅ Expected: 201 Created
```

#### 6. Get Student Results
```
GET {{grades_url}}/grades/student/{{student_id}}?examId={{exam_id}}

✅ Expected: 200 OK with all grades
```

#### 7. Generate Report Card
```
POST {{utils_url}}/result/generate
Headers: X-User-Id: {{user_id}}
Body:
{
  "schoolId": "{{school_id}}",
  "examId": "{{exam_id}}",
  "studentId": "{{student_id}}",
  "includeGrades": true,
  "includeRemarks": true,
  "includeQRCode": true
}

✅ Expected: 200 OK with document_id
```

#### 8. Download Report Card
```
GET {{utils_url}}/documents/{{document_id}}/download

✅ Expected: 200 OK with PDF file
```

### Success Criteria
- ✅ Exam created successfully
- ✅ Admit card generated
- ✅ Grades submitted for all subjects
- ✅ Report card generated and downloadable

---

## 📋 SCENARIO 3: Fee Management

### Objective
Test fee structure creation, invoice generation, payment recording, and fee slip generation.

### Prerequisites
- Student exists from Scenario 1

### Steps

#### 1. Create Fee Structure
```
POST {{fee_url}}/fees/structure
Body:
{
  "schoolId": "{{school_id}}",
  "classId": "{{class_id}}",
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
    },
    {
      "name": "Sports Fee",
      "amount": 300,
      "frequency": "ANNUAL"
    }
  ],
  "totalAmount": 5800
}

✅ Expected: 201 Created
✅ Saves: fee_structure_id
```

#### 2. Generate Fee Invoice
```
POST {{fee_url}}/fees/invoice
Body:
{
  "studentId": "{{student_id}}",
  "feeStructureId": "{{fee_structure_id}}",
  "month": "DECEMBER",
  "year": 2024,
  "dueDate": "2024-12-10"
}

✅ Expected: 201 Created
✅ Saves: invoice_id
```

#### 3. Generate Fee Slip
```
POST {{utils_url}}/fees/slip/generate
Headers: X-User-Id: {{user_id}}
Body:
{
  "schoolId": "{{school_id}}",
  "studentId": "{{student_id}}",
  "academicYear": "2024-2025",
  "month": "DECEMBER",
  "includePendingFees": true,
  "includeQRCode": true,
  "format": "PDF"
}

✅ Expected: 200 OK with document_id
```

#### 4. Download Fee Slip
```
GET {{utils_url}}/documents/{{document_id}}/download

✅ Expected: 200 OK with PDF file
```

#### 5. Record Payment
```
POST {{fee_url}}/fees/payment
Body:
{
  "invoiceId": "{{invoice_id}}",
  "amount": 5800,
  "paymentMethod": "ONLINE",
  "transactionId": "TXN123456789",
  "paymentDate": "2024-12-01"
}

✅ Expected: 201 Created
✅ Saves: payment_id
```

#### 6. Get Fee Status
```
GET {{fee_url}}/fees/student/{{student_id}}/status

✅ Expected: 200 OK with payment status
```

#### 7. Get Payment History
```
GET {{fee_url}}/fees/student/{{student_id}}/payments

✅ Expected: 200 OK with all payments
```

### Success Criteria
- ✅ Fee structure created
- ✅ Invoice generated
- ✅ Fee slip generated and downloadable
- ✅ Payment recorded successfully
- ✅ Fee status shows "PAID"

---

## 📋 SCENARIO 4: Attendance Management

### Objective
Test attendance marking, reporting, and export functionality.

### Prerequisites
- Class with multiple students exists

### Steps

#### 1. Mark Daily Attendance
```
POST {{attendance_url}}/attendance
Body:
{
  "schoolId": "{{school_id}}",
  "classId": "{{class_id}}",
  "section": "A",
  "date": "2024-12-01",
  "attendanceRecords": [
    {
      "studentId": "{{student_id}}",
      "status": "PRESENT",
      "remarks": ""
    },
    {
      "studentId": "{{student_id_2}}",
      "status": "ABSENT",
      "remarks": "Sick leave"
    },
    {
      "studentId": "{{student_id_3}}",
      "status": "LATE",
      "remarks": "Arrived at 9:30 AM"
    }
  ]
}

✅ Expected: 201 Created
```

#### 2. Get Daily Attendance
```
GET {{attendance_url}}/attendance?schoolId={{school_id}}&classId={{class_id}}&date=2024-12-01

✅ Expected: 200 OK with all attendance records
```

#### 3. Get Student Attendance Report
```
GET {{attendance_url}}/attendance/student/{{student_id}}?startDate=2024-11-01&endDate=2024-11-30

✅ Expected: 200 OK with monthly report
```

#### 4. Export Attendance to Excel
```
POST {{utils_url}}/attendance/export
Headers: X-User-Id: {{user_id}}
Body:
{
  "schoolId": "{{school_id}}",
  "studentId": "{{student_id}}",
  "startDate": "2024-11-01",
  "endDate": "2024-11-30",
  "format": "EXCEL",
  "includePercentage": true,
  "includeRemarks": true
}

✅ Expected: 200 OK with document_id
```

#### 5. Download Attendance Report
```
GET {{utils_url}}/documents/{{document_id}}/download

✅ Expected: 200 OK with Excel file
```

### Success Criteria
- ✅ Attendance marked successfully
- ✅ Daily attendance retrieved
- ✅ Student report shows correct percentage
- ✅ Excel export generated and downloadable

---

## 📋 SCENARIO 5: Assignment Management

### Objective
Test assignment creation, submission, and grading.

### Prerequisites
- Teacher and students exist

### Steps

#### 1. Create Assignment
```
POST {{assignment_url}}/assignments
Body:
{
  "schoolId": "{{school_id}}",
  "classId": "{{class_id}}",
  "subjectId": "{{subject_id}}",
  "teacherId": "{{teacher_id}}",
  "title": "Mathematics Assignment 1",
  "description": "Solve problems from Chapter 5",
  "dueDate": "2024-12-15",
  "maxMarks": 20,
  "attachmentUrl": "https://example.com/assignment.pdf"
}

✅ Expected: 201 Created
✅ Saves: assignment_id
```

#### 2. Get Assignment Details
```
GET {{assignment_url}}/assignments/{{assignment_id}}

✅ Expected: 200 OK with assignment details
```

#### 3. Submit Assignment (as Student)
```
POST {{assignment_url}}/assignments/{{assignment_id}}/submit
Body:
{
  "studentId": "{{student_id}}",
  "submissionUrl": "https://example.com/submission.pdf",
  "remarks": "Completed all problems"
}

✅ Expected: 201 Created
✅ Saves: submission_id
```

#### 4. Get Submissions (as Teacher)
```
GET {{assignment_url}}/assignments/{{assignment_id}}/submissions

✅ Expected: 200 OK with all submissions
```

#### 5. Grade Assignment
```
POST {{assignment_url}}/assignments/submissions/{{submission_id}}/grade
Body:
{
  "marksObtained": 18,
  "feedback": "Good work! Minor calculation error in Q3."
}

✅ Expected: 200 OK
```

#### 6. Get Student Submissions
```
GET {{assignment_url}}/assignments/student/{{student_id}}

✅ Expected: 200 OK with all student submissions
```

### Success Criteria
- ✅ Assignment created successfully
- ✅ Student submitted assignment
- ✅ Teacher graded assignment
- ✅ Grades visible to student

---

## 📋 SCENARIO 6: Notification Testing

### Objective
Test email, SMS, and push notification functionality.

### Prerequisites
- User exists with email and phone

### Steps

#### 1. Send Welcome Email
```
POST {{notification_url}}/notifications/email
Body:
{
  "to": ["{{test_email}}"],
  "subject": "Welcome to MergeERP",
  "body": "Thank you for registering with MergeERP School Management System!",
  "priority": "NORMAL"
}

✅ Expected: 200 OK
```

#### 2. Send SMS Notification
```
POST {{notification_url}}/notifications/sms
Body:
{
  "phoneNumber": "+1234567890",
  "message": "Your child was marked absent today. Please contact school.",
  "priority": "HIGH"
}

✅ Expected: 200 OK
```

#### 3. Send Push Notification
```
POST {{notification_url}}/notifications/push
Body:
{
  "userId": "{{user_id}}",
  "title": "New Assignment Posted",
  "body": "Mathematics Assignment 1 has been posted. Due date: Dec 15",
  "data": {
    "assignmentId": "{{assignment_id}}",
    "type": "ASSIGNMENT"
  }
}

✅ Expected: 200 OK
```

#### 4. Get Notification History
```
GET {{notification_url}}/notifications/history?userId={{user_id}}&page=0&size=20

✅ Expected: 200 OK with notification list
```

### Success Criteria
- ✅ Email sent successfully
- ✅ SMS sent successfully
- ✅ Push notification sent
- ✅ Notification history retrieved

---

## 📋 SCENARIO 7: Timetable Management

### Objective
Test timetable creation with clash detection and export.

### Prerequisites
- School, class, teachers, and subjects exist

### Steps

#### 1. Create Timetable
```
POST {{utils_url}}/timetable/generate
Headers: 
  X-User-Id: {{user_id}}
  X-User-Role: SCHOOL_ADMIN
Body:
{
  "schoolId": "{{school_id}}",
  "classId": "{{class_id}}",
  "section": "A",
  "academicYear": "2024-2025",
  "entries": [
    {
      "dayOfWeek": "MONDAY",
      "startTime": "09:00:00",
      "endTime": "10:00:00",
      "subjectId": "{{subject_id}}",
      "subjectName": "Mathematics",
      "teacherId": "{{teacher_id}}",
      "teacherName": "Mr. Smith",
      "roomNumber": "101"
    },
    {
      "dayOfWeek": "MONDAY",
      "startTime": "10:00:00",
      "endTime": "11:00:00",
      "subjectId": "{{subject_id_2}}",
      "subjectName": "Science",
      "teacherId": "{{teacher_id_2}}",
      "teacherName": "Mrs. Johnson",
      "roomNumber": "102"
    }
  ]
}

✅ Expected: 200 OK with timetable_id
```

#### 2. Test Clash Detection (Should Fail)
```
POST {{utils_url}}/timetable/generate
Body: (Same teacher, same time slot)
{
  "schoolId": "{{school_id}}",
  "classId": "{{class_id_2}}",
  "section": "B",
  "academicYear": "2024-2025",
  "entries": [
    {
      "dayOfWeek": "MONDAY",
      "startTime": "09:00:00",
      "endTime": "10:00:00",
      "subjectId": "{{subject_id}}",
      "subjectName": "Mathematics",
      "teacherId": "{{teacher_id}}",  // Same teacher!
      "teacherName": "Mr. Smith",
      "roomNumber": "103"
    }
  ]
}

✅ Expected: 409 Conflict - Teacher clash detected
```

#### 3. Get Class Timetable
```
GET {{utils_url}}/timetable/class/{{class_id}}?schoolId={{school_id}}&section=A&academicYear=2024-2025

✅ Expected: 200 OK with full timetable
```

#### 4. Get Teacher Timetable
```
GET {{utils_url}}/timetable/teacher/{{teacher_id}}?schoolId={{school_id}}&academicYear=2024-2025

✅ Expected: 200 OK with teacher schedule
```

#### 5. Download Timetable (Excel)
```
GET {{utils_url}}/timetable/{{class_id}}/download?format=EXCEL

✅ Expected: 200 OK with Excel file
```

### Success Criteria
- ✅ Timetable created successfully
- ✅ Clash detection working
- ✅ Class timetable retrieved
- ✅ Teacher timetable retrieved
- ✅ Excel export working

---

## 🎯 TESTING BEST PRACTICES

### 1. Test Order
Always test in this order:
1. Authentication
2. Core entities (School, User)
3. Dependent entities (Student, Teacher)
4. Operations (Attendance, Exams)
5. Utilities (Documents, Notifications)

### 2. Data Cleanup
After testing, clean up test data:
```
DELETE {{student_url}}/students/{{student_id}}
DELETE {{school_url}}/schools/{{school_id}}
DELETE {{user_url}}/users/{{user_id}}
```

### 3. Environment Management
- Use separate environments for:
  - Development
  - Testing
  - Staging
  - Production

### 4. Automated Testing
Use Newman (Postman CLI) for automated testing:
```bash
newman run POSTMAN-COLLECTION.json -e MergeERP-Local.json
```

---

**Document Version**: 1.0  
**Last Updated**: December 1, 2024  
**Total Scenarios**: 7  
**Total Test Steps**: 50+
