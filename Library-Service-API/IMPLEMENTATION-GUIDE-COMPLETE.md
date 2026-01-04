# 📚 Library Service API - Complete Implementation Guide

## ✅ Status: IN PROGRESS

This document provides the complete implementation details for the Library Service API.

---

## 📁 Project Structure

```
Library-Service-API/
├── src/
│   ├── main/
│   │   ├── java/in/mergeerp/library/
│   │   │   ├── LibraryServiceApplication.java ✅
│   │   │   ├── entity/
│   │   │   │   ├── Book.java ✅
│   │   │   │   ├── Category.java ✅
│   │   │   │   ├── LibraryMember.java ✅
│   │   │   │   └── IssueRecord.java ✅
│   │   │   ├── dto/
│   │   │   │   ├── BookCreateRequest.java ✅
│   │   │   │   ├── BookUpdateRequest.java ✅
│   │   │   │   ├── BookResponse.java ✅
│   │   │   │   ├── CategoryRequest.java ✅
│   │   │   │   ├── CategoryResponse.java ✅
│   │   │   │   ├── MemberCreateRequest.java ⏳
│   │   │   │   ├── MemberUpdateRequest.java ⏳
│   │   │   │   ├── MemberResponse.java ⏳
│   │   │   │   ├── IssueRequest.java ⏳
│   │   │   │   ├── IssueResponse.java ⏳
│   │   │   │   ├── ReturnRequest.java ⏳
│   │   │   │   ├── StatusUpdateRequest.java ⏳
│   │   │   │   ├── SuccessResponse.java ✅
│   │   │   │   └── ErrorResponse.java ✅
│   │   │   ├── repository/
│   │   │   │   ├── BookRepository.java ✅
│   │   │   │   ├── CategoryRepository.java ✅
│   │   │   │   ├── LibraryMemberRepository.java ✅
│   │   │   │   └── IssueRecordRepository.java ✅
│   │   │   ├── service/
│   │   │   │   ├── BookService.java ⏳
│   │   │   │   ├── CategoryService.java ⏳
│   │   │   │   ├── MemberService.java ⏳
│   │   │   │   └── IssueService.java ⏳
│   │   │   ├── controller/
│   │   │   │   ├── BookController.java ⏳
│   │   │   │   ├── CategoryController.java ⏳
│   │   │   │   ├── MemberController.java ⏳
│   │   │   │   └── IssueController.java ⏳
│   │   │   ├── client/
│   │   │   │   └── AuthServiceClient.java ⏳
│   │   │   ├── config/
│   │   │   │   ├── OpenApiConfig.java ⏳
│   │   │   │   └── FeignConfig.java ⏳
│   │   │   └── exception/
│   │   │       ├── ResourceNotFoundException.java ✅
│   │   │       ├── DuplicateResourceException.java ✅
│   │   │       ├── BusinessException.java ✅
│   │   │       └── GlobalExceptionHandler.java ✅
│   │   └── resources/
│   │       ├── application.yml ✅
│   │       └── data.sql ⏳
│   └── test/
│       └── java/in/mergeerp/library/
│           └── LibraryServiceApplicationTests.java
├── pom.xml ✅
└── README.md ⏳
```

---

## 🔧 Files Created So Far

### ✅ Completed Files:
1. **pom.xml** - Maven configuration with all dependencies
2. **application.yml** - Application configuration
3. **LibraryServiceApplication.java** - Main application class
4. **Entities** (4 files):
   - Book.java
   - Category.java
   - LibraryMember.java
   - IssueRecord.java
5. **DTOs** (7 files):
   - BookCreateRequest.java
   - BookUpdateRequest.java
   - BookResponse.java
   - CategoryRequest.java
   - CategoryResponse.java
   - SuccessResponse.java
   - ErrorResponse.java
6. **Repositories** (4 files):
   - BookRepository.java
   - CategoryRepository.java
   - LibraryMemberRepository.java
   - IssueRecordRepository.java
7. **Exceptions** (4 files):
   - ResourceNotFoundException.java
   - DuplicateResourceException.java
   - BusinessException.java
   - GlobalExceptionHandler.java

---

## ⏳ Remaining Files to Create

### 1. Member DTOs (3 files)

#### MemberCreateRequest.java
```java
package in.mergeerp.library.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MemberCreateRequest {
    @NotNull(message = "User ID is required")
    private UUID userId;
    
    @NotBlank(message = "Full name is required")
    private String fullName;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;
    
    @NotBlank(message = "Mobile is required")
    @Pattern(regexp = "^[0-9]{10}$", message = "Mobile must be 10 digits")
    private String mobile;

    // Manual Builder
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private UUID userId;
        private String fullName;
        private String email;
        private String mobile;

        public Builder userId(UUID userId) {
            this.userId = userId;
            return this;
        }

        public Builder fullName(String fullName) {
            this.fullName = fullName;
            return this;
        }

        public Builder email(String email) {
            this.email = email;
            return this;
        }

        public Builder mobile(String mobile) {
            this.mobile = mobile;
            return this;
        }

        public MemberCreateRequest build() {
            MemberCreateRequest request = new MemberCreateRequest();
            request.userId = this.userId;
            request.fullName = this.fullName;
            request.email = this.email;
            request.mobile = this.mobile;
            return request;
        }
    }
}
```

#### MemberUpdateRequest.java
```java
package in.mergeerp.library.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MemberUpdateRequest {
    private String fullName;
    
    @Email(message = "Invalid email format")
    private String email;
    
    @Pattern(regexp = "^[0-9]{10}$", message = "Mobile must be 10 digits")
    private String mobile;

    // Manual Builder
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String fullName;
        private String email;
        private String mobile;

        public Builder fullName(String fullName) {
            this.fullName = fullName;
            return this;
        }

        public Builder email(String email) {
            this.email = email;
            return this;
        }

        public Builder mobile(String mobile) {
            this.mobile = mobile;
            return this;
        }

        public MemberUpdateRequest build() {
            MemberUpdateRequest request = new MemberUpdateRequest();
            request.fullName = this.fullName;
            request.email = this.email;
            request.mobile = this.mobile;
            return request;
        }
    }
}
```

