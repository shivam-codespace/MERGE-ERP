# 🏗️ Student Service API - Architecture Documentation

## 📐 System Architecture

### High-Level Architecture
```
┌─────────────────────────────────────────────────────────────┐
│                     MERGE ERP ECOSYSTEM                      │
├─────────────────────────────────────────────────────────────┤
│                                                               │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐   │
│  │   Auth   │  │   User   │  │  Parent  │  │  School  │   │
│  │ Service  │  │ Service  │  │ Service  │  │ Service  │   │
│  │ :9081    │  │ :3002    │  │  :TBD    │  │  :TBD    │   │
│  └────┬─────┘  └────┬─────┘  └────┬─────┘  └────┬─────┘   │
│       │             │              │              │          │
│       └─────────────┴──────────────┴──────────────┘          │
│                            │                                  │
│                            ▼                                  │
│                  ┌──────────────────┐                        │
│                  │  STUDENT SERVICE │                        │
│                  │     :3004        │                        │
│                  └──────────────────┘                        │
│                            │                                  │
│                            ▼                                  │
│                  ┌──────────────────┐                        │
│                  │  MySQL Database  │                        │
│                  │ merge_erp_student│                        │
│                  └──────────────────┘                        │
└─────────────────────────────────────────────────────────────┘
```

---

## 🔄 Request Flow

### 1. Create Student Flow
```
Client Request
     │
     ▼
┌─────────────────┐
│  Controller     │  ← Receives HTTP POST /students/create
│  @RestController│  ← Validates @Valid CreateStudentRequest
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│  Service Layer  │  ← Business logic validation
│  @Service       │  ← Check enrollment uniqueness
│                 │  ← Check user ID uniqueness
│                 │  ← Calculate academic year
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│  Repository     │  ← JPA save operation
│  @Repository    │  ← Database transaction
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│  MySQL Database │  ← INSERT INTO student_profiles
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│  Mapper         │  ← Entity → DTO conversion
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│  Response       │  ← ApiResponse wrapper
│  Wrapper        │  ← HTTP 201 Created
└─────────────────┘
```

---

## 🏛️ Layered Architecture

```
┌─────────────────────────────────────────────────────────┐
│                    PRESENTATION LAYER                    │
│  ┌────────────────────────────────────────────────┐    │
│  │         StudentController.java                  │    │
│  │  - 11 REST endpoints                           │    │
│  │  - Request validation                          │    │
│  │  - Response formatting                         │    │
│  │  - HTTP status codes                           │    │
│  └────────────────────────────────────────────────┘    │
└───────────────────────┬─────────────────────────────────┘
                        │
                        ▼
┌─────────────────────────────────────────────────────────┐
│                     SERVICE LAYER                        │
│  ┌────────────────────────────────────────────────┐    │
│  │         StudentServiceImpl.java                 │    │
│  │  - Business logic                              │    │
│  │  - Validation rules                            │    │
│  │  - Transaction management                      │    │
│  │  - Data transformation                         │    │
│  └────────────────────────────────────────────────┘    │
└───────────────────────┬─────────────────────────────────┘
                        │
                        ▼
┌─────────────────────────────────────────────────────────┐
│                   PERSISTENCE LAYER                      │
│  ┌────────────────────────────────────────────────┐    │
│  │      StudentProfileRepository.java              │    │
│  │  - CRUD operations                             │    │
│  │  - Custom queries                              │    │
│  │  - Pagination                                  │    │
│  │  - Search & filter                             │    │
│  └────────────────────────────────────────────────┘    │
└───────────────────────┬─────────────────────────────────┘
                        │
                        ▼
┌─────────────────────────────────────────────────────────┐
│                     DATA LAYER                           │
│  ┌────────────────────────────────────────────────┐    │
│  │         StudentProfile.java (Entity)            │    │
│  │  - JPA annotations                             │    │
│  │  - Database mapping                            │    │
│  │  - Relationships                               │    │
│  └────────────────────────────────────────────────┘    │
└───────────────────────┬─────────────────────────────────┘
                        │
                        ▼
┌─────────────────────────────────────────────────────────┐
│                   DATABASE LAYER                         │
│  ┌────────────────────────────────────────────────┐    │
│  │         MySQL - student_profiles table          │    │
│  │  - Physical storage                            │    │
│  │  - Indexes                                     │    │
│  │  - Constraints                                 │    │
│  └────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────┘
```

---

## 📦 Component Diagram

