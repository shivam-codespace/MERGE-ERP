# 🧪 Attendance Service - API Testing Guide

## Quick Start

### Base URL
```
http://localhost:9076/api/v1
```

### Authentication
All APIs require JWT token in header:
```
Authorization: Bearer <your-jwt-token>
```

---

## 📝 Attendance APIs

### 1. Mark Attendance (Bulk)
```http
POST /api/v1/attendance/mark
Content-Type: application/json

{
  "classId": "uuid-of-class",
  "sectionId": "uuid-of-section",
  "date": "2025-12-02",
  "students": [
    {
      "studentId": "student-uuid-1",
      "status": "PRESENT",
      "remarks": null
    },
    {
      "studentId": "student-uuid-2",
      "status": "ABSENT",
      "remarks": "Sick leave"
    },
    {
      "studentId": "student-uuid-3",
      "status": "LATE",
      "remarks": "Arrived 30 mins late"
    }
  ]
}
```

**Response**: 201 Created
```json
{
  "success": true,
  "message": "Attendance marked successfully",
  "data": {
    "classId": "uuid",
    "sectionId": "uuid",
    "date": "2025-12-02",
    "totalStudents": 3,
    "markedCount": 3,
    "attendanceRecords": [...]
  }
}
```

### 2. Update Attendance
```http
PUT /api/v1/attendance/{attendanceId}
Content-Type: application/json

{
  "status": "PRESENT",
  "remarks": "Corrected - student was present",
  "correction": true
}
```

### 3. Get Student Attendance
```http
GET /api/v1/attendance/student/{studentId}?fromDate=2025-12-01&toDate=2025-12-31
```

### 4. Get Class Attendance
```http
GET /api/v1/attendance/class/{classId}/section/{sectionId}?date=2025-12-02
```

### 5. Daily Report
```http
GET /api/v1/attendance/report/daily?schoolId={uuid}&date=2025-12-02
```

**Response**:
```json
{
  "success": true,
  "data": {
    "schoolId": "uuid",
    "date": "2025-12-02",
    "totalStudents": 500,
    "presentCount": 475,
    "absentCount": 20,
    "lateCount": 3,
    "halfDayCount": 2,
    "attendancePercentage": 95.0
  }
}
```

### 6. Monthly Student Report
```http
GET /api/v1/attendance/report/student/{studentId}/month/12/year/2025
```

**Response**:
```json
{
  "success": true,
  "data": {
    "studentId": "uuid",
    "month": 12,
    "year": 2025,
    "totalDays": 20,
    "presentDays": 18,
    "absentDays": 2,
    "lateDays": 0,
    "halfDays": 0,
    "attendancePercentage": 90.0,
    "dailyRecords": [...]
  }
}
```

### 7. Monthly Class Report
```http
GET /api/v1/attendance/report/class/{classId}/section/{sectionId}/12/2025
```

### 8. School Dashboard
```http
GET /api/v1/attendance/dashboard/school/{schoolId}
```

**Response**:
```json
{
  "success": true,
  "data": {
    "schoolId": "uuid",
    "today": "2025-12-02",
    "totalStudents": 500,
    "presentToday": 475,
    "absentToday": 25,
    "todayAttendancePercentage": 95.0,
    "weeklyAveragePercentage": 93.5,
    "monthlyAveragePercentage": 94.2
  }
}
```

### 9. Teacher Dashboard
```http
GET /api/v1/attendance/dashboard/teacher/{teacherId}
```

### 10. Student Dashboard
```http
GET /api/v1/attendance/dashboard/student/{studentId}
```

**Response**:
```json
{
  "success": true,
  "data": {
    "studentId": "uuid",
    "today": "2025-12-02",
    "todayStatus": "PRESENT",
    "totalDaysThisMonth": 20,
    "presentDaysThisMonth": 18,
    "absentDaysThisMonth": 2,
    "monthlyAttendancePercentage": 90.0,
    "yearlyAttendancePercentage": 92.5,
    "recentAttendance": [...]
  }
}
```

---

## 🧪 Testing Scenarios

### Scenario 1: Teacher Marks Attendance
1. POST /attendance/mark (mark for class)
2. GET /attendance/class/{id}/section/{id} (verify marked)
3. Try POST again (should fail - duplicate)

### Scenario 2: Teacher Updates Attendance
1. POST /attendance/mark (mark attendance)
2. PUT /attendance/{id} (update status)
3. GET /attendance/student/{id} (verify update)

### Scenario 3: Student Views Attendance
1. GET /attendance/student/{studentId} (view own)
2. GET /attendance/dashboard/student/{studentId} (view dashboard)
3. Try to view other student (should fail - 403)

### Scenario 4: Admin Views Reports
1. GET /attendance/report/daily (daily report)
2. GET /attendance/dashboard/school/{id} (school dashboard)
3. GET /attendance/report/class/{id}/section/{id}/{month}/{year} (class report)

---

## ⚠️ Error Cases to Test

### 1. Duplicate Attendance
- Mark attendance for same class/section/date twice → 409 Conflict

### 2. Future Date
- Try to mark attendance for future date → 400 Bad Request

### 3. Unauthorized Access
- Student tries to view other student's attendance → 403
- Teacher tries to update attendance marked by another teacher → 403

### 4. Not Found
- GET /attendance/{invalid-uuid} → 404

### 5. Validation Errors
- Mark attendance without required fields → 400
- Invalid date format → 400
- Empty student list → 400

---

## 📊 Swagger UI

Access interactive API documentation:
```
http://localhost:9076/api/v1/swagger-ui.html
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
  "status": "UP"
}
```

---

## 💡 Tips

1. **Get JWT Token**: Call Auth Service first to get token
2. **Role-Based Testing**: Test with different roles (TEACHER, STUDENT, ADMIN)
3. **Date Format**: Use ISO format (YYYY-MM-DD)
4. **Bulk Marking**: Can mark multiple students in one request
5. **Correction Flag**: Use when updating previously marked attendance

