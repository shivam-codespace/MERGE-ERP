# 🚀 Library Service API - Quick Start Guide

## Prerequisites Checklist

- [ ] Java 17 or higher installed
- [ ] Maven 3.6+ installed
- [ ] PostgreSQL 12+ running
- [ ] Database `erp_db` created
- [ ] Auth Service running on port 8080
- [ ] Eureka Server running on port 8761 (optional)

---

## 🏃 Quick Start (5 Minutes)

### Step 1: Database Setup (1 minute)

```sql
-- Connect to PostgreSQL
psql -U postgres

-- Create database (if not exists)
CREATE DATABASE erp_db;

-- Verify
\l
```

### Step 2: Build the Project (2 minutes)

```bash
# Navigate to project directory
cd Backend/Library-Service-API

# Clean and build
mvn clean install -DskipTests
```

### Step 3: Run the Application (1 minute)

```bash
# Start the service
mvn spring-boot:run
```

### Step 4: Verify Installation (1 minute)

Open your browser and check:

1. **Health Check**: http://localhost:9075/actuator/health
   - Should return: `{"status":"UP"}`

2. **Swagger UI**: http://localhost:9075/swagger-ui.html
   - Should show interactive API documentation

3. **Sample Data**: Check if sample data loaded
   ```bash
   # Test get all categories
   curl http://localhost:9075/api/categories
   ```

---

## 🧪 Quick Test with cURL

### Test 1: Get All Categories
```bash
curl http://localhost:9075/api/categories
```

**Expected**: List of 5 categories (Fiction, Science, History, Programming, Mathematics)

### Test 2: Get All Books
```bash
curl http://localhost:9075/api/books
```

**Expected**: List of 10 sample books

### Test 3: Search Books
```bash
curl "http://localhost:9075/api/books?title=clean"
```

**Expected**: Books with "clean" in title

### Test 4: Create a New Category
```bash
curl -X POST http://localhost:9075/api/categories \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Biography",
    "description": "Biographical books and memoirs"
  }'
```

**Expected**: 201 Created with category details

---

## 📮 Quick Test with Postman

### Import Collection
1. Open Postman
2. Click **Import**
3. Select `Library-Service-API.postman_collection.json`
4. Collection imported with 20+ requests

### Set Environment
1. Create new environment: "Library Service Local"
2. Add variable: `baseUrl = http://localhost:9075`
3. Save and select environment

### Run Tests
1. **Books** → **Get All Books** → Send
2. **Categories** → **Get All Categories** → Send
3. **Members** → **Get All Members** → Send
4. **Issues** → **Get All Issues** → Send

---

## 🔧 Configuration

### Default Configuration
```yaml
Server Port: 9075
Database: erp_db
DB User: postgres
DB Password: 0000
Auth Service: http://localhost:8080
Eureka: http://localhost:8761/eureka/
```

### Custom Configuration

Create `.env` file or set environment variables:

```bash
# Database
export DB_URL=jdbc:postgresql://localhost:5432/your_db
export DB_USER=your_username
export DB_PWD=your_password

# Services
export AUTH_SERVICE_URL=http://localhost:8080
export EUREKA_URL=http://localhost:8761/eureka/

# Run
mvn spring-boot:run
```

---

## 📊 Sample Data Overview

### Categories (5)
- Fiction
- Science  
- History
- Programming
- Mathematics

### Books (10)
- Clean Code (Programming)
- The Pragmatic Programmer (Programming)
- 1984 (Fiction)
- To Kill a Mockingbird (Fiction)
- A Brief History of Time (Science)
- The Art of War (History)
- Introduction to Algorithms (Programming)
- Calculus: Early Transcendentals (Mathematics)
- The Great Gatsby (Fiction)
- Sapiens (History)

### Members (5)
- John Doe (ACTIVE)
- Jane Smith (ACTIVE)
- Bob Johnson (ACTIVE)
- Alice Brown (ACTIVE)
- Charlie Wilson (BLOCKED)

### Issue Records (4)
- Various statuses for testing

---

## 🎯 Common Use Cases

### Use Case 1: Issue a Book

```bash
# Step 1: Get a book ID
curl http://localhost:9075/api/books | jq '.[0].id'

# Step 2: Get a member ID
curl http://localhost:9075/api/members | jq '.[0].id'

# Step 3: Issue the book
curl -X POST http://localhost:9075/api/issues \
  -H "Content-Type: application/json" \
  -d '{
    "memberId": "MEMBER_ID_HERE",
    "bookId": "BOOK_ID_HERE"
  }'
```

