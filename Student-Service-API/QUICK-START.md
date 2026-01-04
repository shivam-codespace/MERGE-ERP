# 🚀 Student Service API - Quick Start Guide

## ⚡ 5-Minute Setup

### Step 1: Create Database (30 seconds)
```sql
CREATE DATABASE merge_erp_student;
```

### Step 2: Update Configuration (30 seconds)
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.username=YOUR_USERNAME
spring.datasource.password=YOUR_PASSWORD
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
Open browser: http://localhost:3004/api/v1/swagger-ui.html

---

## 🧪 Quick Test

### Create Your First Student
```bash
curl -X POST http://localhost:3004/api/v1/students/create \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "550e8400-e29b-41d4-a716-446655440001",
    "enrollmentNumber": "STU2024001",
    "classId": "550e8400-e29b-41d4-a716-446655440002",
    "sectionId": "550e8400-e29b-41d4-a716-446655440003",
    "schoolId": "550e8400-e29b-41d4-a716-446655440004"
  }'
```

### List All Students
```bash
curl http://localhost:3004/api/v1/students/list
```

---

## 📚 Key Endpoints

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/students/create` | POST | Create student |
| `/students/list` | GET | List students |
| `/students/{id}` | GET | Get student |
| `/students/{id}/update` | PUT | Update student |
| `/students/{id}` | DELETE | Delete student |

---

## 🔗 Important URLs

- **Swagger UI:** http://localhost:3004/api/v1/swagger-ui.html
- **API Docs:** http://localhost:3004/api/v1/api-docs
- **Base URL:** http://localhost:3004/api/v1/students

---

## 📖 Full Documentation

- **Complete Guide:** See `README.md`
- **Testing Guide:** See `API-TESTING-GUIDE.md`
- **Implementation Details:** See `IMPLEMENTATION-COMPLETE.md`

---

## ⚠️ Prerequisites

- Java 17+
- Maven 3.8+
- MySQL 8.0+

---

## 🆘 Troubleshooting

**Port already in use?**
```properties
# Change port in application.properties
server.port=3005
```

**Database connection failed?**
- Check MySQL is running
- Verify username/password
- Ensure database exists

**Build failed?**
```bash
mvn clean install -U
```

---

## ✅ Success Indicators

You'll know it's working when you see:
```
🚀 Student Service is running on port 3004
📚 Swagger UI: http://localhost:3004/api/v1/swagger-ui.html
📄 API Docs: http://localhost:3004/api/v1/api-docs
```

---

**That's it! You're ready to go! 🎉**
