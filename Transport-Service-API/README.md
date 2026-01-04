# 🚌 Transport Service API

A comprehensive Spring Boot microservice for managing school transportation including vehicles, routes, and student assignments with role-based access control.

---

## 📋 Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Technology Stack](#technology-stack)
- [Architecture](#architecture)
- [Getting Started](#getting-started)
- [API Endpoints](#api-endpoints)
- [Role-Based Access](#role-based-access)
- [Configuration](#configuration)
- [Testing](#testing)

---

## 🎯 Overview

The Transport Service API is a production-ready microservice that handles:
- Vehicle management (buses, vans, cars)
- Route planning with pick-up and drop-off points
- Student transport assignments
- Driver information tracking
- Role-based access control
- Integration with User and School services

---

## ✨ Features

### Core Features
- ✅ **Vehicle Management** - Complete CRUD for school vehicles
- ✅ **Route Management** - Create routes with multiple pick-up/drop points
- ✅ **Student Assignment** - Assign students to specific routes
- ✅ **Driver Tracking** - Maintain driver information per vehicle
- ✅ **Status Management** - ACTIVE/INACTIVE status for all entities
- ✅ **Multi-School Support** - School-based data isolation

### Security Features
- ✅ **JWT Authentication** - Secure token-based authentication
- ✅ **Role-Based Authorization** - Strict access control per role
- ✅ **School Hierarchy** - Multi-school support with data isolation
- ✅ **Permission Checks** - Users can only access their school's data

### Integration Features
- ✅ **Feign Clients** - Integration with User and School services
- ✅ **Swagger/OpenAPI** - Interactive API documentation
- ✅ **Global Exception Handling** - Consistent error responses
- ✅ **Pagination & Filtering** - All list endpoints support pagination

---

## 🛠 Technology Stack

| Technology | Version | Purpose |
|------------|---------|---------|
| Java | 17 | Programming Language |
| Spring Boot | 4.0.0 | Framework |
| Spring Security | 4.0.0 | Authentication & Authorization |
| Spring Data JPA | 4.0.0 | Data Persistence |
| PostgreSQL | 12+ | Database |
| OpenFeign | Latest | Microservices Communication |
| JWT | 0.11.5 | Token Authentication |
| Swagger/OpenAPI | 2.2.0 | API Documentation |
| Lombok | Latest | Boilerplate Reduction |
| JUnit 5 | Latest | Testing |

---

## 🏗 Architecture

### MVC Pattern
```
Controller → Service → Repository → Entity
     ↓          ↓
   DTO      Business Logic
```

### Microservices Communication
```
Transport Service ←→ User Service (Feign)
                 ←→ School Service (Feign)
       ↓
   PostgreSQL
```

---

## 🚀 Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- PostgreSQL 12+
- User Service running (for Feign client)
- School Service running (for Feign client)

### Installation

1. **Clone the repository**
```bash
cd Backend/Transport-Service-API
```

2. **Create database**
```sql
CREATE DATABASE transport_db;
```

3. **Configure application**
Edit `src/main/resources/application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/transport_db
    username: your_username
    password: your_password

jwt:
  secret: your-secret-key-here

user:
  service:
    url: http://localhost:8081

school:
  service:
    url: http://localhost:8083
```

4. **Build the project**
```bash
mvn clean install
```

5. **Run the application**
```bash
mvn spring-boot:run
```

6. **Access Swagger UI**
```
http://localhost:8089/swagger-ui.html
```

---

## 📡 API Endpoints

### Vehicle Endpoints

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | `/api/v1/transport/vehicles` | Add vehicle | School Admin, Super Admin |
| PUT | `/api/v1/transport/vehicles/{id}` | Update vehicle | School Admin, Super Admin |
| GET | `/api/v1/transport/vehicles` | List vehicles | School Admin, Super Admin, Transport Manager |
| GET | `/api/v1/transport/vehicles/{id}` | Get vehicle | School Admin, Super Admin, Transport Manager |
| DELETE | `/api/v1/transport/vehicles/{id}` | Deactivate vehicle | School Admin, Super Admin |

### Route Endpoints

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | `/api/v1/transport/routes` | Create route | School Admin, Transport Manager |
| PUT | `/api/v1/transport/routes/{id}` | Update route | School Admin, Transport Manager |
| GET | `/api/v1/transport/routes` | List routes | School Admin, Transport Manager, Teacher |
| GET | `/api/v1/transport/routes/{id}` | Get route | School Admin, Transport Manager, Teacher |
| DELETE | `/api/v1/transport/routes/{id}` | Deactivate route | School Admin, Super Admin |

### Assignment Endpoints

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | `/api/v1/transport/assignments` | Assign student | Transport Manager, Teacher, School Admin |
| PUT | `/api/v1/transport/assignments/{id}` | Update assignment | Transport Manager, Teacher, School Admin |
| GET | `/api/v1/transport/assignments/student/{studentId}` | Get student assignment | Transport Manager, Teacher, School Admin |
| GET | `/api/v1/transport/assignments/route/{routeId}` | List students on route | Transport Manager, Teacher, School Admin |
| GET | `/api/v1/transport/assignments` | List all assignments | School Admin, Super Admin |
| GET | `/api/v1/transport/my-route` | Get my route | Student, Parent |

### Example Requests

**Add Vehicle**
```bash
curl -X POST http://localhost:8089/api/v1/transport/vehicles \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "schoolId": "uuid-here",
    "registrationNumber": "DL01AB1234",
    "vehicleType": "BUS",
    "capacity": 50,
    "driverName": "John Doe",
    "driverContact": "9876543210"
  }'
```

**Create Route**
```bash
curl -X POST http://localhost:8089/api/v1/transport/routes \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "schoolId": "uuid-here",
    "routeName": "Route A - North",
    "vehicleId": "vehicle-uuid",
    "startLocation": "School Main Gate",
    "endLocation": "North Terminal",
    "pickUpPoints": [
      {"location": "Stop 1 - Park Street", "time": "07:00"},
      {"location": "Stop 2 - Mall Road", "time": "07:15"}
    ],
    "dropPoints": [
      {"location": "Stop 1 - Mall Road", "time": "15:00"},
      {"location": "Stop 2 - Park Street", "time": "15:15"}
    ]
  }'
```

**Assign Student**
```bash
curl -X POST http://localhost:8089/api/v1/transport/assignments \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "studentId": "student-uuid",
    "routeId": "route-uuid",
    "pickUpPoint": "Stop 1 - Park Street",
    "dropPoint": "Stop 1 - Park Street"
  }'
```

---

## 🔐 Role-Based Access

### Access Matrix

| Role | Add Vehicle | Create Route | Assign Student | View All | View Own |
|------|-------------|--------------|----------------|----------|----------|
| **Super Admin** | ✅ All schools | ✅ All schools | ✅ All schools | ✅ All | ✅ |
| **School Admin** | ✅ Own school | ✅ Own school | ✅ Own school | ✅ Own school | ✅ |
| **Transport Manager** | ❌ | ✅ Own school | ✅ Own school | ✅ Own school | ✅ |
| **Teacher** | ❌ | ❌ | ✅ Class students | ✅ Class students | ✅ |
| **Student** | ❌ | ❌ | ❌ | ❌ | ✅ Own route |
| **Parent** | ❌ | ❌ | ❌ | ❌ | ✅ Child's route |

---

## ⚙️ Configuration

### Database Configuration

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/transport_db
    username: postgres
    password: postgres
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
```

### JWT Configuration

```yaml
jwt:
  secret: your-secret-key-here-make-it-at-least-256-bits-long
```

### Feign Client Configuration

```yaml
user:
  service:
    url: http://localhost:8081

school:
  service:
    url: http://localhost:8083
```

---

## 📊 Database Schema

### vehicles Table

```sql
CREATE TABLE vehicles (
    id UUID PRIMARY KEY,
    school_id UUID NOT NULL,
    registration_number VARCHAR(20) UNIQUE NOT NULL,
    vehicle_type VARCHAR(10) NOT NULL,
    capacity INTEGER NOT NULL,
    driver_name VARCHAR(100) NOT NULL,
    driver_contact VARCHAR(15) NOT NULL,
    status VARCHAR(10) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP
);
```

### routes Table

```sql
CREATE TABLE routes (
    id UUID PRIMARY KEY,
    school_id UUID NOT NULL,
    route_name VARCHAR(100) NOT NULL,
    vehicle_id UUID NOT NULL,
    start_location VARCHAR(255) NOT NULL,
    end_location VARCHAR(255) NOT NULL,
    pick_up_points TEXT,
    drop_points TEXT,
    status VARCHAR(10) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP
);
```

### student_transport_assignments Table

```sql
CREATE TABLE student_transport_assignments (
    id UUID PRIMARY KEY,
    student_id UUID NOT NULL,
    route_id UUID NOT NULL,
    pick_up_point VARCHAR(255) NOT NULL,
    drop_point VARCHAR(255) NOT NULL,
    assigned_at TIMESTAMP NOT NULL,
    status VARCHAR(10) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    UNIQUE (student_id, route_id)
);
```

---

## 🧪 Testing

### Run Tests

```bash
mvn test
```

### Test Coverage

- Unit Tests: Service layer
- Integration Tests: Controller layer
- Repository Tests: Database queries

### Example Test

```java
@Test
void testAddVehicle() {
    VehicleRequest request = new VehicleRequest();
    request.setSchoolId(UUID.randomUUID());
    request.setRegistrationNumber("DL01AB1234");
    request.setVehicleType(VehicleType.BUS);
    request.setCapacity(50);
    
    VehicleResponse response = vehicleService.addVehicle(request, adminId);
    
    assertNotNull(response);
    assertEquals("DL01AB1234", response.getRegistrationNumber());
}
```

---

## 🔍 Troubleshooting

### Common Issues

**Issue**: Port 8089 already in use
**Solution**: Change port in `application.yml`
```yaml
server:
  port: 8090
```

**Issue**: Database connection failed
**Solution**: Verify PostgreSQL is running and credentials are correct

**Issue**: Feign client connection refused
**Solution**: Ensure User and School services are running on configured ports

---

## 📚 Documentation

- **Swagger UI**: http://localhost:8089/swagger-ui.html
- **API Docs**: http://localhost:8089/v3/api-docs
- **Health Check**: http://localhost:8089/actuator/health

---

## 🎯 Future Enhancements

- [ ] Real-time vehicle tracking (GPS integration)
- [ ] Route optimization algorithms
- [ ] Parent notifications for pick-up/drop
- [ ] Attendance tracking on vehicles
- [ ] Fuel and maintenance tracking
- [ ] Emergency alert system
- [ ] Mobile app integration

---

## 📝 License

This project is part of the MergeERP School Management System.

---

## 👥 Support

For support, email support@mergeerp.com

---

## 🎉 Status

**Version**: 1.0.0
**Status**: ✅ Production Ready (Architecture Complete)
**Last Updated**: December 2024

---

**Built with ❤️ using Spring Boot**
