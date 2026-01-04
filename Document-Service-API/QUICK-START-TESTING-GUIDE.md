# 🚀 Document Service - Quick Start Testing Guide

## 📋 **Prerequisites**

1. ✅ PostgreSQL running on localhost:5432
2. ✅ Database `erp_db` created
3. ✅ Java 17 installed
4. ✅ Maven installed

---

## 🏃 **Quick Start**

### **Step 1: Start the Service**

```bash
cd Backend/Document-Service-API
mvn spring-boot:run
```

**Expected Output:**
```
🚀 Document Service is running on port 9084
📚 Swagger UI: http://localhost:9084/api/v1/swagger-ui.html
```

### **Step 2: Access Swagger UI**

Open your browser and navigate to:
```
http://localhost:9084/api/v1/swagger-ui.html
```

---

## 🧪 **Testing Scenarios**

### **Scenario 1: Teacher Uploads Assignment Document**

**Endpoint**: `POST /api/v1/documents`

**Headers**:
```
Authorization: Bearer <JWT_TOKEN>
Content-Type: multipart/form-data
```

**Form Data**:
```
title: "Mathematics Assignment 1"
description: "Chapter 1-3 exercises"
documentType: "ASSIGNMENT"
file: <select PDF file>
```

**Expected Response** (201 Created):
```json
{
  "success": true,
  "message": "Document uploaded successfully",
  "data": {
    "id": "uuid-here",
    "schoolId": "school-uuid",
    "uploadedById": "teacher-uuid",
    "title": "Mathematics Assignment 1",
    "description": "Chapter 1-3 exercises",
    "documentType": "ASSIGNMENT",
    "fileUrl": "uuid_filename.pdf",
    "fileName": "assignment.pdf",
    "fileType": "application/pdf",
    "fileSize": 245678,
    "status": "ACTIVE",
    "uploadedAt": "2024-12-02T20:00:00",
    "updatedAt": null
  },
  "timestamp": "2024-12-02T20:00:00Z"
}
```

**Audit Log Created**: UPLOAD action logged automatically

---

### **Scenario 2: Assign Document to Class**

**Endpoint**: `POST /api/v1/documents/assign`

**Headers**:
```
Authorization: Bearer <JWT_TOKEN>
Content-Type: application/json
```

**Request Body**:
```json
{
  "documentId": "document-uuid-from-step-1",
  "targetRole": "STUDENT",
  "targetClassId": "class-uuid",
  "targetStudentIds": [
    "student-uuid-1",
    "student-uuid-2",
    "student-uuid-3"
  ]
}
```

**Expected Response** (201 Created):
```json
{
  "success": true,
  "message": "Document assigned successfully",
  "data": {
    "id": "assignment-uuid",
    "documentId": "document-uuid",
    "targetRole": "STUDENT",
    "targetClassId": "class-uuid",
    "targetStudentIds": ["student-uuid-1", "student-uuid-2", "student-uuid-3"],
    "assignedAt": "2024-12-02T20:05:00",
    "status": "ACTIVE"
  },
  "timestamp": "2024-12-02T20:05:00Z"
}
```

---

### **Scenario 3: Student Views Assigned Documents**

**Endpoint**: `GET /api/v1/documents/assign/student/{studentId}`

**Headers**:
```
Authorization: Bearer <STUDENT_JWT_TOKEN>
```

**Expected Response** (200 OK):
```json
{
  "success": true,
  "message": "Operation successful",
  "data": [
    {
      "id": "assignment-uuid",
      "documentId": "document-uuid",
      "targetRole": "STUDENT",
      "targetClassId": "class-uuid",
      "targetStudentIds": ["student-uuid-1", "student-uuid-2"],
      "assignedAt": "2024-12-02T20:05:00",
      "status": "ACTIVE"
    }
  ],
  "timestamp": "2024-12-02T20:10:00Z"
}
```

---

### **Scenario 4: Student Downloads Document**

**Endpoint**: `GET /api/v1/documents/download/{documentId}`

**Headers**:
```
Authorization: Bearer <STUDENT_JWT_TOKEN>
```

**Expected Response**: File download with proper headers
```
Content-Type: application/octet-stream
Content-Disposition: attachment; filename="assignment.pdf"
```

**Audit Log Created**: DOWNLOAD action logged automatically

---

### **Scenario 5: Teacher Updates Document Metadata**

**Endpoint**: `PUT /api/v1/documents/{documentId}`

**Headers**:
```
Authorization: Bearer <TEACHER_JWT_TOKEN>
Content-Type: application/json
```

**Request Body**:
```json
{
  "title": "Mathematics Assignment 1 - Updated",
  "description": "Chapter 1-5 exercises (extended)",
  "documentType": "ASSIGNMENT"
}
```

**Expected Response** (200 OK):
```json
{
  "success": true,
  "message": "Document updated successfully",
  "data": {
    "id": "document-uuid",
    "title": "Mathematics Assignment 1 - Updated",
    "description": "Chapter 1-5 exercises (extended)",
    "documentType": "ASSIGNMENT",
    "updatedAt": "2024-12-02T20:15:00"
  },
  "timestamp": "2024-12-02T20:15:00Z"
}
```

**Audit Log Created**: UPDATE action logged automatically

---

### **Scenario 6: List All Documents with Filters**

**Endpoint**: `GET /api/v1/documents`

**Query Parameters**:
```
schoolId: school-uuid
documentType: ASSIGNMENT
status: ACTIVE
page: 0
size: 20
sortBy: uploadedAt
sortDir: DESC
```