```
┌──────────────────────────────────────────────────────────┐
│                  Student Service API                      │
├──────────────────────────────────────────────────────────┤
│                                                           │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐     │
│  │   Config    │  │ Controller  │  │   Service   │     │
│  ├─────────────┤  ├─────────────┤  ├─────────────┤     │
│  │ OpenAPI     │  │  Student    │  │  Student    │     │
│  │ Config      │  │ Controller  │  │ Service     │     │
│  └─────────────┘  └──────┬──────┘  └──────┬──────┘     │
│                           │                 │             │
│  ┌─────────────┐         │                 │             │
│  │     DTO     │◄────────┴─────────────────┘             │
│  ├─────────────┤                                         │
│  │ Request     │                                         │
│  │ Response    │                                         │
│  └─────────────┘                                         │
│                                                           │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐     │
│  │  Exception  │  │   Mapper    │  │ Repository  │     │
│  ├─────────────┤  ├─────────────┤  ├─────────────┤     │
│  │   Global    │  │  Student    │  │  Student    │     │
│  │  Handler    │  │  Mapper     │  │ Profile Repo│     │
│  └─────────────┘  └─────────────┘  └──────┬──────┘     │
│                                             │             │
│  ┌─────────────┐                           │             │
│  │   Entity    │◄──────────────────────────┘             │
│  ├─────────────┤                                         │
│  │  Student    │                                         │
│  │  Profile    │                                         │
│  └─────────────┘                                         │
│                                                           │
└──────────────────────────────────────────────────────────┘
```

---

## 🔀 Data Flow Diagram

### Create Student Operation
```
┌─────────┐
│ Client  │
└────┬────┘
     │ POST /students/create
     │ {userId, enrollmentNumber, ...}
     ▼
┌─────────────────┐
│   Controller    │
│ - Validate JSON │
│ - Check format  │
└────┬────────────┘
     │ CreateStudentRequest
     ▼
┌─────────────────┐
│    Service      │
│ - Check unique  │
│ - Validate biz  │
│ - Set defaults  │
└────┬────────────┘
     │ StudentProfile entity
     ▼
┌─────────────────┐
│   Repository    │
│ - Save to DB    │
│ - Return saved  │
└────┬────────────┘
     │ Saved entity
     ▼
┌─────────────────┐
│     Mapper      │
│ - Entity → DTO  │
│ - Add details   │
└────┬────────────┘
     │ StudentResponse
     ▼
┌─────────────────┐
│   Controller    │
│ - Wrap response │
│ - Set status    │
└────┬────────────┘
     │ ApiResponse<StudentResponse>
     ▼
┌─────────┐
│ Client  │
└─────────┘
```

---

## 🗄️ Database Architecture

### Entity Relationship
```
┌─────────────────────┐
│   UserProfile       │
│   (User Service)    │
│  ┌──────────────┐   │
│  │ id (UUID)    │   │
│  │ name         │   │
│  │ email        │   │
│  └──────────────┘   │
└──────────┬──────────┘
           │ 1
           │
           │ references
           │
           ▼ 1
┌─────────────────────┐
│  StudentProfile     │
│  ┌──────────────┐   │
│  │ id (PK)      │   │
│  │ user_id (FK) │◄──┘
│  │ enrollment   │
│  │ class_id     │───┐
│  │ section_id   │   │
│  │ school_id    │───┼───┐
│  │ guardian_id  │───┼───┼───┐
│  │ roll_number  │   │   │   │
│  │ admission    │   │   │   │
│  │ academic_yr  │   │   │   │
│  └──────────────┘   │   │   │
└─────────────────────┘   │   │   │
                          │   │   │
                          │   │   │
         ┌────────────────┘   │   │
         │                    │   │
         ▼                    │   │
┌─────────────────────┐       │   │
│   ClassInfo         │       │   │
│   (School Service)  │       │   │
│  ┌──────────────┐   │       │   │
│  │ id (UUID)    │   │       │   │
│  │ name         │   │       │   │
│  └──────────────┘   │       │   │
└─────────────────────┘       │   │
                              │   │
         ┌────────────────────┘   │
         │                        │
         ▼                        │
┌─────────────────────┐           │
│   SchoolInfo        │           │
│   (School Service)  │           │
│  ┌──────────────┐   │           │
│  │ id (UUID)    │   │           │
│  │ name         │   │           │
│  └──────────────┘   │           │
└─────────────────────┘           │
                                  │
         ┌────────────────────────┘
         │
         ▼
┌─────────────────────┐
│   ParentProfile     │
│   (Parent Service)  │
│  ┌──────────────┐   │
│  │ id (UUID)    │   │
│  │ name         │   │
│  │ phone        │   │
│  └──────────────┘   │
└─────────────────────┘
```

### Database Indexes
```
student_profiles table
├── PRIMARY KEY (id)
├── UNIQUE INDEX (enrollment_number)
├── UNIQUE INDEX (user_id)
├── INDEX (school_id)        ← For school filtering
├── INDEX (class_id)         ← For class filtering
└── INDEX (guardian_id)      ← For parent queries
```

---

## 🔐 Security Architecture (Ready for Implementation)

```
┌─────────────────────────────────────────────────────────┐
│                    Client Request                        │
└───────────────────────┬─────────────────────────────────┘
                        │
                        ▼
┌─────────────────────────────────────────────────────────┐
│              JWT Authentication Filter                   │
│  - Validate token                                       │
│  - Extract user info                                    │
│  - Set security context                                 │
└───────────────────────┬─────────────────────────────────┘
                        │
                        ▼
┌─────────────────────────────────────────────────────────┐
│           Authorization Filter (RBAC)                    │
│  - Check user role                                      │
│  - Verify permissions                                   │
│  - Apply data filters                                   │
└───────────────────────┬─────────────────────────────────┘
                        │
                        ▼
┌─────────────────────────────────────────────────────────┐
│                  Controller Layer                        │
│  - Process request                                      │
│  - Apply business logic                                 │
└─────────────────────────────────────────────────────────┘
```

