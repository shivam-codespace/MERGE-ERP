# 🚀 Teacher Service API - Developer Quick Reference

## Quick Start (5 Minutes)

### 1. Prerequisites Check
```bash
# Check Java version (must be 17)
java -version

# Check Maven
mvn -version

# Check PostgreSQL
psql --version
```

### 2. Database Setup
```sql
-- Connect to PostgreSQL
psql -U postgres

-- Database already exists: erp_db
-- Tables will be auto-created by Hibernate
```

### 3. Start Service
```bash
cd Backend/Teacher-Service-API
start.bat
```

### 4. Verify Service
- Swagger UI: http://localhost:9073/api/v1/swagger-ui.html
- API Docs: http://localhost:9073/api/v1/api-docs

---

## 🔑 API Endpoints Quick Reference

### Base URL
```
http://localhost:9073/api/v1/teachers
```

### Authentication
All endpoints require JWT token in header:
```
Authorization: Bearer YOUR_JWT_TOKEN
```

### Endpoints

#### 1. Create Teacher
```http
POST /teachers
Role: SCHOOL_ADMIN
Body: TeacherCreateRequest
```

#### 2. Get Teacher by ID
```http
GET /teachers/{teacherId}
Role: SUPER_ADMIN, SCHOOL_ADMIN, TEACHER
```

#### 3. List Teachers
```http
GET /teachers?page=0&size=20&status=ACTIVE&search=John
Role: SUPER_ADMIN, SCHOOL_ADMIN
```

#### 4. Update Teacher
```http
PUT /teachers/{teacherId}
Role: SUPER_ADMIN, SCHOOL_ADMIN, TEACHER
Body: TeacherUpdateRequest
```

#### 5. Update Status
```http
PATCH /teachers/{teacherId}/status
Role: SUPER_ADMIN, SCHOOL_ADMIN
Body: { "status": "ACTIVE" }
```

#### 6. Delete Teacher
```http
DELETE /teachers/{teacherId}
Role: SUPER_ADMIN, SCHOOL_ADMIN
```

#### 7. Get Dashboard
```http
GET /teachers/{teacherId}/dashboard
Role: TEACHER
```

#### 8. Count by School
```http
GET /teachers/count/school/{schoolId}
Role: SUPER_ADMIN, SCHOOL_ADMIN
```

#### 9. Count by Status
```http
GET /teachers/count/status/{status}
Role: SUPER_ADMIN
```

---

## 📝 Request/Response Examples

### Create Teacher Request
```json
{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@school.com",
  "phone": "+1234567890",
  "gender": "MALE",
  "dob": "1990-01-15",
  "bloodGroup": "A_POSITIVE",
  "maritalStatus": "MARRIED",
  "schoolId": "550e8400-e29b-41d4-a716-446655440000",
  "department": "Science",
  "designation": "Senior Teacher",
  "subjectSpecialization": "Mathematics, Physics",
  "qualification": "M.Sc. Mathematics",
  "experienceYears": 5,
  "employmentType": "FULL_TIME",
  "salary": 50000.00,
  "aadharNumber": "123456789012",
  "panNumber": "ABCDE1234F",
  "emergencyContactName": "Jane Doe",
  "emergencyContactPhone": "+0987654321",
  "emergencyContactRelation": "Spouse",
  "currentAddress": "123 Main St, City",
  "permanentAddress": "456 Home St, Town",
  "profileImageUrl": "https://example.com/profile.jpg"
}
```

### Teacher Response
```json
{
  "success": true,
  "message": "Teacher created successfully",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "firstName": "John",
    "lastName": "Doe",
    "fullName": "John Doe",
    "email": "john.doe@school.com",
    "phone": "+1234567890",
    "gender": "MALE",
    "dob": "1990-01-15",
    "age": 35,
    "bloodGroup": "A_POSITIVE",
    "maritalStatus": "MARRIED",
    "schoolId": "550e8400-e29b-41d4-a716-446655440000",
    "employeeId": "EMP202500001",
    "teacherCode": "TCH202500001",
    "department": "Science",
    "designation": "Senior Teacher",
    "subjectSpecialization": "Mathematics, Physics",
    "qualification": "M.Sc. Mathematics",
    "experienceYears": 5,
    "joinDate": "2025-12-03",
    "status": "ACTIVE",
    "employmentType": "FULL_TIME",
    "salary": 50000.00,
    "profileImageUrl": "https://example.com/profile.jpg",
    "createdAt": "2025-12-03T02:50:00Z",
    "updatedAt": null
  },
  "timestamp": 1733183400000
}
```

---

## 🔐 Role-Based Access Control

### SUPER_ADMIN
- ✅ View all teachers (any school)
- ✅ Update any teacher
- ✅ Delete any teacher
- ✅ Change any teacher's status
- ✅ View counts across all schools

### SCHOOL_ADMIN
- ✅ Create teachers for their school
- ✅ View teachers in their school
- ✅ Update teachers in their school
- ✅ Delete teachers in their school
- ✅ Change status for their school's teachers
- ❌ Cannot access other schools' teachers

