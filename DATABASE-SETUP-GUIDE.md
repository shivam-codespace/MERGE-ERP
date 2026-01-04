# PostgreSQL Database Setup Guide

## Quick Setup

### 1. Install PostgreSQL
Download and install PostgreSQL 14 or higher from:
https://www.postgresql.org/download/

### 2. Create Database
```sql
-- Connect to PostgreSQL
psql -U postgres

-- Create the database
CREATE DATABASE erp_db;

-- Verify
\l
```

### 3. Configure Connection (Optional)
Default configuration in all services:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/erp_db
spring.datasource.username=postgres
spring.datasource.password=0000
```

To override, set environment variables:
```bash
set DB_URL=jdbc:postgresql://localhost:5432/erp_db
set DB_USER=postgres
set DB_PWD=your_password
```

### 4. Start Services
```bash
cd Backend
START-ALL-SERVICES.bat
```

Tables will be created automatically on first run.

## Database Schema

All 16 services share the same database (erp_db) with table isolation:
- Auth-Service: auth_* tables
- User-Service: user_* tables
- School-Service: school_* tables
- Teacher-Service: teacher_* tables
- Student-Service: student_* tables
- Parent-Service: parent_* tables
- Attendance-Service: attendance_* tables
- Exam-Service: exam_* tables
- Grades-Service: grades_* tables
- Fee-Service: fee_* tables
- Library-Service: library_* tables
- Assignment-Service: assignment_* tables
- Transport-Service: transport_* tables
- Document-Service: document_* tables
- Utils-Service: utils_* tables
- Notification-Service: notification_* tables

## Verification

### Check Database Connection
```bash
psql -U postgres -d erp_db
```

### List All Tables
```sql
\dt
```

### Check Service Health
```bash
curl http://localhost:9081/api/v1/actuator/health
```

## Troubleshooting

### Connection Refused
- Ensure PostgreSQL is running
- Check port 5432 is not blocked
- Verify credentials

### Database Does Not Exist
```sql
CREATE DATABASE erp_db;
```

### Permission Denied
```sql
GRANT ALL PRIVILEGES ON DATABASE erp_db TO postgres;
```

## Production Recommendations

1. **Change Default Password**
   ```sql
   ALTER USER postgres WITH PASSWORD 'strong_password';
   ```

2. **Create Dedicated User**
   ```sql
   CREATE USER erp_user WITH PASSWORD 'secure_password';
   GRANT ALL PRIVILEGES ON DATABASE erp_db TO erp_user;
   ```

3. **Enable SSL**
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/erp_db?ssl=true
   ```

4. **Connection Pooling**
   ```properties
   spring.datasource.hikari.maximum-pool-size=10
   spring.datasource.hikari.minimum-idle=5
   ```

## Backup & Restore

### Backup
```bash
pg_dump -U postgres erp_db > erp_db_backup.sql
```

### Restore
```bash
psql -U postgres erp_db < erp_db_backup.sql
```

---

**Note**: All services have been migrated from MySQL to PostgreSQL. No MySQL installation is required.
