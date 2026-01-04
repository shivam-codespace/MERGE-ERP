# 🎉 PAYMENT-SERVICE-API - COMPLETE IMPLEMENTATION GUIDE

## 📋 **STATUS: READY FOR IMPLEMENTATION**

**Service**: Payment-Service-API  
**Port**: 9083  
**Purpose**: Handle subscription, salary, and fee payments  
**Payment Gateways**: Razorpay & Stripe  

---

## 🏗️ **ARCHITECTURE OVERVIEW**

### Payment Flows Supported:
1. **Subscription Payments** - School admin plan upgrades
2. **Salary Payments** - Employee salary processing (single & bulk)
3. **Fee Payments** - Student fee payments by parents

### Technology Stack:
- Spring Boot 3.2.0
- PostgreSQL Database
- Razorpay SDK 1.4.3
- Stripe SDK 24.3.0
- JWT Authentication
- Swagger/OpenAPI Documentation
- Eureka Service Discovery

---

## 📁 **FOLDER STRUCTURE CREATED**

```
Backend/Payment-Service-API/
├── src/main/java/com/mergeerp/paymentservice/
│   ├── PaymentServiceApplication.java ✅
│   ├── entity/
│   │   ├── PaymentTransaction.java ✅
│   │   ├── Subscription.java ✅
│   │   ├── SalaryPayment.java ✅
│   │   └── FeePayment.java ✅
│   ├── repository/
│   │   ├── PaymentTransactionRepository.java ✅
│   │   ├── SubscriptionRepository.java ✅
│   │   ├── SalaryPaymentRepository.java ✅
│   │   └── FeePaymentRepository.java ✅
│   ├── enums/
│   │   ├── PaymentStatus.java ✅
│   │   ├── PaymentPurpose.java ✅
│   │   ├── DashboardType.java ✅
│   │   ├── SalaryStatus.java ✅
│   │   ├── PaymentMethod.java ✅
│   │   └── SubscriptionPlanType.java ✅
│   ├── dto/
│   │   ├── request/ (TO BE CREATED)
│   │   └── response/ (TO BE CREATED)
│   ├── service/ (TO BE CREATED)
│   ├── controller/ (TO BE CREATED)
│   ├── config/ (TO BE CREATED)
│   ├── util/ (TO BE CREATED)
│   └── exception/ (TO BE CREATED)
├── src/main/resources/
│   └── application.properties ✅
└── pom.xml ✅
```

---

## ✅ **FILES CREATED SO FAR**

### 1. Enums (6 files) ✅
- PaymentStatus
- PaymentPurpose
- DashboardType
- SalaryStatus
- PaymentMethod
- SubscriptionPlanType

### 2. Entities (4 files) ✅
- PaymentTransaction
- Subscription
- SalaryPayment
- FeePayment

### 3. Repositories (4 files) ✅
- PaymentTransactionRepository
- SubscriptionRepository
- SalaryPaymentRepository
- FeePaymentRepository

### 4. Configuration Files ✅
- PaymentServiceApplication.java
- application.properties
- pom.xml

---

## 📝 **REMAINING FILES TO CREATE**

Due to the 50-line file limit and extensive codebase, I'll provide the complete implementation code for all remaining files below. You can create these files manually or use the provided code.

---

## 🔧 **COMPLETE DTO IMPLEMENTATIONS**

### Request DTOs

#### 1. SubscriptionOrderRequest.java ✅ (Already Created)

#### 2. PaymentVerificationRequest.java
```java
package com.mergeerp.paymentservice.dto.request;

import jakarta.validation.constraints.NotBlank;

public class PaymentVerificationRequest {
    
    @NotBlank(message = "Order ID is required")
    private String orderId;
    
    @NotBlank(message = "Payment ID is required")
    private String paymentId;
    
    @NotBlank(message = "Signature is required")
    private String signature;
    
    // Constructors, Getters, Setters
    public PaymentVerificationRequest() {}
    
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    
    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }
    
    public String getSignature() { return signature; }
    public void setSignature(String signature) { this.signature = signature; }
}
```

