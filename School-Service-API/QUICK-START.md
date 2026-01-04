# 🚀 School Service API - Quick Start Guide

## ⚡ 5-Minute Setup

### Step 1: Create Database (30 seconds)
```sql
CREATE DATABASE merge_erp_school;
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
Open browser: http://localhost:3003/api/v1/swagger-ui.html

---

## 🔐 Get JWT Token

Before testing, you need a JWT token from the Auth Service.

**Login as Super Admin:**
```bash
curl -X POST http://localhost:9081/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "superadmin@mergeerp.com",
    "password": "admin123"
  }'
```

**Login as School Admin:**
```bash
curl -X POST http://localhost:9081/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "schooladmin@school.com",
    "password": "password123"
  }'
```

Copy the token for use in API calls.

---

## 🧪 Quick Test

### Create Your First School (as Super Admin)
```bash
curl -X POST http://localhost:3003/api/v1/schools \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "schoolName": "Springfield International",
    "schoolType": "CBSE",
    "address": "Delhi NCR",
    "city": "Noida",
    "state": "UP",
    "country": "India",
    "pincode": "201301",
    "contactEmail": "contact@springfield.com",
    "contactPhone": "9876543210"
  }'
```

### List All Schools
```bash
curl -X GET "http://localhost:3003/api/v1/schools?page=0&size=20" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### Get School Dashboard
```bash
curl -X GET http://localhost:3003/api/v1/schools/{schoolId}/dashboard \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

---

## 📚 Key Endpoints

| Endpoint | Method | Role | Description |
|----------|--------|------|-------------|
| `/schools` | POST | SUPER_ADMIN | Create school |
| `/schools` | GET | SUPER_ADMIN, SCHOOL_ADMIN | List schools |
| `/schools/{id}` | GET | SUPER_ADMIN, SCHOOL_ADMIN | Get school |
| `/schools/{id}` | PUT | SUPER_ADMIN, SCHOOL_ADMIN | Update school |
| `/schools/{id}/status` | PATCH | SUPER_ADMIN | Change status |
| `/schools/{id}` | DELETE | SUPER_ADMIN | Delete school |
| `/schools/{id}/assign-admin/{adminId}` | POST | SUPER_ADMIN | Assign admin |
| `/schools/{id}/dashboard` | GET | SUPER_ADMIN, SCHOOL_ADMIN | Get dashboard |

---

## 🔗 Important URLs

- **Swagger UI:** http://localhost:3003/api/v1/swagger-ui.html
- **API Docs:** http://localhost:3003/api/v1/api-docs
- **Base URL:** http://localhost:3003/api/v1/schools

---

## 🔐 Role-Based Access

### SUPER_ADMIN
- ✅ Create schools
- ✅ View all schools
- ✅ Update any school
- ✅ Change any school status
- ✅ Delete any school
- ✅ Assign admins to schools

### SCHOOL_ADMIN
- ✅ View own school
- ✅ Update own school (limited fields)
- ✅ View own school dashboard
- ❌ Cannot create schools
- ❌ Cannot delete schools
- ❌ Cannot change status
- ❌ Cannot assign admins

### TEACHER/STUDENT/PARENT
- ❌ No access to School API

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
server.port=3004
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
- School admins can only access their own school

---

## ✅ Success Indicators

You'll know it's working when you see:
```
🚀 School Service is running on port 3003
📚 Swagger UI: http://localhost:3003/api/v1/swagger-ui.html
📄 API Docs: http://localhost:3003/api/v1/api-docs
🔐 JWT Authentication enabled
```

---

**That's it! You're ready to go! 🎉**

For complete documentation, see `README.md`
