# 🚀 Auth Service - Quick Start Guide

## ⚡ 5-Minute Setup

### Step 1: Create Database (30 seconds)

```sql
CREATE DATABASE merge_erp_auth;
```

### Step 2: Update Configuration (30 seconds)

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.username=YOUR_MYSQL_USERNAME
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

### Step 3: Run the Service (1 minute)

```bash
cd Backend/Auth-Service
mvn spring-boot:run
```

Wait for: `🚀 Auth Service is running on port 9081`

### Step 4: Test the API (2 minutes)

Open browser: **http://localhost:9081/api/v1/swagger-ui.html**

#### Test Register:
```bash
curl -X POST http://localhost:9081/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@test.com",
    "password": "password123",
    "confirmPassword": "password123",
    "firstName": "John",
    "lastName": "Doe",
    "role": "ADMIN"
  }'
```

#### Test Login:
```bash
curl -X POST http://localhost:9081/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@test.com",
    "password": "password123"
  }'
```

Copy the `accessToken` from response.

#### Test Get Current User:
```bash
curl -X GET http://localhost:9081/api/v1/auth/me \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

---

## ✅ Success!

Your Auth Service is now running and ready to use!

### What's Available:

✅ **5 API Endpoints** (register, login, refresh, logout, me)  
✅ **JWT Authentication** (15min access + 7day refresh)  
✅ **7 User Roles** (SUPERADMIN, ADMIN, TEACHER, STUDENT, PARENT, ACCOUNTANT, LIBRARIAN)  
✅ **Swagger UI** (Interactive API docs)  
✅ **Role-Based Permissions**  
✅ **MySQL Database** (Auto-created tables)  

---

## 🎯 Next Steps

1. ✅ Test all endpoints in Swagger UI
2. ✅ Create users with different roles
3. ✅ Test JWT token authentication
4. ✅ Integrate with frontend
5. ✅ Deploy to production

---

## 📚 Documentation

- **Full README**: [README.md](./README.md)
- **Complete Guide**: [AUTH-SERVICE-COMPLETE.md](./AUTH-SERVICE-COMPLETE.md)
- **Swagger UI**: http://localhost:9081/api/v1/swagger-ui.html

---

**Happy Coding! 🎉**
