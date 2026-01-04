# 🚀 Transport Service API - Quick Start Guide

## Get Started in 5 Minutes

### 1. Prerequisites ✅
- Java 17 installed
- PostgreSQL running
- Maven installed

### 2. Start the Service
```bash
cd Backend/Transport-Service-API
mvn spring-boot:run
```

### 3. Access Swagger UI
```
http://localhost:9083/api/v1/swagger-ui.html
```

### 4. Get JWT Token
Get a JWT token from Auth Service (Port 9070):
```bash
POST http://localhost:9070/api/v1/auth/login
{
  "username": "admin@school.com",
  "password": "password"
}
```

### 5. Test Endpoints

#### Add Vehicle
```bash
POST http://localhost:9083/api/v1/transport/vehicles
Authorization: Bearer YOUR_JWT_TOKEN
Content-Type: application/json

{
  "schoolId": "550e8400-e29b-41d4-a716-446655440000",
  "registrationNumber": "MH12AB1234",
  "vehicleType": "BUS",
  "capacity": 50,
  "driverName": "John Doe",
  "driverContact": "9876543210"
}
```

#### Create Route
```bash
POST http://localhost:9083/api/v1/transport/routes
Authorization: Bearer YOUR_JWT_TOKEN
Content-Type: application/json

{
  "schoolId": "550e8400-e29b-41d4-a716-446655440000",
  "routeName": "Morning Route 1",
  "vehicleId": "VEHICLE_UUID_FROM_ABOVE",
  "startLocation": "School Gate",
  "endLocation": "City Center",
  "pickUpPoints": [
    {"location": "Stop A", "time": "07:00"},
    {"location": "Stop B", "time": "07:15"},
    {"location": "Stop C", "time": "07:30"}
  ],
  "dropPoints": [
    {"location": "Stop C", "time": "15:00"},
    {"location": "Stop B", "time": "15:15"},
    {"location": "Stop A", "time": "15:30"}
  ]
}
```

#### Assign Student
```bash
POST http://localhost:9083/api/v1/transport/assignments
Authorization: Bearer YOUR_JWT_TOKEN
Content-Type: application/json

{
  "studentId": "STUDENT_UUID",
  "routeId": "ROUTE_UUID_FROM_ABOVE",
  "pickUpPoint": "Stop A",
  "dropPoint": "Stop A"
}
```

#### Get My Route (Student/Parent)
```bash
GET http://localhost:9083/api/v1/transport/assignments/my-route
Authorization: Bearer STUDENT_JWT_TOKEN
```

---

## 📊 Service Information

- **Port:** 9083
- **Context Path:** /api/v1
- **Database:** erp_db (PostgreSQL)
- **Swagger UI:** http://localhost:9083/api/v1/swagger-ui.html

---

## 🔑 Role Access

| Role | Can Do |
|------|--------|
| SUPER_ADMIN | Everything |
| SCHOOL_ADMIN | Manage own school's transport |
| TRANSPORT_MANAGER | Manage routes and assignments |
| TEACHER | Assign students, view routes |
| STUDENT | View own route |
| PARENT | View child's route |

---

## ✅ What's Working

- ✅ Vehicle management
- ✅ Route management with pick-up/drop points
- ✅ Student assignments with capacity validation
- ✅ "My Route" for students/parents
- ✅ JWT authentication
- ✅ Role-based access control
- ✅ Swagger documentation

---

## 🎯 Quick Test Checklist

- [ ] Service starts successfully
- [ ] Swagger UI accessible
- [ ] Can add vehicle
- [ ] Can create route
- [ ] Can assign student
- [ ] Capacity validation works
- [ ] Pick-up point validation works
- [ ] "My Route" returns data

---

**Status:** ✅ Ready to Use  
**Version:** 1.0.0