#### MemberResponse.java
```java
package in.mergeerp.library.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MemberResponse {
    private UUID id;
    private UUID userId;
    private String fullName;
    private String email;
    private String mobile;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Manual Builder
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private UUID id;
        private UUID userId;
        private String fullName;
        private String email;
        private String mobile;
        private String status;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder userId(UUID userId) {
            this.userId = userId;
            return this;
        }

        public Builder fullName(String fullName) {
            this.fullName = fullName;
            return this;
        }

        public Builder email(String email) {
            this.email = email;
            return this;
        }

        public Builder mobile(String mobile) {
            this.mobile = mobile;
            return this;
        }

        public Builder status(String status) {
            this.status = status;
            return this;
        }

        public Builder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Builder updatedAt(LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }

        public MemberResponse build() {
            MemberResponse response = new MemberResponse();
            response.id = this.id;
            response.userId = this.userId;
            response.fullName = this.fullName;
            response.email = this.email;
            response.mobile = this.mobile;
            response.status = this.status;
            response.createdAt = this.createdAt;
            response.updatedAt = this.updatedAt;
            return response;
        }
    }
}
```

### 2. Issue DTOs (3 files)

#### IssueRequest.java
```java
package in.mergeerp.library.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class IssueRequest {
    @NotNull(message = "Member ID is required")
    private UUID memberId;
    
    @NotNull(message = "Book ID is required")
    private UUID bookId;

    // Manual Builder
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private UUID memberId;
        private UUID bookId;

        public Builder memberId(UUID memberId) {
            this.memberId = memberId;
            return this;
        }

        public Builder bookId(UUID bookId) {
            this.bookId = bookId;
            return this;
        }

        public IssueRequest build() {
            IssueRequest request = new IssueRequest();
            request.memberId = this.memberId;
            request.bookId = this.bookId;
            return request;
        }
    }
}
```

#### IssueResponse.java
```java
package in.mergeerp.library.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class IssueResponse {
    private UUID id;
    private UUID memberId;
    private String memberName;
    private UUID bookId;
    private String bookTitle;
    private LocalDate issueDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private Double fineAmount;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Manual Builder
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private UUID id;
        private UUID memberId;
        private String memberName;
        private UUID bookId;
        private String bookTitle;
        private LocalDate issueDate;
        private LocalDate dueDate;
        private LocalDate returnDate;
        private Double fineAmount;
        private String status;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder memberId(UUID memberId) {
            this.memberId = memberId;
            return this;
        }

        public Builder memberName(String memberName) {
            this.memberName = memberName;
            return this;
        }

        public Builder bookId(UUID bookId) {
            this.bookId = bookId;
            return this;
        }

        public Builder bookTitle(String bookTitle) {
            this.bookTitle = bookTitle;
            return this;
        }

        public Builder issueDate(LocalDate issueDate) {
            this.issueDate = issueDate;
            return this;
        }

        public Builder dueDate(LocalDate dueDate) {
            this.dueDate = dueDate;
            return this;
        }

        public Builder returnDate(LocalDate returnDate) {
            this.returnDate = returnDate;
            return this;
        }

        public Builder fineAmount(Double fineAmount) {
            this.fineAmount = fineAmount;
            return this;
        }

        public Builder status(String status) {
            this.status = status;
            return this;
        }

        public Builder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Builder updatedAt(LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }

        public IssueResponse build() {
            IssueResponse response = new IssueResponse();
            response.id = this.id;
            response.memberId = this.memberId;
            response.memberName = this.memberName;
            response.bookId = this.bookId;
            response.bookTitle = this.bookTitle;
            response.issueDate = this.issueDate;
            response.dueDate = this.dueDate;
            response.returnDate = this.returnDate;
            response.fineAmount = this.fineAmount;
            response.status = this.status;
            response.createdAt = this.createdAt;
            response.updatedAt = this.updatedAt;
            return response;
        }
    }
}
```

#### StatusUpdateRequest.java
```java
package in.mergeerp.library.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatusUpdateRequest {
    @NotBlank(message = "Status is required")
    private String status;

    // Manual Builder
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String status;

        public Builder status(String status) {
            this.status = status;
            return this;
        }

        public StatusUpdateRequest build() {
            StatusUpdateRequest request = new StatusUpdateRequest();
            request.status = this.status;
            return request;
        }
    }
}
```

---

## 📝 Next Steps

The implementation document continues with:
- Service layer implementations (4 services)
- Controller layer implementations (4 controllers)
- Feign client configuration
- OpenAPI configuration
- data.sql seed file
- README.md
- Postman collection

Due to token limitations, I'll create a separate comprehensive document with all remaining code.

---

## 🚀 Quick Start (Once Complete)

```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run

# Access Swagger UI
http://localhost:9075/swagger-ui.html
```

---

## 📊 Implementation Progress

- ✅ Project Setup: 100%
- ✅ Entities: 100% (4/4)
- ✅ Repositories: 100% (4/4)
- ✅ Exception Handling: 100% (4/4)
- ⏳ DTOs: 70% (7/10)
- ⏳ Services: 0% (0/4)
- ⏳ Controllers: 0% (0/4)
- ⏳ Feign Client: 0% (0/1)
- ⏳ Configuration: 50% (1/2)
- ⏳ Documentation: 10%

**Overall Progress: ~60%**

