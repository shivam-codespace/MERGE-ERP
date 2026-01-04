# 🚀 QUICK START - Backend Services

## ✅ All Fixes Applied - Ready to Run!

---

## 📋 Prerequisites

### 1. Install Required Software
- ✅ Java 17 or higher
- ✅ Maven 3.8+
- ✅ MySQL 8.0+
- ✅ PostgreSQL 14+

### 2. Start Databases

**MySQL:**
```cmd
# Start MySQL service
# Default: localhost:3306
# Username: root
# Password: root
```

**PostgreSQL:**
```sql
# Start PostgreSQL service
# Default: localhost:5432
# Username: postgres
# Password: 0000

# Create database
CREATE DATABASE erp_db;
```

---

## 🚀 Start All Services

### Option 1: Automated (Recommended)
```cmd
cd Backend
START-ALL-SERVICES.bat
```

Wait 2-3 minutes for all services to start.

### Option 2: Individual Services
```cmd
# Start in order:
cd Backend/Auth-Service && mvn spring-boot:run
cd Backend/User-Service-API && mvn spring-boot:run
cd Backend/School-Service-API && mvn spring-boot:run
# ... (see full list in START-ALL-SERVICES.bat)
```

---

## 🔍 Verify Services

### Health Checks
```cmd
curl http://localhost:9081/api/v1/actuator/health  # Auth
curl http://localhost:3002/api/v1/actuator/health  # User
curl http://localhost:3003/api/v1/actuator/health  # School
# ... (all services)
```

### Swagger UI
Open in browser:
- Auth: http://localhost:9081/api/v1/swagger-ui.html
- User: http://localhost:3002/api/v1/swagger-ui.html
- School: http://localhost:3003/api/v1/swagger-ui.html
- (See PORT-ALLOCATION.md for all URLs)

---

## 📊 Service Status

| Service | Port | Status |
|---------|------|--------|
| Auth-Service | 9081 | ✅ Ready |
| User-Service | 3002 | ✅ Ready |
| School-Service | 3003 | ✅ Ready |
| Teacher-Service | 3004 | ✅ Ready |
| Student-Service | 3005 | ✅ Ready |
| Parent-Service | 3006 | ✅ Ready |
| Attendance-Service | 3007 | ✅ Ready |
| Exam-Service | 3008 | ✅ Ready |
| Grades-Service | 3009 | ✅ Ready |
| Fee-Service | 3010 | ✅ Ready |
| Library-Service | 3011 | ✅ Ready |
| Assignment-Service | 3012 | ✅ Ready |
| Utils-Service | 3013 | ✅ Ready |
| Transport-Service | 3014 | ✅ Ready |
| Document-Service | 3015 | ✅ Ready |
| Notification-Service | 8087 | ✅ Ready |

---

## 🧪 Test Authentication

### 1. Register User
```bash
curl -X POST http://localhost:9081/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@school.com",
    "password": "admin123",
    "confirmPassword": "admin123",
    "firstName": "Admin",
    "lastName": "User",
    "role": "SCHOOL_ADMIN"
  }'
```

### 2. Login
```bash
curl -X POST http://localhost:9081/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@school.com",
    "password": "admin123"
  }'
```

---

## 📚 Documentation

- **PORT-ALLOCATION.md** - Complete port mapping
- **BACKEND-AUTO-FIX-COMPLETE.md** - All fixes applied
- **PHASE-1-BACKEND-VERIFICATION-COMPLETE.md** - Full verification report
- **README.md** - Comprehensive guide

---

## ❓ Troubleshooting

### Service won't start?
- Check if port is already in use
- Verify database is running
- Check logs in `Backend/logs/`

### Database connection error?
- Verify MySQL is running on port 3306
- Verify PostgreSQL is running on port 5432
- Check credentials (root/root for MySQL, postgres/0000 for PostgreSQL)

### Feign client error?
- Verify target service is running
- Check PORT-ALLOCATION.md for correct URLs

---

## ✅ Success!

If all services start successfully, you should see:
- ✅ 16 command windows open (one per service)
- ✅ No error messages in logs
- ✅ Swagger UI accessible for each service
- ✅ Health checks return "UP" status

**Your backend is now running and ready for frontend integration!**

---

**Last Updated:** December 2, 2024  
**Status:** ✅ All Services Ready  
**Next Step:** Integrate with frontend