---

## 🔄 Integration Architecture

```
┌──────────────────────────────────────────────────────────┐
│                  Student Service                          │
└───────────────────────┬──────────────────────────────────┘
                        │
        ┌───────────────┼───────────────┐
        │               │               │
        ▼               ▼               ▼
┌──────────────┐ ┌──────────────┐ ┌──────────────┐
│ User Service │ │Parent Service│ │School Service│
│   (Feign)    │ │   (Feign)    │ │   (Feign)    │
├──────────────┤ ├──────────────┤ ├──────────────┤
│ Validate     │ │ Validate     │ │ Validate     │
│ user exists  │ │ guardian     │ │ class/school │
│              │ │ exists       │ │ exists       │
│ Fetch user   │ │              │ │              │
│ details      │ │ Fetch parent │ │ Fetch class  │
│              │ │ details      │ │ details      │
└──────────────┘ └──────────────┘ └──────────────┘
```

---

## 📊 Deployment Architecture

### Development Environment
```
┌─────────────────────────────────────────────────────────┐
│                  Developer Machine                       │
│                                                          │
│  ┌──────────────────────────────────────────────┐      │
│  │         Student Service                       │      │
│  │         localhost:3004                        │      │
│  └──────────────────┬───────────────────────────┘      │
│                     │                                    │
│  ┌──────────────────▼───────────────────────────┐      │
│  │         MySQL Database                        │      │
│  │         localhost:3306                        │      │
│  │         merge_erp_student                     │      │
│  └──────────────────────────────────────────────┘      │
└─────────────────────────────────────────────────────────┘
```

### Production Environment (Recommended)
```
┌─────────────────────────────────────────────────────────┐
│                    Load Balancer                         │
└───────────────────────┬─────────────────────────────────┘
                        │
        ┌───────────────┼───────────────┐
        │               │               │
        ▼               ▼               ▼
┌──────────────┐ ┌──────────────┐ ┌──────────────┐
│  Instance 1  │ │  Instance 2  │ │  Instance 3  │
│   :3004      │ │   :3004      │ │   :3004      │
└──────┬───────┘ └──────┬───────┘ └──────┬───────┘
       │                │                │
       └────────────────┼────────────────┘
                        │
                        ▼
┌─────────────────────────────────────────────────────────┐
│              MySQL Database Cluster                      │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐ │
│  │   Master     │  │   Slave 1    │  │   Slave 2    │ │
│  │   (Write)    │──│   (Read)     │  │   (Read)     │ │
│  └──────────────┘  └──────────────┘  └──────────────┘ │
└─────────────────────────────────────────────────────────┘
```

---

## 🔄 Caching Architecture (Recommended)

```
┌─────────────────────────────────────────────────────────┐
│                  Client Request                          │
└───────────────────────┬─────────────────────────────────┘
                        │
                        ▼
┌─────────────────────────────────────────────────────────┐
│                  Controller Layer                        │
└───────────────────────┬─────────────────────────────────┘
                        │
                        ▼
┌─────────────────────────────────────────────────────────┐
│                   Service Layer                          │
│                   @Cacheable                             │
└───────────────────────┬─────────────────────────────────┘
                        │
        ┌───────────────┴───────────────┐
        │                               │
        ▼                               ▼
┌──────────────┐              ┌──────────────┐
│ Redis Cache  │              │  Repository  │
│ (Fast Read)  │              │  (Database)  │
└──────────────┘              └──────────────┘
```

---

## 📈 Scalability Architecture

### Horizontal Scaling
```
                    ┌─────────────┐
                    │   Gateway   │
                    └──────┬──────┘
                           │
        ┌──────────────────┼──────────────────┐
        │                  │                  │
        ▼                  ▼                  ▼
┌──────────────┐   ┌──────────────┐   ┌──────────────┐
│  Student     │   │  Student     │   │  Student     │
│  Service 1   │   │  Service 2   │   │  Service N   │
└──────┬───────┘   └──────┬───────┘   └──────┬───────┘
       │                  │                  │
       └──────────────────┼──────────────────┘
                          │
                          ▼
                  ┌──────────────┐
                  │   Database   │
                  │   Cluster    │
                  └──────────────┘
```

---

## 🎯 Summary

### Architecture Highlights
- ✅ Clean layered architecture
- ✅ Separation of concerns
- ✅ RESTful design
- ✅ Microservice ready
- ✅ Scalable design
- ✅ Integration ready
- ✅ Security ready
- ✅ Caching ready

### Design Patterns Used
- ✅ MVC Pattern
- ✅ Repository Pattern
- ✅ Service Layer Pattern
- ✅ DTO Pattern
- ✅ Builder Pattern
- ✅ Dependency Injection
- ✅ Exception Handling Pattern

---

**Architecture Version:** 1.0.0  
**Last Updated:** December 2024  
**Status:** Production Ready
