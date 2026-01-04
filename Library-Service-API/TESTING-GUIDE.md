# 🧪 Library Service API - Testing Guide

## 📋 Table of Contents
1. [Testing Overview](#testing-overview)
2. [Manual Testing](#manual-testing)
3. [Postman Testing](#postman-testing)
4. [cURL Testing](#curl-testing)
5. [Test Scenarios](#test-scenarios)
6. [Expected Results](#expected-results)

---

## 🎯 Testing Overview

### Test Coverage
- ✅ 21 API endpoints
- ✅ 4 main modules (Books, Categories, Members, Issues)
- ✅ CRUD operations
- ✅ Search and filtering
- ✅ Business rule validation
- ✅ Error handling

### Prerequisites
- [ ] Service running on port 9075
- [ ] Database connected and initialized
- [ ] Sample data loaded
- [ ] Auth Service running (for member creation)

---

## 🖱️ Manual Testing

### 1. Health Check

**URL**: http://localhost:9075/actuator/health

**Expected Response**:
```json
{
  "status": "UP"
}
```

### 2. Swagger UI

**URL**: http://localhost:9075/swagger-ui.html

**Verify**:
- [ ] Page loads successfully
- [ ] All 4 API groups visible (Books, Categories, Members, Issues)
- [ ] Can expand and view endpoints
- [ ] "Try it out" buttons work

### 3. API Documentation

**URL**: http://localhost:9075/v3/api-docs

**Verify**:
- [ ] JSON response with OpenAPI specification
- [ ] All endpoints documented

---

## 📮 Postman Testing

### Setup

1. **Import Collection**
   - Open Postman
   - Click Import
   - Select `Library-Service-API.postman_collection.json`
   - Collection imported successfully

2. **Create Environment**
   - Name: "Library Service Local"
   - Variables:
     ```
     baseUrl: http://localhost:9075
     bookId: (leave empty)
     categoryId: (leave empty)
     memberId: (leave empty)
     issueId: (leave empty)
     ```

3. **Select Environment**
   - Click environment dropdown
   - Select "Library Service Local"

### Test Execution Order

#### Phase 1: Categories (6 tests)

1. **Get All Categories**
   - Request: GET `/api/categories`
   - Expected: 200 OK, list of 5 categories
   - Save a `categoryId` for later tests

2. **Get Category by ID**
   - Request: GET `/api/categories/{categoryId}`
   - Expected: 200 OK, category details

3. **Create Category**
   - Request: POST `/api/categories`
   - Body:
     ```json
     {
       "name": "Biography",
       "description": "Biographical books and memoirs"
     }
     ```
   - Expected: 201 Created
   - Save new `categoryId`

4. **Update Category**
   - Request: PUT `/api/categories/{categoryId}`
   - Body:
     ```json
     {
       "name": "Biography - Updated",
       "description": "Updated description"
     }
     ```
   - Expected: 200 OK

5. **Update Category Status**
   - Request: PATCH `/api/categories/{categoryId}/status`
   - Body:
     ```json
     {
       "status": "INACTIVE"
     }
     ```
   - Expected: 200 OK

6. **Delete Category**
   - Request: DELETE `/api/categories/{categoryId}`
   - Expected: 200 OK

#### Phase 2: Books (7 tests)

1. **Get All Books**
   - Request: GET `/api/books?page=0&size=10`
   - Expected: 200 OK, list of 10 books
   - Save a `bookId` for later tests

2. **Search Books**
   - Request: GET `/api/books?title=clean&author=martin`
   - Expected: 200 OK, filtered results

3. **Get Book by ID**
   - Request: GET `/api/books/{bookId}`
   - Expected: 200 OK, book details

4. **Create Book**
   - Request: POST `/api/books`
   - Body:
     ```json
     {
       "title": "Clean Architecture",
       "author": "Robert C. Martin",
       "isbn": "978-0134494166",
       "categoryId": "d0eebc99-9c0b-4ef8-bb6d-6bb9bd380a14",
       "publisher": "Prentice Hall",
       "publishedDate": "2017-09-20",
       "availableCopies": 5,
       "totalCopies": 5
     }
     ```
   - Expected: 201 Created
   - Save new `bookId`

5. **Update Book**
   - Request: PUT `/api/books/{bookId}`
   - Body:
     ```json
     {
       "title": "Clean Architecture - Updated",
       "availableCopies": 3
     }
     ```
   - Expected: 200 OK

6. **Update Book Status**
   - Request: PATCH `/api/books/{bookId}/status`
   - Body:
     ```json
     {
       "status": "INACTIVE"
     }
     ```
   - Expected: 200 OK

7. **Delete Book**
   - Request: DELETE `/api/books/{bookId}`
   - Expected: 200 OK

#### Phase 3: Members (6 tests)

1. **Get All Members**
   - Request: GET `/api/members?page=0&size=10`
   - Expected: 200 OK, list of 5 members
   - Save a `memberId` for later tests

2. **Search Members**
   - Request: GET `/api/members?fullName=john&status=ACTIVE`
   - Expected: 200 OK, filtered results

3. **Get Member by ID**
   - Request: GET `/api/members/{memberId}`
   - Expected: 200 OK, member details

4. **Create Member** (Requires Auth Service)
   - Request: POST `/api/members`
   - Body:
     ```json
     {
       "userId": "b1eebc99-9c0b-4ef8-bb6d-6bb9bd380a27",
       "fullName": "John Doe",
       "email": "john.doe@example.com",
       "mobile": "1234567890"
     }
     ```
   - Expected: 201 Created (if user exists in auth-service)
   - Save new `memberId`

5. **Update Member**
   - Request: PUT `/api/members/{memberId}`
   - Body:
     ```json
     {
       "fullName": "John Doe Updated",
       "mobile": "9876543210"
     }
     ```
   - Expected: 200 OK

6. **Update Member Status**
   - Request: PATCH `/api/members/{memberId}/status`
   - Body:
     ```json
     {
       "status": "BLOCKED"
     }
     ```
   - Expected: 200 OK

#### Phase 4: Issues (5 tests)

1. **Get All Issues**
   - Request: GET `/api/issues?page=0&size=10`
   - Expected: 200 OK, list of issue records

2. **Search Issues**
   - Request: GET `/api/issues?status=ISSUED`
   - Expected: 200 OK, filtered results
   - Save an `issueId` with status ISSUED

3. **Get Issue by ID**
   - Request: GET `/api/issues/{issueId}`
   - Expected: 200 OK, issue details

4. **Issue Book**
   - Request: POST `/api/issues`
   - Body:
     ```json
     {
       "memberId": "a1eebc99-9c0b-4ef8-bb6d-6bb9bd380a26",
       "bookId": "f0eebc99-9c0b-4ef8-bb6d-6bb9bd380a16"
     }
     ```
   - Expected: 201 Created
   - Verify: Available copies decreased
   - Save new `issueId`

5. **Return Book**
   - Request: POST `/api/issues/{issueId}/return`
   - Expected: 200 OK
   - Verify: Available copies increased
   - Verify: Fine calculated if overdue

---

## 💻 cURL Testing

### Categories

#### Get All Categories
```bash
curl http://localhost:9075/api/categories
```

#### Create Category
```bash
curl -X POST http://localhost:9075/api/categories \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Biography",
    "description": "Biographical books and memoirs"
  }'
```

#### Update Category
```bash
curl -X PUT http://localhost:9075/api/categories/{categoryId} \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Biography - Updated",
    "description": "Updated description"
  }'
```

### Books

#### Get All Books
```bash
curl http://localhost:9075/api/books
```

#### Search Books
```bash
curl "http://localhost:9075/api/books?title=clean&author=martin"
```

#### Create Book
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

### Members

#### Get All Members
```bash
curl http://localhost:9075/api/members
```

#### Search Members
```bash
curl "http://localhost:9075/api/members?fullName=john&status=ACTIVE"
```

### Issues

#### Get All Issues
```bash
curl http://localhost:9075/api/issues
```

#### Issue Book
```bash
curl -X POST http://localhost:9075/api/issues \
  -H "Content-Type: application/json" \
  -d '{
    "memberId": "a1eebc99-9c0b-4ef8-bb6d-6bb9bd380a26",
    "bookId": "f0eebc99-9c0b-4ef8-bb6d-6bb9bd380a16"
  }'
```

#### Return Book
```bash
curl -X POST http://localhost:9075/api/issues/{issueId}/return
```

---

## 🎯 Test Scenarios

### Scenario 1: Complete Book Lifecycle

**Steps**:
1. Create a category
2. Create a book in that category
3. Search for the book
4. Update book details
5. Update book status to INACTIVE
6. Verify book not in active search
7. Delete the book

**Expected**: All operations succeed with proper status codes

### Scenario 2: Member Registration and Book Issue

**Steps**:
1. Create a member (requires auth-service)
2. Verify member is ACTIVE
3. Get an available book
4. Issue the book to the member
5. Verify available copies decreased
6. Get issue record details
7. Return the book
8. Verify available copies increased

**Expected**: Complete issue-return cycle works correctly

### Scenario 3: Overdue Fine Calculation

**Steps**:
1. Create an issue record (manually in DB with past due date)
2. Return the book via API
3. Verify fine is calculated
4. Verify status changed to OVERDUE

**Expected**: Fine = (days overdue) × ₹5

### Scenario 4: Validation Testing

**Test Invalid Inputs**:

1. **Create Book with Duplicate ISBN**
   ```bash
   curl -X POST http://localhost:9075/api/books \
     -H "Content-Type: application/json" \
     -d '{
       "title": "Test Book",
       "author": "Test Author",
       "isbn": "978-0132350884",
       "categoryId": "d0eebc99-9c0b-4ef8-bb6d-6bb9bd380a14",
       "publisher": "Test Publisher",
       "publishedDate": "2020-01-01",
       "availableCopies": 1,
       "totalCopies": 1
     }'
   ```
   **Expected**: 409 Conflict

2. **Create Book with Invalid Category**
   ```bash
   curl -X POST http://localhost:9075/api/books \
     -H "Content-Type: application/json" \
     -d '{
       "title": "Test Book",
       "author": "Test Author",
       "isbn": "978-1234567890",
       "categoryId": "00000000-0000-0000-0000-000000000000",
       "publisher": "Test Publisher",
       "publishedDate": "2020-01-01",
       "availableCopies": 1,
       "totalCopies": 1
     }'
   ```
   **Expected**: 404 Not Found

3. **Issue Book to Blocked Member**
   - First block a member
   - Try to issue a book
   **Expected**: 404 Not Found (active member not found)

4. **Issue Same Book Twice**
   - Issue a book to a member
   - Try to issue the same book again
   **Expected**: 400 Bad Request

### Scenario 5: Search and Filtering

**Test Search Functionality**:

1. **Search Books by Title**
   ```bash
   curl "http://localhost:9075/api/books?title=clean"
   ```

2. **Search Books by Author**
   ```bash
   curl "http://localhost:9075/api/books?author=martin"
   ```

3. **Search Books by Category**
   ```bash
   curl "http://localhost:9075/api/books?categoryId=d0eebc99-9c0b-4ef8-bb6d-6bb9bd380a14"
   ```

4. **Search Books by Status**
   ```bash
   curl "http://localhost:9075/api/books?status=ACTIVE"
   ```

5. **Combined Search**
   ```bash
   curl "http://localhost:9075/api/books?title=clean&author=martin&status=ACTIVE"
   ```

### Scenario 6: Pagination Testing

**Test Pagination**:

1. **First Page**
   ```bash
   curl "http://localhost:9075/api/books?page=0&size=5"
   ```

2. **Second Page**
   ```bash
   curl "http://localhost:9075/api/books?page=1&size=5"
   ```

3. **Verify**:
   - Total elements count
   - Total pages count
   - Current page number
   - Page size

---

## ✅ Expected Results

### Success Responses

#### 200 OK - Successful GET/PUT/PATCH
```json
{
  "timestamp": "2024-12-02T10:30:00",
  "status": 200,
  "message": "Operation successful",
  "data": { ... }
}
```

#### 201 Created - Successful POST
```json
{
  "timestamp": "2024-12-02T10:30:00",
  "status": 201,
  "message": "Resource created successfully",
  "data": { ... }
}
```

### Error Responses

#### 400 Bad Request - Validation Error
```json
{
  "timestamp": "2024-12-02T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "details": {
    "isbn": "ISBN is required",
    "title": "Title cannot be blank"
  }
}
```

#### 404 Not Found
```json
{
  "timestamp": "2024-12-02T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Resource not found with ID: xxx"
}
```

#### 409 Conflict - Duplicate Resource
```json
{
  "timestamp": "2024-12-02T10:30:00",
  "status": 409,
  "error": "Conflict",
  "message": "Resource already exists"
}
```

---

## 📊 Test Results Template

### Test Execution Report

| Test Case | Endpoint | Method | Status | Notes |
|-----------|----------|--------|--------|-------|
| Get All Categories | `/api/categories` | GET | ✅ | 5 categories returned |
| Create Category | `/api/categories` | POST | ✅ | Created successfully |
| Get All Books | `/api/books` | GET | ✅ | 10 books returned |
| Search Books | `/api/books?title=clean` | GET | ✅ | Filtered correctly |
| Create Book | `/api/books` | POST | ✅ | Created successfully |
| Issue Book | `/api/issues` | POST | ✅ | Copies decreased |
| Return Book | `/api/issues/{id}/return` | POST | ✅ | Copies increased |
| ... | ... | ... | ... | ... |

---

## 🐛 Troubleshooting

### Common Issues

1. **404 on all endpoints**
   - Check service is running: `curl http://localhost:9075/actuator/health`
   - Verify port 9075 is correct

2. **Sample data not loaded**
   - Check logs for SQL errors
   - Verify `spring.sql.init.mode=always` in application.yml
   - Check data.sql file exists

3. **Member creation fails**
   - Verify Auth Service is running
   - Check auth-service URL in configuration
   - Verify user ID exists in auth-service

4. **Database connection errors**
   - Check PostgreSQL is running
   - Verify database credentials
   - Check database `erp_db` exists

---

## ✅ Testing Checklist

### Pre-Testing
- [ ] Service running on port 9075
- [ ] Database connected
- [ ] Sample data loaded
- [ ] Postman collection imported
- [ ] Environment configured

### Core Functionality
- [ ] All GET endpoints return data
- [ ] All POST endpoints create resources
- [ ] All PUT endpoints update resources
- [ ] All PATCH endpoints update status
- [ ] All DELETE endpoints soft delete

### Business Rules
- [ ] ISBN uniqueness enforced
- [ ] Category name uniqueness enforced
- [ ] User ID uniqueness enforced
- [ ] Available copies managed correctly
- [ ] Fine calculation works
- [ ] Status transitions work

### Error Handling
- [ ] Validation errors return 400
- [ ] Not found errors return 404
- [ ] Duplicate errors return 409
- [ ] Error messages are clear

### Performance
- [ ] Pagination works correctly
- [ ] Search filters work
- [ ] Response times acceptable

---

## 🎉 Testing Complete!

Once all tests pass, the Library Service API is verified and ready for use!

**Next Steps**:
1. Document any issues found
2. Verify with stakeholders
3. Prepare for deployment
4. Set up monitoring

---

**Happy Testing! 🧪**