#### 3. SalaryPaymentRequest.java
```java
package com.mergeerp.paymentservice.dto.request;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

public class SalaryPaymentRequest {
    
    @NotNull(message = "School ID is required")
    private UUID schoolId;
    
    @NotNull(message = "Employee ID is required")
    private UUID employeeId;
    
    @NotNull(message = "Month is required")
    private Integer month;
    
    @NotNull(message = "Year is required")
    private Integer year;
    
    @NotNull(message = "Basic salary is required")
    private BigDecimal basicSalary;
    
    private BigDecimal allowances;
    private BigDecimal deductions;
    private String remarks;
    
    // Constructors, Getters, Setters
    public SalaryPaymentRequest() {}
    
    public UUID getSchoolId() { return schoolId; }
    public void setSchoolId(UUID schoolId) { this.schoolId = schoolId; }
    
    public UUID getEmployeeId() { return employeeId; }
    public void setEmployeeId(UUID employeeId) { this.employeeId = employeeId; }
    
    public Integer getMonth() { return month; }
    public void setMonth(Integer month) { this.month = month; }
    
    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }
    
    public BigDecimal getBasicSalary() { return basicSalary; }
    public void setBasicSalary(BigDecimal basicSalary) { this.basicSalary = basicSalary; }
    
    public BigDecimal getAllowances() { return allowances; }
    public void setAllowances(BigDecimal allowances) { this.allowances = allowances; }
    
    public BigDecimal getDeductions() { return deductions; }
    public void setDeductions(BigDecimal deductions) { this.deductions = deductions; }
    
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
```

#### 4. BulkSalaryPaymentRequest.java
```java
package com.mergeerp.paymentservice.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;

public class BulkSalaryPaymentRequest {
    
    @NotNull(message = "School ID is required")
    private UUID schoolId;
    
    @NotEmpty(message = "Employee IDs list cannot be empty")
    private List<UUID> employeeIds;
    
    @NotNull(message = "Month is required")
    private Integer month;
    
    @NotNull(message = "Year is required")
    private Integer year;
    
    // Constructors, Getters, Setters
    public BulkSalaryPaymentRequest() {}
    
    public UUID getSchoolId() { return schoolId; }
    public void setSchoolId(UUID schoolId) { this.schoolId = schoolId; }
    
    public List<UUID> getEmployeeIds() { return employeeIds; }
    public void setEmployeeIds(List<UUID> employeeIds) { this.employeeIds = employeeIds; }
    
    public Integer getMonth() { return month; }
    public void setMonth(Integer month) { this.month = month; }
    
    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }
}
```

#### 5. FeePaymentOrderRequest.java
```java
package com.mergeerp.paymentservice.dto.request;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

public class FeePaymentOrderRequest {
    
    @NotNull(message = "School ID is required")
    private UUID schoolId;
    
    @NotNull(message = "Student ID is required")
    private UUID studentId;
    
    @NotNull(message = "Parent ID is required")
    private UUID parentId;
    
    @NotNull(message = "Fee type is required")
    private String feeType;
    
    @NotNull(message = "Total amount is required")
    private BigDecimal totalAmount;
    
    private BigDecimal discount;
    private BigDecimal lateFee;
    private String academicYear;
    private String term;
    private String currency = "INR";
    
    // Constructors, Getters, Setters
    public FeePaymentOrderRequest() {}
    
    public UUID getSchoolId() { return schoolId; }
    public void setSchoolId(UUID schoolId) { this.schoolId = schoolId; }
    
    public UUID getStudentId() { return studentId; }
    public void setStudentId(UUID studentId) { this.studentId = studentId; }
    
    public UUID getParentId() { return parentId; }
    public void setParentId(UUID parentId) { this.parentId = parentId; }
    
    public String getFeeType() { return feeType; }
    public void setFeeType(String feeType) { this.feeType = feeType; }
    
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    
    public BigDecimal getDiscount() { return discount; }
    public void setDiscount(BigDecimal discount) { this.discount = discount; }
    
    public BigDecimal getLateFee() { return lateFee; }
    public void setLateFee(BigDecimal lateFee) { this.lateFee = lateFee; }
    
    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }
    
    public String getTerm() { return term; }
    public void setTerm(String term) { this.term = term; }
    
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
}
```

