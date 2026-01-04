# 🚀 Teacher Service API - Quick Start Guide

## ⚡ 5-Minute Setup

### Step 1: Create Database (30 seconds)
```sql
CREATE DATABASE merge_erp_teacher;
```

### Step 2: Update Configuration (30 seconds)
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.username=YOUR_USERNAME
spring.datasource.password=YOUR_PASSWORD
jwt.secret=YOUR_SECRET_KEY
```

### Step 3: Start Service (2 minutes)

**Windows:**
```bash
start.bat
```

**Mac/Linux:**
```bash
mvn clean install
mvn spring-boot:run
```

### Step 4: Verify (30 seconds)
Open browser: http://localhost:3005/api/v1/swagger-ui.html

---

## 🔐 Get JWT Token

Before testing, you need a JWT token from the Auth Service.

**Login Request:**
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

Copy the token for use in API calls.

---

## 🧪 Quick Test

### Create Your First Teacher (as School Admin)
```bash
curl -X POST http://localhost:3005/api/v1/teachers \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@school.com",
    "phone": "+1234567890",
    "gender": "MALE",
    "schoolId": "550e8400-e29b-41d4-a716-446655440001",
    "subjectSpecialization": "Mathematics"
  }'
```

### List All Teachers
```bash
curl -X GET "http://localhost:3005/api/v1/teachers?page=0&size=20" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### Get Teacher Dashboard (as Teacher)
```bash
curl -X GET http://localhost:3005/api/v1/teachers/{teacherId}/dashboard \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

---

## 📚 Key Endpoints

| Endpoint | Method | Role | Description |
|----------|--------|------|-------------|
| `/teachers` | POST | SCHOOL_ADMIN | Create teacher |
| `/teachers` | GET | SUPER_ADMIN, SCHOOL_ADMIN | List teachers |
| `/teachers/{id}` | GET | All | Get teacher |
| `/teachers/{id}` | PUT | All | Update teacher |
| `/teachers/{id}/status` | PATCH | SUPER_ADMIN, SCHOOL_ADMIN | Change status |
| `/teachers/{id}` | DELETE | SUPER_ADMIN, SCHOOL_ADMIN | Delete teacher |
| `/teachers/{id}/dashboard` | GET | TEACHER | Get dashboard |

---

## 🔗 Important URLs

- **Swagger UI:** http://localhost:3005/api/v1/swagger-ui.html
- **API Docs:** http://localhost:3005/api/v1/api-docs
- **Base URL:** http://localhost:3005/api/v1/teachers

---

## 🔐 Role-Based Access

### SUPER_ADMIN
- ✅ View all teachers
- ✅ Update any teacher
- ✅ Change any teacher status
- ✅ Delete any teacher
- ❌ Cannot create teachers

### SCHOOL_ADMIN
- ✅ Create teachers (own school only)
- ✅ View teachers (own school only)
- ✅ Update teachers (own school only)
- ✅ Change status (own school only)
- ✅ Delete teachers (own school only)

### TEACHER
- ✅ View own profile
- ✅ Update own profile (limited fields)
- ✅ View own dashboard
- ❌ Cannot create/delete
- ❌ Cannot change status
- ❌ Cannot view other teachers

---

## ⚠️ Prerequisites

- Java 17+
- Maven 3.8+
- MySQL 8.0+
- Auth Service running (for JWT tokens)

---

## 🆘 Troubleshooting

**Port already in use?**
```properties
# Change port in application.properties
server.port=3006
```

**Database connection failed?**
- Check MySQL is running
- Verify username/password
- Ensure database exists

**JWT authentication failed?**
- Verify token is valid
- Check token format: `Bearer <token>`
- Ensure Auth Service is running

**403 Forbidden?**
- Check your role in JWT token
- Verify you have permission for the endpoint
- School admins can only access their school's data

---

## ✅ Success Indicators

You'll know it's working when you see:
```
🚀 Teacher Service is running on port 3005
📚 Swagger UI: http://localhost:3005/api/v1/swagger-ui.html
📄 API Docs: http://localhost:3005/api/v1/api-docs
🔐 JWT Authentication enabled
```

---

**That's it! You're ready to go! 🎉**

For complete documentation, see `README.md`
