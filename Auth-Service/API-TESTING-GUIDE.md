# 🧪 Auth Service - API Testing Guide

## Quick Start

### Base URL
```
http://localhost:9081/api/v1
```

### No Authentication Required
All auth endpoints are public (no JWT token needed for registration/login)

---

## 📝 Auth APIs

### 1. Register User
```http
POST /api/v1/auth/register
Content-Type: application/json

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

**Response**: 201 Created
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
    "permissions": [
      "dashboard:view",
      "users:view",
      "users:create",
      "students:view",
      "attendance:mark"
    ]
  }
}
```

### 2. Login
```http
POST /api/v1/auth/login
Content-Type: application/json

{
  "email": "admin@greenwood.edu",
  "password": "password123",
  "rememberMe": false
}
```

**Response**: 200 OK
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
    "permissions": ["dashboard:view", "users:view"]
  }
}
```

### 3. Refresh Token
```http
POST /api/v1/auth/refresh-token
Content-Type: application/json

{
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

**Response**: 200 OK
```json
{
  "accessToken": "NEW_ACCESS_TOKEN",
  "refreshToken": "NEW_REFRESH_TOKEN",
  "expiresIn": 900000,
  "user": {...}
}
```

### 4. Logout
```http
POST /api/v1/auth/logout
Content-Type: application/json

{
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

**Response**: 200 OK
```
Logout successful
```

### 5. Get Current User
```http
GET /api/v1/auth/me
Authorization: Bearer YOUR_ACCESS_TOKEN
```

**Response**: 200 OK
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "email": "admin@greenwood.edu",
  "role": "ADMIN",
  "firstName": "John",
  "lastName": "Anderson",
  "avatarUrl": null,
  "schoolId": "550e8400-e29b-41d4-a716-446655440001",
  "permissions": ["dashboard:view", "users:view"],
  "isActive": true,
  "emailVerified": false
}
```

---

## 🧪 Testing Scenarios

### Scenario 1: Complete User Journey
1. POST /auth/register (create account)
2. POST /auth/login (login)
3. GET /auth/me (get profile)
4. POST /auth/refresh-token (refresh token)
5. POST /auth/logout (logout)

### Scenario 2: Role-Based Registration
1. Register SUPERADMIN
2. Register ADMIN (with schoolId)
3. Register TEACHER (with schoolId)
4. Register STUDENT (with schoolId)
5. Register PARENT (with schoolId)
6. Register ACCOUNTANT (with schoolId)
7. Register LIBRARIAN (with schoolId)

### Scenario 3: Token Lifecycle
1. Login (get tokens)
2. Use access token (valid for 15 minutes)
3. Wait for expiration
4. Refresh token (get new tokens)
5. Logout (revoke refresh token)
6. Try to use revoked token (should fail)

---

## ⚠️ Error Cases to Test

### 1. Registration Errors
- Email already exists → 409 Conflict
- Password mismatch → 400 Bad Request
- Invalid email format → 400 Bad Request
- Missing required fields → 400 Bad Request

### 2. Login Errors
- Invalid credentials → 401 Unauthorized
- Inactive account → 401 Unauthorized
- User not found → 401 Unauthorized

### 3. Token Errors
- Invalid refresh token → 401 Unauthorized
- Expired refresh token → 401 Unauthorized
- Revoked refresh token → 401 Unauthorized

### 4. Authorization Errors
- No token provided → 401 Unauthorized
- Invalid token format → 401 Unauthorized
- Expired access token → 401 Unauthorized

---

## 📊 User Roles & Permissions

### SUPERADMIN
```json
{
  "role": "SUPERADMIN",
  "permissions": ["*"]
}
```

### ADMIN
```json
{
  "role": "ADMIN",
  "permissions": [
    "dashboard:view",
    "users:view",
    "users:create",
    "users:edit",
    "students:view",
    "students:create",
    "students:edit",
    "students:delete",
    "attendance:view",
    "attendance:mark",
    "exams:view",
    "exams:create",
    "fees:view",
    "fees:collect",
    "reports:view",
    "settings:view"
  ]
}
```

### TEACHER
```json
{
  "role": "TEACHER",
  "permissions": [
    "dashboard:view",
    "students:view",
    "attendance:view",
    "attendance:mark",
    "exams:view",
    "exams:marks"
  ]
}
```

### STUDENT
```json
{
  "role": "STUDENT",
  "permissions": [
    "dashboard:view",
    "attendance:view",
    "exams:view",
    "fees:view"
  ]
}
```

### PARENT
```json
{
  "role": "PARENT",
  "permissions": [
    "dashboard:view",
    "attendance:view",
    "exams:view",
    "fees:view"
  ]
}
```

### ACCOUNTANT
```json
{
  "role": "ACCOUNTANT",
  "permissions": [
    "dashboard:view",
    "fees:view",
    "fees:collect",
    "reports:view"
  ]
}
```

### LIBRARIAN
```json
{
  "role": "LIBRARIAN",
  "permissions": [
    "dashboard:view",
    "library:view",
    "library:manage"
  ]
}
```

---

## 📊 Swagger UI

Access interactive API documentation:
```
http://localhost:9081/api/v1/swagger-ui.html
```

Features:
- Try out APIs directly
- See request/response schemas
- View all endpoints
- Test with different roles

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

1. **Save Tokens**: Store accessToken and refreshToken after login
2. **Token Expiration**: Access token expires in 15 minutes
3. **Refresh Before Expiry**: Refresh token before access token expires
4. **Logout**: Always logout to revoke refresh token
5. **Role Testing**: Test with different roles to verify permissions

---

## 🔐 JWT Token Structure

### Access Token Claims
```json
{
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "email": "admin@greenwood.edu",
  "role": "ADMIN",
  "schoolId": "550e8400-e29b-41d4-a716-446655440001",
  "permissions": ["dashboard:view", "users:view"],
  "sub": "admin@greenwood.edu",
  "iat": 1701518400,
  "exp": 1701519300
}
```

### Refresh Token Claims
```json
{
  "sub": "admin@greenwood.edu",
  "iat": 1701518400,
  "exp": 1702123200
}
```