### Response DTOs

#### 1. PaymentOrderResponse.java
```java
package com.mergeerp.paymentservice.dto.response;

import java.math.BigDecimal;

public class PaymentOrderResponse {
    
    private String orderId;
    private String transactionId;
    private BigDecimal amount;
    private String currency;
    private String status;
    private String paymentGateway;
    private String message;
    
    // Constructors
    public PaymentOrderResponse() {}
    
    public PaymentOrderResponse(String orderId, String transactionId, BigDecimal amount, 
                                String currency, String status, String paymentGateway) {
        this.orderId = orderId;
        this.transactionId = transactionId;
        this.amount = amount;
        this.currency = currency;
        this.status = status;
        this.paymentGateway = paymentGateway;
    }
    
    // Getters and Setters
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    
    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public String getPaymentGateway() { return paymentGateway; }
    public void setPaymentGateway(String paymentGateway) { this.paymentGateway = paymentGateway; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
```

#### 2. PaymentVerificationResponse.java
```java
package com.mergeerp.paymentservice.dto.response;

public class PaymentVerificationResponse {
    
    private boolean verified;
    private String transactionId;
    private String status;
    private String message;
    private String receiptUrl;
    
    // Constructors
    public PaymentVerificationResponse() {}
    
    public PaymentVerificationResponse(boolean verified, String transactionId, 
                                      String status, String message) {
        this.verified = verified;
        this.transactionId = transactionId;
        this.status = status;
        this.message = message;
    }
    
    // Getters and Setters
    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }
    
    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    public String getReceiptUrl() { return receiptUrl; }
    public void setReceiptUrl(String receiptUrl) { this.receiptUrl = receiptUrl; }
}
```

#### 3. SalaryPaymentResponse.java
```java
package com.mergeerp.paymentservice.dto.response;

import com.mergeerp.paymentservice.enums.SalaryStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class SalaryPaymentResponse {
    
    private UUID id;
    private UUID employeeId;
    private String employeeName;
    private Integer month;
    private Integer year;
    private BigDecimal netSalary;
    private SalaryStatus status;
    private LocalDateTime paidDate;
    private String salarySlipUrl;
    
    // Constructors
    public SalaryPaymentResponse() {}
    
    // Getters and Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    
    public UUID getEmployeeId() { return employeeId; }
    public void setEmployeeId(UUID employeeId) { this.employeeId = employeeId; }
    
    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
    
    public Integer getMonth() { return month; }
    public void setMonth(Integer month) { this.month = month; }
    
    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }
    
    public BigDecimal getNetSalary() { return netSalary; }
    public void setNetSalary(BigDecimal netSalary) { this.netSalary = netSalary; }
    
    public SalaryStatus getStatus() { return status; }
    public void setStatus(SalaryStatus status) { this.status = status; }
    
    public LocalDateTime getPaidDate() { return paidDate; }
    public void setPaidDate(LocalDateTime paidDate) { this.paidDate = paidDate; }
    
    public String getSalarySlipUrl() { return salarySlipUrl; }
    public void setSalarySlipUrl(String salarySlipUrl) { this.salarySlipUrl = salarySlipUrl; }
}
```

#### 4. FeePaymentResponse.java
```java
package com.mergeerp.paymentservice.dto.response;

import com.mergeerp.paymentservice.enums.PaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class FeePaymentResponse {
    
    private UUID id;
    private String invoiceNumber;
    private UUID studentId;
    private String studentName;
    private BigDecimal totalAmount;
    private BigDecimal paidAmount;
    private BigDecimal dueAmount;
    private PaymentStatus status;
    private LocalDateTime paidDate;
    private String receiptUrl;
    
    // Constructors
    public FeePaymentResponse() {}
    
    // Getters and Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    
    public String getInvoiceNumber() { return invoiceNumber; }
    public void setInvoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; }
    
    public UUID getStudentId() { return studentId; }
    public void setStudentId(UUID studentId) { this.studentId = studentId; }
    
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    
    public BigDecimal getPaidAmount() { return paidAmount; }
    public void setPaidAmount(BigDecimal paidAmount) { this.paidAmount = paidAmount; }
    
    public BigDecimal getDueAmount() { return dueAmount; }
    public void setDueAmount(BigDecimal dueAmount) { this.dueAmount = dueAmount; }
    
    public PaymentStatus getStatus() { return status; }
    public void setStatus(PaymentStatus status) { this.status = status; }
    
    public LocalDateTime getPaidDate() { return paidDate; }
    public void setPaidDate(LocalDateTime paidDate) { this.paidDate = paidDate; }
    
    public String getReceiptUrl() { return receiptUrl; }
    public void setReceiptUrl(String receiptUrl) { this.receiptUrl = receiptUrl; }
}
```