**Expected Response** (200 OK):
```json
{
  "success": true,
  "message": "Operation successful",
  "data": {
    "content": [
      {
        "id": "document-uuid",
        "title": "Mathematics Assignment 1",
        "documentType": "ASSIGNMENT",
        "status": "ACTIVE",
        "uploadedAt": "2024-12-02T20:00:00"
      }
    ],
    "pageable": {
      "pageNumber": 0,
      "pageSize": 20
    },
    "totalElements": 1,
    "totalPages": 1
  },
  "timestamp": "2024-12-02T20:20:00Z"
}
```

---

### **Scenario 7: Admin Views Audit Logs**

**Endpoint**: `GET /api/v1/documents/audit`

**Query Parameters**:
```
documentId: document-uuid
page: 0
size: 20
```

**Headers**:
```
Authorization: Bearer <ADMIN_JWT_TOKEN>
```

**Expected Response** (200 OK):
```json
{
  "success": true,
  "message": "Operation successful",
  "data": {
    "content": [
      {
        "id": "audit-uuid-1",
        "documentId": "document-uuid",
        "userId": "teacher-uuid",
        "action": "UPLOAD",
        "actionAt": "2024-12-02T20:00:00"
      },
      {
        "id": "audit-uuid-2",
        "documentId": "document-uuid",
        "userId": "student-uuid",
        "action": "DOWNLOAD",
        "actionAt": "2024-12-02T20:10:00"
      },
      {
        "id": "audit-uuid-3",
        "documentId": "document-uuid",
        "userId": "teacher-uuid",
        "action": "UPDATE",
        "actionAt": "2024-12-02T20:15:00"
      }
    ],
    "totalElements": 3
  },
  "timestamp": "2024-12-02T20:25:00Z"
}
```

---

### **Scenario 8: Teacher Deletes Document (Soft Delete)**

**Endpoint**: `DELETE /api/v1/documents/{documentId}`

**Headers**:
```
Authorization: Bearer <TEACHER_JWT_TOKEN>
```

**Expected Response** (200 OK):
```json
{
  "success": true,
  "message": "Document deleted successfully",
  "data": null,
  "timestamp": "2024-12-02T20:30:00Z"
}
```

**Result**: Document status changed to INACTIVE

**Audit Log Created**: DELETE action logged automatically

---

## ❌ **Error Scenarios**

### **Error 1: Unauthorized Update Attempt**

**Scenario**: Student tries to update a document

**Expected Response** (403 Forbidden):
```json
{
  "timestamp": "2024-12-02T20:35:00Z",
  "status": 403,
  "error": "Forbidden",
  "message": "Access Denied",
  "path": "/api/v1/documents/uuid"
}
```

---

### **Error 2: File Too Large**

**Scenario**: Upload file larger than 10MB

**Expected Response** (413 Payload Too Large):
```json
{
  "timestamp": "2024-12-02T20:40:00Z",
  "status": 413,
  "error": "File Too Large",
  "message": "Maximum upload size exceeded",
  "path": "/api/v1/documents"
}
```

---

### **Error 3: Invalid File Type**

**Scenario**: Upload .exe file

**Expected Response** (500 Internal Server Error):
```json
{
  "timestamp": "2024-12-02T20:45:00Z",
  "status": 500,
  "error": "File Storage Error",
  "message": "File type not allowed: exe",
  "path": "/api/v1/documents"
}
```

---

### **Error 4: Document Not Found**

**Scenario**: Try to get non-existent document

**Expected Response** (404 Not Found):
```json
{
  "timestamp": "2024-12-02T20:50:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Document not found with ID: invalid-uuid",
  "path": "/api/v1/documents/invalid-uuid"
}
```

---

### **Error 5: Validation Error**

**Scenario**: Upload without title

**Expected Response** (400 Bad Request):
```json
{
  "title": "Title is required",
  "documentType": "Document type is required"
}
```

---

## 🔐 **JWT Token Format**

Your JWT token should contain these claims:

```json
{
  "sub": "username",
  "userId": "user-uuid",
  "role": "ROLE_TEACHER",
  "schoolId": "school-uuid",
  "exp": 1701547200
}
```

---

## 📊 **Database Verification**

After testing, verify data in PostgreSQL:

```sql
-- Check uploaded documents
SELECT * FROM documents;

-- Check assignments
SELECT * FROM document_assignments;

-- Check audit logs
SELECT * FROM document_audit_logs ORDER BY action_at DESC;

-- Check file storage
-- Files should be in: ./uploads/documents/
```

---

## 🎯 **Success Criteria**

✅ Service starts without errors  
✅ Swagger UI accessible  
✅ Can upload documents  
✅ Can assign documents  
✅ Can download documents  
✅ Can update metadata  
✅ Can soft delete documents  
✅ Audit logs created automatically  
✅ Role-based access working  
✅ File validation working  
✅ Error handling working  
✅ CORS working for frontend

---

## 🐛 **Troubleshooting**

### **Issue**: Service won't start
**Solution**: Check PostgreSQL is running and database exists

### **Issue**: File upload fails
**Solution**: Check `./uploads/documents` directory exists and has write permissions

### **Issue**: JWT validation fails
**Solution**: Verify JWT secret matches in application.yml

### **Issue**: CORS errors
**Solution**: Check CorsConfig allows your frontend origin

---

## 📞 **Support**

For issues or questions:
- Check logs in console
- Verify database connection
- Check file permissions
- Review Swagger documentation

---

**Happy Testing! 🎉**

