# 📚 Library Service API

A comprehensive microservice for managing library operations including books, categories, members, and issue/return records.

## 🎯 Features

- **Book Management**: CRUD operations for books with ISBN validation
- **Category Management**: Organize books into categories
- **Member Management**: Register and manage library members with auth-service integration
- **Issue & Return**: Issue books to members and handle returns with automatic fine calculation
- **Search & Filtering**: Advanced search capabilities across all modules
- **Soft Delete**: Maintain data integrity with soft delete functionality
- **Status Management**: Activate/deactivate books, categories, and members
- **Swagger Documentation**: Interactive API documentation

## 🛠️ Technology Stack

- **Java**: 17
- **Spring Boot**: 4.0.0
- **Spring Cloud**: Netflix Eureka Client, OpenFeign
- **Database**: PostgreSQL
- **API Documentation**: Swagger/OpenAPI
- **Build Tool**: Maven

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.6+
- PostgreSQL 12+
- Auth Service running (for member validation)
- Eureka Server running (optional, for service discovery)

## 🚀 Getting Started

### 1. Clone the Repository

```bash
cd Backend/Library-Service-API
```

### 2. Configure Database

Update `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/erp_db
    username: postgres
    password: your_password
```

### 3. Configure Auth Service URL

Update `src/main/resources/application.yml`:

```yaml
auth-service:
  url: http://localhost:8080
```

### 4. Build the Project

```bash
mvn clean install
```

### 5. Run the Application

```bash
mvn spring-boot:run
```

The service will start on **port 9075**.

## 📡 API Endpoints

### Book Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/books` | Create a new book |
| GET | `/books` | Search books with filters |
| GET | `/books/{id}` | Get book by ID |
| PUT | `/books/{id}` | Update book |
| PATCH | `/books/{id}/status` | Update book status |
| DELETE | `/books/{id}` | Soft delete book |

### Category Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/categories` | Create a new category |
| GET | `/categories` | Get all categories |
| GET | `/categories/{id}` | Get category by ID |
| PUT | `/categories/{id}` | Update category |
| PATCH | `/categories/{id}/status` | Update category status |
| DELETE | `/categories/{id}` | Soft delete category |

### Member Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/members` | Create a new member |
| GET | `/members` | Search members with filters |
| GET | `/members/{id}` | Get member by ID |
| PUT | `/members/{id}` | Update member |
| PATCH | `/members/{id}/status` | Update member status |

### Issue & Return Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/issues` | Issue a book to a member |
| POST | `/issues/{id}/return` | Return an issued book |
| GET | `/issues` | Search issue records |
| GET | `/issues/{id}` | Get issue record by ID |

## 📖 API Documentation

Access Swagger UI at: **http://localhost:9075/swagger-ui.html**

## 🔍 Example Requests

### Create a Book

```bash
curl -X POST http://localhost:9075/books \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Clean Code",
    "author": "Robert C. Martin",
    "isbn": "978-0132350884",
    "categoryId": "d0eebc99-9c0b-4ef8-bb6d-6bb9bd380a14",
    "publisher": "Prentice Hall",
    "publishedDate": "2008-08-01",
    "availableCopies": 5,
    "totalCopies": 5
  }'
```

### Search Books

```bash
curl -X GET "http://localhost:9075/books?title=clean&author=martin&page=0&size=10"
```

### Create a Member

```bash
curl -X POST http://localhost:9075/members \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "user-uuid-from-auth-service",
    "fullName": "John Doe",
    "email": "john.doe@example.com",
    "mobile": "1234567890"
  }'
```

### Issue a Book

```bash
curl -X POST http://localhost:9075/issues \
  -H "Content-Type: application/json" \
  -d '{
    "memberId": "member-uuid",
    "bookId": "book-uuid"
  }'
```

### Return a Book

```bash
curl -X POST http://localhost:9075/issues/{issue-id}/return
```

## 🔐 Business Rules

### Book Management
- ISBN must be unique
- Available copies cannot exceed total copies
- Books can be soft deleted (status set to INACTIVE)

### Category Management
- Category name must be unique
- Cannot delete a category with associated books
- Categories can be activated/deactivated

### Member Management
- User ID must be validated via auth-service
- One member per user ID
- Members can have status: ACTIVE, INACTIVE, or BLOCKED

### Issue & Return
- Books can only be issued if available copies > 0
- Same book cannot be reissued to a member without returning
- Issue period: 14 days
- Fine calculation: ₹5 per day for overdue books
- Returning a book automatically updates available copies

## 🗄️ Database Schema

### Tables
- `books`: Book information
- `categories`: Book categories
- `library_members`: Library member records
- `issue_records`: Book issue and return records

### Key Constraints
- Unique ISBN for books
- Unique category names
- Unique user ID for members
- Foreign key relationships maintained

## 🔧 Configuration

### Application Properties

```yaml
spring:
  application:
    name: library-service
  datasource:
    url: jdbc:postgresql://localhost:5432/erp_db
    username: postgres
    password: 0000

server:
  port: 9075

eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/

auth-service:
  url: http://localhost:8080
```

## 🧪 Testing

### Run Tests

```bash
mvn test
```

### Test with Swagger

1. Navigate to http://localhost:9075/swagger-ui.html
2. Explore and test all endpoints interactively

## 📊 Sample Data

The application includes sample data for:
- 5 categories (Fiction, Science, History, Programming, Mathematics)
- 8 books across different categories

Sample data is automatically loaded on startup from `data.sql`.

## 🐛 Troubleshooting

### Port Already in Use
```bash
# Change port in application.yml
server:
  port: 9076
```

### Database Connection Issues
- Verify PostgreSQL is running
- Check database credentials
- Ensure database `erp_db` exists

### Auth Service Connection Failed
- Verify auth-service is running
- Check auth-service URL in configuration
- Feign client has fallback for graceful degradation

## 📝 Logging

Logs are configured at DEBUG level for the application:

```yaml
logging:
  level:
    in.mergeerp.library: DEBUG
```

## 🔄 Service Discovery

The service registers with Eureka Server for service discovery:

```yaml
eureka:
  client:
    register-with-eureka: true
    fetch-registry: true
```

## 🎯 Future Enhancements

- [ ] Book reservation system
- [ ] Email notifications for due dates
- [ ] Advanced reporting and analytics
- [ ] Book recommendations
- [ ] Digital library integration
- [ ] Mobile app support

## 📞 Support

For issues or questions, please contact the development team.

## 📄 License

Copyright © 2024 MergeERP. All rights reserved.

---

**Version**: 1.0.0  
**Last Updated**: December 2024  
**Status**: Production Ready ✅
