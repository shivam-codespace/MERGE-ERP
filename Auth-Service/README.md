# 🔐 MERGE ERP - Auth Service API

## Overview

Authentication and Authorization microservice for the MERGE ERP School Management System. Built with **Java 17**, **Spring Boot 3.x**, **Spring Security**, **JWT**, and **MySQL**.

---

## 🚀 Quick Start

### Prerequisites

- Java 17+
- Maven 3.8+
- MySQL 8.0+

### Setup

1. **Create MySQL Database**
```sql
CREATE DATABASE merge_erp_auth;
```

2. **Update Database Configuration**

Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/merge_erp_auth
spring.datasource.username=your_username
spring.datasource.password=your_password
```

3. **Build and Run**
```bash
mvn clean install
mvn spring-boot:run
```

The service will start on **port 9081**.

---

## 📚 API Documentation

- **Swagger UI**: http://localhost:9081/api/v1/swagger-ui.html
- **API Docs**: http://localhost:9081/api/v1/api-docs

---

## 🔑 API Endpoints

### Base URL
```
http://localhost:9081/api/v1/auth
```

### 1. Register User

**POST** `/auth/register`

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
    "permissions": [
      "dashboard:view",
      "users:view",
      "users:create",
      "students:view",
      "students:create"
    ]
  }
}
```

---

### 2. Login

**POST** `/auth/login`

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

---

### 3. Refresh Token

**POST** `/auth/refresh-token`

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
  "user": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "email": "admin@greenwood.edu",
    "role": "ADMIN",
    "firstName": "John",
    "lastName": "Anderson"
  }
}
```

---

### 4. Logout

**POST** `/auth/logout`

**Request Body:**
```json
{
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

**Response (200 OK):**
```
Logout successful
```

---

### 5. Get Current User

**GET** `/auth/me`

**Headers:**
```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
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

## 👥 User Roles

| Role | Description | Default Permissions |
|------|-------------|---------------------|
| **SUPERADMIN** | System administrator | All permissions (*) |
| **ADMIN** | School administrator | Full school management |
| **TEACHER** | Teaching staff | Class management, attendance, grades |
| **STUDENT** | Student account | View own data |
| **PARENT** | Parent account | View child's data |
| **ACCOUNTANT** | Finance staff | Fee management, reports |
| **LIBRARIAN** | Library staff | Library management |

---

## 🔒 Role Hierarchy

```
SUPERADMIN
    ↓ can create
   ADMIN
    ↓ can create
TEACHER, STUDENT, PARENT, ACCOUNTANT, LIBRARIAN
```

---

## 🧪 Testing with cURL

### Register
```bash
curl -X POST http://localhost:9081/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@greenwood.edu",
    "password": "password123",
    "confirmPassword": "password123",
    "firstName": "John",
    "lastName": "Anderson",
    "role": "ADMIN"
  }'
```

### Login
```bash
curl -X POST http://localhost:9081/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@greenwood.edu",
    "password": "password123"
  }'
```

### Get Current User
```bash
curl -X GET http://localhost:9081/api/v1/auth/me \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

---

## 🛠️ Configuration

### JWT Settings

Edit `application.properties`:

```properties
# JWT Secret (Change in production!)
jwt.secret=5367566B59703373367639792F423F4528482B4D6251655468576D5A71347437

# Access Token Expiration (15 minutes)
jwt.access-token-expiration=900000

# Refresh Token Expiration (7 days)
jwt.refresh-token-expiration=604800000
```

---

## 📦 Project Structure

```
src/main/java/com/mergeerp/authservice/
├── client/                 # Feign clients
│   ├── dto/
│   ├── UserClient.java
│   └── UserClientFallback.java
├── config/                 # Configuration classes
│   └── OpenAPIConfig.java
├── controller/             # REST controllers
│   └── AuthController.java
├── dto/                    # Data Transfer Objects
│   ├── request/
│   │   ├── LoginRequest.java
│   │   ├── RegisterRequest.java
│   │   └── TokenRefreshRequest.java
│   └── response/
│       ├── AuthResponse.java
│       ├── MeResponse.java
│       └── UserDto.java
├── entity/                 # JPA entities
│   ├── AuthUser.java
│   ├── RefreshToken.java
│   └── UserRole.java
├── exception/              # Exception handling
│   ├── GlobalExceptionHandler.java
│   ├── ResourceAlreadyExistsException.java
│   ├── TokenInvalidException.java
│   └── UnauthorizedException.java
├── repository/             # JPA repositories
│   ├── AuthUserRepository.java
│   └── RefreshTokenRepository.java
├── security/               # Security configuration
│   ├── JwtAuthenticationFilter.java
│   ├── JwtTokenProvider.java
│   └── SecurityConfig.java
├── service/                # Business logic
│   ├── AuthService.java
│   └── impl/
│       ├── AuthServiceImpl.java
│       └── CustomUserDetailsService.java
└── AuthServiceApplication.java
```

---

## 🔐 Security Features

✅ **JWT-based authentication**  
✅ **BCrypt password hashing**  
✅ **Refresh token mechanism**  
✅ **Role-based access control (RBAC)**  
✅ **Permission-based authorization**  
✅ **Token expiration and revocation**  
✅ **Stateless session management**  

---

## 🚀 Deployment

### Build JAR
```bash
mvn clean package
```

### Run JAR
```bash
java -jar target/auth-service-1.0.0.jar
```

### Docker (Optional)
```dockerfile
FROM openjdk:17-jdk-slim
COPY target/auth-service-1.0.0.jar app.jar
EXPOSE 9081
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

---

## 📝 License

MIT License

---

## 👨‍💻 Author

MERGE ERP Team

---

**🎉 Auth Service is ready to use!**