### Use Case 2: Return a Book

```bash
# Step 1: Get an active issue ID
curl "http://localhost:9075/api/issues?status=ISSUED" | jq '.[0].id'

# Step 2: Return the book
curl -X POST http://localhost:9075/api/issues/ISSUE_ID_HERE/return
```

### Use Case 3: Search Books by Author

```bash
curl "http://localhost:9075/api/books?author=martin"
```

### Use Case 4: Create a New Book

```bash
curl -X POST http://localhost:9075/api/books \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Design Patterns",
    "author": "Gang of Four",
    "isbn": "978-0201633610",
    "categoryId": "d0eebc99-9c0b-4ef8-bb6d-6bb9bd380a14",
    "publisher": "Addison-Wesley",
    "publishedDate": "1994-10-31",
    "availableCopies": 3,
    "totalCopies": 3
  }'
```

---

## 🐛 Troubleshooting

### Issue: Port 9075 already in use
```bash
# Find process using port
netstat -ano | findstr :9075  # Windows
lsof -i :9075                 # Linux/Mac

# Kill the process or change port in application.yml
```

### Issue: Database connection failed
```bash
# Check PostgreSQL is running
pg_isready

# Check database exists
psql -U postgres -l | grep erp_db

# Verify credentials in application.yml
```

### Issue: Auth Service not reachable
```bash
# Check Auth Service is running
curl http://localhost:8080/actuator/health

# If not running, start Auth Service first
# Or disable auth validation temporarily
```

### Issue: Sample data not loading
```bash
# Check logs for SQL errors
# Verify data.sql file exists in resources
# Check spring.sql.init.mode=always in application.yml
```

---

## 📚 API Documentation

### Swagger UI
**URL**: http://localhost:9075/swagger-ui.html

Features:
- Interactive API testing
- Request/Response examples
- Schema documentation
- Try-it-out functionality

### OpenAPI JSON
**URL**: http://localhost:9075/v3/api-docs

Use for:
- API client generation
- Integration with tools
- Documentation export

---

## 🔍 Monitoring

### Health Check
```bash
curl http://localhost:9075/actuator/health
```

### Application Info
```bash
curl http://localhost:9075/actuator/info
```

### Metrics
```bash
curl http://localhost:9075/actuator/metrics
```

---

## 📝 Logs

### View Logs
```bash
# Console output shows:
# - Application startup
# - SQL queries (formatted)
# - API requests/responses
# - Error stack traces
```

### Log Levels
- `in.mergeerp.library`: DEBUG
- `org.springframework.web`: INFO
- `org.hibernate.SQL`: DEBUG

---

## 🎓 Learning Resources

### Explore the Code
1. Start with `LibraryServiceApplication.java`
2. Check controllers for API endpoints
3. Review services for business logic
4. Examine repositories for data access
5. Study DTOs for request/response structure

### Test Scenarios
1. Create → Read → Update → Delete flow
2. Search and filtering
3. Status management
4. Issue and return workflow
5. Fine calculation

---

## ✅ Verification Checklist

After starting the service, verify:

- [ ] Application starts without errors
- [ ] Port 9075 is accessible
- [ ] Swagger UI loads successfully
- [ ] Health check returns UP
- [ ] Sample data is loaded (5 categories, 10 books)
- [ ] Can create a new category
- [ ] Can search books
- [ ] Can get book by ID
- [ ] Database tables are created

---

## 🚀 Next Steps

1. **Explore APIs**: Use Swagger UI to test all endpoints
2. **Import Postman**: Load the collection for comprehensive testing
3. **Read Documentation**: Check README.md for detailed info
4. **Customize**: Modify sample data or add new features
5. **Integrate**: Connect with other microservices

---

## 📞 Need Help?

### Documentation
- **README.md**: Complete setup guide
- **LIBRARY-SERVICE-COMPLETE-SUMMARY.md**: Implementation details
- **Swagger UI**: Interactive API docs

### Common Commands
```bash
# Build
mvn clean install

# Run
mvn spring-boot:run

# Run with custom profile
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Package
mvn package

# Run JAR
java -jar target/library-service-0.0.1-SNAPSHOT.jar
```

---

**🎉 You're all set! Happy coding!**

**Service URL**: http://localhost:9075
**Swagger UI**: http://localhost:9075/swagger-ui.html
**Port**: 9075