### TEACHER
- ✅ View own profile
- ✅ Update own profile (limited fields)
- ✅ View own dashboard
- ❌ Cannot view other teachers
- ❌ Cannot change status
- ❌ Cannot delete

---

## 🎯 Common Use Cases

### Use Case 1: School Admin Creates Teacher
```bash
# 1. Login as school admin
curl -X POST http://localhost:9070/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin@school.com","password":"password"}'

# 2. Create teacher
curl -X POST http://localhost:9073/api/v1/teachers \
  -H "Authorization: Bearer TOKEN" \
  -H "Content-Type: application/json" \
  -d @teacher-create.json
```

### Use Case 2: List Active Teachers
```bash
curl -X GET "http://localhost:9073/api/v1/teachers?status=ACTIVE&page=0&size=20" \
  -H "Authorization: Bearer TOKEN"
```

### Use Case 3: Search Teachers
```bash
curl -X GET "http://localhost:9073/api/v1/teachers?search=John&page=0&size=20" \
  -H "Authorization: Bearer TOKEN"
```

### Use Case 4: Update Teacher Profile
```bash
curl -X PUT http://localhost:9073/api/v1/teachers/{teacherId} \
  -H "Authorization: Bearer TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "phone": "+9876543210",
    "currentAddress": "New Address",
    "salary": 55000.00
  }'
```

### Use Case 5: Suspend Teacher
```bash
curl -X PATCH http://localhost:9073/api/v1/teachers/{teacherId}/status \
  -H "Authorization: Bearer TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"status": "SUSPENDED"}'
```

---

## 🛠️ Troubleshooting

### Issue: Compilation Error
**Solution:** Use Java 17
```bash
set JAVA_HOME=C:\Program Files\Java\jdk-17
mvn clean compile
```

### Issue: Port Already in Use
**Solution:** Change port in application.properties
```properties
server.port=9074
```

### Issue: Database Connection Failed
**Solution:** Check PostgreSQL is running
```bash
# Check PostgreSQL service
# Verify credentials in application.properties
```

### Issue: JWT Token Invalid
**Solution:** Get fresh token from Auth Service
```bash
curl -X POST http://localhost:9070/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin@school.com","password":"password"}'
```

---

## 📊 Database Queries

### Check Teachers Count
```sql
SELECT COUNT(*) FROM teachers;
```

### View Active Teachers
```sql
SELECT employee_id, first_name, last_name, email, status 
FROM teachers 
WHERE status = 'ACTIVE';
```

### Teachers by School
```sql
SELECT COUNT(*) as teacher_count, school_id 
FROM teachers 
GROUP BY school_id;
```

### Teachers by Department
```sql
SELECT department, COUNT(*) as count 
FROM teachers 
WHERE status = 'ACTIVE' 
GROUP BY department;
```

---

## 🔍 Validation Rules

### Required Fields
- firstName (2-100 chars)
- lastName (2-100 chars)
- email (valid email format)
- phone (valid phone format)
- gender (MALE, FEMALE, OTHER)
- schoolId (valid UUID)

### Optional Fields
- dob (must be 21+ years old)
- bloodGroup
- maritalStatus
- department
- designation
- subjectSpecialization
- qualification
- experienceYears
- salary
- aadharNumber (12 digits, unique)
- panNumber (10 chars, unique)
- addresses
- emergency contact

### Auto-Generated Fields
- id (UUID)
- employeeId (EMP{YEAR}{SEQUENCE})
- teacherCode (TCH{YEAR}{SEQUENCE})
- status (default: ACTIVE)
- joinDate (default: current date)
- createdAt (auto)
- updatedAt (auto)

---

## 📚 Enums Reference

### TeacherStatus
- ACTIVE
- INACTIVE
- SUSPENDED
- DELETED

### Gender
- MALE
- FEMALE
- OTHER

### BloodGroup
- A_POSITIVE, A_NEGATIVE
- B_POSITIVE, B_NEGATIVE
- O_POSITIVE, O_NEGATIVE
- AB_POSITIVE, AB_NEGATIVE

### MaritalStatus
- SINGLE
- MARRIED
- DIVORCED
- WIDOWED

### EmploymentType
- FULL_TIME
- PART_TIME
- CONTRACT
- TEMPORARY

---

## 🎓 Best Practices

1. **Always use JWT tokens** - All endpoints require authentication
2. **Validate school access** - School admins can only access their school
3. **Use pagination** - For listing endpoints, always specify page and size
4. **Handle errors** - Check response status and error messages
5. **Use search** - For finding teachers, use search parameter
6. **Soft delete** - Delete operation sets status to DELETED
7. **Age validation** - Teachers must be 21+ years old
8. **Unique constraints** - Email, phone, Aadhar, PAN must be unique

---

## 📞 Support

For issues:
1. Check Swagger UI for API documentation
2. Review application logs
3. Verify database connection
4. Check JWT token validity
5. Verify role-based access

---

**Last Updated:** December 3, 2025  
**Version:** 2.0.0  
**Status:** Production Ready