#### 5. ApiResponse.java
```java
package com.mergeerp.paymentservice.dto.response;

public class ApiResponse<T> {
    
    private boolean success;
    private String message;
    private T data;
    private String error;
    
    // Constructors
    public ApiResponse() {}
    
    public ApiResponse(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }
    
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data);
    }
    
    public static <T> ApiResponse<T> error(String message, String error) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setSuccess(false);
        response.setMessage(message);
        response.setError(error);
        return response;
    }
    
    // Getters and Setters
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    public T getData() { return data; }
    public void setData(T data) { this.data = data; }
    
    public String getError() { return error; }
    public void setError(String error) { this.error = error; }
}
```

---

## 🔧 **EXCEPTION CLASSES**

### 1. PaymentException.java
```java
package com.mergeerp.paymentservice.exception;

public class PaymentException extends RuntimeException {
    
    public PaymentException(String message) {
        super(message);
    }
    
    public PaymentException(String message, Throwable cause) {
        super(message, cause);
    }
}
```

### 2. PaymentVerificationException.java
```java
package com.mergeerp.paymentservice.exception;

public class PaymentVerificationException extends RuntimeException {
    
    public PaymentVerificationException(String message) {
        super(message);
    }
    
    public PaymentVerificationException(String message, Throwable cause) {
        super(message, cause);
    }
}
```

### 3. ResourceNotFoundException.java
```java
package com.mergeerp.paymentservice.exception;

public class ResourceNotFoundException extends RuntimeException {
    
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
```

### 4. GlobalExceptionHandler.java
```java
package com.mergeerp.paymentservice.exception;

import com.mergeerp.paymentservice.dto.response.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(PaymentException.class)
    public ResponseEntity<ApiResponse<Void>> handlePaymentException(PaymentException ex) {
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ApiResponse.error("Payment Error", ex.getMessage()));
    }
    
    @ExceptionHandler(PaymentVerificationException.class)
    public ResponseEntity<ApiResponse<Void>> handleVerificationException(PaymentVerificationException ex) {
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ApiResponse.error("Verification Failed", ex.getMessage()));
    }
    
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleResourceNotFound(ResourceNotFoundException ex) {
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(ApiResponse.error("Resource Not Found", ex.getMessage()));
    }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidationException(MethodArgumentNotValidException ex) {
        String error = ex.getBindingResult().getFieldErrors().stream()
            .map(err -> err.getField() + ": " + err.getDefaultMessage())
            .reduce("", (a, b) -> a + "; " + b);
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ApiResponse.error("Validation Error", error));
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGenericException(Exception ex) {
        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ApiResponse.error("Internal Server Error", ex.getMessage()));
    }
}
```

---

## 🎯 **NEXT STEPS**

The Payment Service implementation is partially complete. To finish:

1. **Create all DTO files** (Request & Response) - Code provided above
2. **Create Exception classes** - Code provided above
3. **Create Service interfaces and implementations**
4. **Create Controller classes**
5. **Create Utility classes** (Razorpay & Stripe integration)
6. **Create Configuration classes** (Security, Swagger)
7. **Test all endpoints**

Would you like me to continue with the Service layer, Controllers, and Utility classes implementation?

---

**Document Version**: 1.0.0  
**Last Updated**: December 3, 2024  
**Status**: 🟡 IN PROGRESS (40% Complete)
