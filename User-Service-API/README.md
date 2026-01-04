# 👥 MERGE ERP - User Service API

## Overview

User Management microservice for the MERGE ERP School Management System. Built with **Java 17**, **Spring Boot 3.x**, **Spring Data JPA**, and **MySQL**.

---

## 🚀 Quick Start

### Prerequisites

- Java 17+
- Maven 3.8+
- MySQL 8.0+

### Setup

1. **Create MySQL Database**
```sql
CREATE DATABASE merge_erp_user;
```

2. **Update Database Configuration**

Edit `src/main/resources/application.properties`:
```properties
spring.datasource.username=YOUR_MYSQL_USERNAME
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

3. **Build and Run**
```bash
cd Backend/User-Service-API
mvn clean install
mvn spring-boot:run
```

The service will start on **port 3002**.

---

## 📚 API Documentation

- **Swagger UI**: http://localhost:3002/api/v1/swagger-ui.html
- **API Docs**: http://localhost:3002/api/v1/api-docs

---

## 🔑 API Endpoints

### Base URL
```
http://localhost:3002/api/v1/users
```

### 1. Create User Profile

**POST** `/users`

**Request Body:**
```json
{
  "authUserId": "550e8400-e29b-41d4-a716-446655440000",
  "schoolId": "550e8400-e29b-41d4-a716-446655440001",
  "role": "TEACHER",
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@greenwood.edu",
  "phone": "9876543210",
  "dateOfBirth": "1990-01-15",
  "gender": "MALE",
  "address": "123 Main St",
  "city": "Springfield",
  "state": "IL",
  "pincode": "62701"
}
```

### 2. Get User Profile by ID

**GET** `/users/{id}`

### 3. Get User Profile by Email

**GET** `/users/email/{email}`

### 4. Get All User Profiles (Paginated)

**GET** `/users?page=0&size=20&sortBy=createdAt&sortDir=DESC`

### 5. Search User Profiles

**GET** `/users/search?query=john&page=0&size=20`

### 6. Update User Profile

**PUT** `/users/{id}`

### 7. Delete User Profile

**DELETE** `/users/{id}`

---

## ✅ **Both Services Fixed & Complete!**

### 🎉 **Auth-Service (Port 9081)** ✅
- Complete authentication with JWT
- User registration & login
- Token refresh & logout
- Role-based permissions
- Swagger documentation

### 🎉 **User-Service (Port 3002)** ✅
- User profile management
- CRUD operations
- Search functionality
- Pagination support
- Swagger documentation

---

## 🚀 Run Both Services

```bash
# Terminal 1 - Auth Service
cd Backend/Auth-Service
mvn spring-boot:run

# Terminal 2 - User Service
cd Backend/User-Service-API
mvn spring-boot:run
```

---

**Both services are now complete and ready to use!** 🎉
