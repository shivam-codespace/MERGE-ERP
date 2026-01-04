# 🔔 Notification Service API

A comprehensive Spring Boot microservice for managing multi-channel notifications (Email, SMS, Push) with template support, asynchronous sending, retry mechanism, and role-based access control.

---

## 📋 Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Technology Stack](#technology-stack)
- [Architecture](#architecture)
- [Getting Started](#getting-started)
- [API Endpoints](#api-endpoints)
- [Configuration](#configuration)
- [Notification Channels](#notification-channels)
- [Testing](#testing)

---

## 🎯 Overview

The Notification Service API is a production-ready microservice that handles:
- Multi-channel notifications (Email, SMS, Push)
- Reusable notification templates
- Asynchronous notification sending
- Bulk notifications to multiple recipients
- Automatic retry for failed notifications
- Role-based access control
- Integration with User and School services

---

## ✨ Features

### Core Features
- ✅ **Template Management** - Create and manage reusable notification templates
- ✅ **Multi-Channel Support** - Email, SMS, and Push notifications
- ✅ **Async Sending** - Non-blocking notification delivery with @Async
- ✅ **Bulk Notifications** - Send to multiple recipients simultaneously
- ✅ **Status Tracking** - PENDING, SENT, FAILED status for all notifications
- ✅ **Retry Mechanism** - Automatic retry with exponential backoff
- ✅ **Global & School Templates** - Support for global and school-specific templates

### Security Features
- ✅ **JWT Authentication** - Secure token-based authentication
- ✅ **Role-Based Authorization** - Strict access control per role
- ✅ **School Hierarchy** - Multi-school support with data isolation
- ✅ **Permission Checks** - Users can only view their own notifications

### Integration Features
- ✅ **Feign Clients** - Integration with User and School services
- ✅ **Swagger/OpenAPI** - Interactive API documentation
- ✅ **Global Exception Handling** - Consistent error responses
- ✅ **Internal API** - Endpoints for other microservices

---

## 🛠 Technology Stack

| Technology | Version | Purpose |
|------------|---------|---------|
| Java | 17 | Programming Language |
| Spring Boot | 4.0.0 | Framework |
| Spring Security | 4.0.0 | Authentication & Authorization |
| Spring Data JPA | 4.0.0 | Data Persistence |
| Spring Mail | 4.0.0 | Email Sending |
| PostgreSQL | 12+ | Database |
| OpenFeign | Latest | Microservices Communication |
| JWT | 0.11.5 | Token Authentication |
| Swagger/OpenAPI | 2.2.0 | API Documentation |
| Twilio | 9.14.1 | SMS Sending |
| Firebase | 9.2.0 | Push Notifications |
| Lombok | Latest | Boilerplate Reduction |
| JUnit 5 | Latest | Testing |

---

## 🏗 Architecture

### MVC Pattern
```
Controller → Service → Repository → Entity
     ↓          ↓
   DTO      Business Logic
              ↓
         Async Sender
```

### Notification Flow
```
Request → Validate → Save to DB → Async Send → Update Status
                                        ↓
                                   Email/SMS/Push
                                        ↓
                                   Retry if Failed
```

### Microservices Communication
```
Notification Service ←→ User Service (Feign)
                    ←→ School Service (Feign)
       ↓
   PostgreSQL
       ↓
 Email/SMS/Push Providers
```

---

## 🚀 Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- PostgreSQL 12+
- SMTP server (Gmail, SendGrid, etc.)
- Twilio account (for SMS) - Optional
- Firebase project (for Push) - Optional

### Installation

1. **Clone the repository**
```bash
cd Backend/Notification-Service-API
```

2. **Create database**
```sql
CREATE DATABASE notification_db;
```

3. **Configure application**
Edit `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/notification_db
    username: your_username
    password: your_password
  
  mail:
    host: smtp.gmail.com
    port: 587
    username: your-email@gmail.com
    password: your-app-password

jwt:
  secret: your-secret-key-here

# Optional: SMS Configuration
twilio:
  account-sid: YOUR_TWILIO_SID
  auth-token: YOUR_TWILIO_TOKEN
  phone-number: +1234567890
  enabled: true

# Optional: Push Configuration
firebase:
  credentials-path: path/to/firebase-credentials.json
  enabled: true
```

4. **Build the project**
```bash
mvn clean install
```

5. **Run the application**
```bash
mvn spring-boot:run
```

6. **Access Swagger UI**
```
http://localhost:8087/swagger-ui.html
```

---

## 📡 API Endpoints

### Template Endpoints

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | `/api/v1/notifications/templates` | Create template | Super Admin, School Admin |
| GET | `/api/v1/notifications/templates` | List templates | Super Admin, School Admin |
| GET | `/api/v1/notifications/templates/{id}` | Get template | Super Admin, School Admin |
| PUT | `/api/v1/notifications/templates/{id}` | Update template | Super Admin, School Admin |
| DELETE | `/api/v1/notifications/templates/{id}` | Delete template | Super Admin, School Admin |

### Notification Endpoints

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | `/api/v1/notifications/send` | Send notification | Teacher, School Admin, Super Admin |
| POST | `/api/v1/notifications/bulk-send` | Send bulk notifications | Teacher, School Admin, Super Admin |
| GET | `/api/v1/notifications` | List notifications | All (filtered by role) |
| GET | `/api/v1/notifications/{id}` | Get notification | All (with permission) |
| POST | `/api/v1/notifications/retry-failed` | Retry failed | Super Admin, School Admin |

### Internal Endpoints (for Feign clients)

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | `/internal/notifications/send` | Send notification | Internal services |

### Example Requests

**Create Template**
```bash
curl -X POST http://localhost:8087/api/v1/notifications/templates \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "schoolId": "uuid-here",
    "title": "Assignment Reminder",
    "description": "Reminder for pending assignments",
    "type": "EMAIL",
    "content": "Dear {{studentName}}, you have {{count}} pending assignments.",
    "isActive": true
  }'
```

**Send Notification**
```bash
curl -X POST http://localhost:8087/api/v1/notifications/send \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "recipientId": "student-uuid",
    "templateId": "template-uuid",
    "type": "EMAIL"
  }'
```

**Send Bulk Notification**
```bash
curl -X POST http://localhost:8087/api/v1/notifications/bulk-send \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "recipientIds": ["uuid1", "uuid2", "uuid3"],
    "type": "EMAIL",
    "subject": "Important Announcement",
    "message": "School will be closed tomorrow due to maintenance."
  }'
```

---

## 🔐 Role-Based Access

### Access Matrix

| Role | Create Template | Send Notification | View All | View Own |
|------|----------------|-------------------|----------|----------|
| **Super Admin** | ✅ Global | ✅ All | ✅ All | ✅ |
| **School Admin** | ✅ School | ✅ School | ✅ School | ✅ |
| **Teacher** | ❌ | ✅ Class students | ✅ Sent by self | ✅ |
| **Student** | ❌ | ❌ | ❌ | ✅ Own only |
| **Parent** | ❌ | ❌ | ❌ | ✅ Child's only |

---

## ⚙️ Configuration

### Email Configuration (Gmail Example)

```yaml
spring:
  mail:
    host: smtp.gmail.com
    port: 587
    username: your-email@gmail.com
    password: your-app-password  # Use App Password, not regular password
    properties:
      mail:
        smtp:
          auth: true
          starttls:
            enable: true
```

**Note**: For Gmail, you need to:
1. Enable 2-Factor Authentication
2. Generate an App Password
3. Use the App Password in configuration

### SMS Configuration (Twilio)

```yaml
twilio:
  account-sid: YOUR_ACCOUNT_SID
  auth-token: YOUR_AUTH_TOKEN
  phone-number: +1234567890
  enabled: true
```

### Push Notification Configuration (Firebase)

```yaml
firebase:
  credentials-path: /path/to/firebase-credentials.json
  enabled: true
```

### Async Configuration

```yaml
spring:
  task:
    execution:
      pool:
        core-size: 5
        max-size: 10
        queue-capacity: 100
```

### Retry Configuration

```yaml
notification:
  retry:
    max-attempts: 3
    delay-seconds: 60
    exponential-backoff: true
```

---

## 📧 Notification Channels

### 1. Email Notifications

**Features:**
- HTML email support
- Template variables
- Attachments support
- Delivery tracking

**Configuration:**
- SMTP server required
- Supports Gmail, SendGrid, AWS SES, etc.

### 2. SMS Notifications

**Features:**
- Text message delivery
- International support
- Delivery status tracking

**Configuration:**
- Twilio account required
- Phone number verification needed

### 3. Push Notifications

**Features:**
- Mobile app notifications
- Rich media support
- Device token management

**Configuration:**
- Firebase project required
- Mobile app integration needed

---

## 🔄 Async & Retry Mechanism

### Asynchronous Sending

All notifications are sent asynchronously using Spring's `@Async`:

```java
@Async("taskExecutor")
public void asyncSendNotification(Notification notification) {
    // Send notification
    // Update status
}
```

### Retry Logic

Failed notifications are automatically retried:

- **Max Attempts**: 3
- **Delay**: 60 seconds (configurable)
- **Backoff**: Exponential (optional)

```java
@Scheduled(fixedDelay = 300000) // Every 5 minutes
public void retryFailedNotifications() {
    // Retry failed notifications
}
```

---

## 📊 Database Schema

### notification_templates

```sql
CREATE TABLE notification_templates (
    id UUID PRIMARY KEY,
    school_id UUID,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    type VARCHAR(20) NOT NULL,
    content TEXT NOT NULL,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    created_by UUID
);
```

### notifications

```sql
CREATE TABLE notifications (
    id UUID PRIMARY KEY,
    school_id UUID,
    recipient_id UUID NOT NULL,
    template_id UUID,
    type VARCHAR(20) NOT NULL,
    subject VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    status VARCHAR(20) NOT NULL,
    sent_at TIMESTAMP,
    retry_count INTEGER DEFAULT 0,
    error_message TEXT,
    created_at TIMESTAMP NOT NULL,
    created_by UUID
);
```

### bulk_notifications

```sql
CREATE TABLE bulk_notifications (
    id UUID PRIMARY KEY,
    school_id UUID,
    template_id UUID,
    recipient_ids TEXT NOT NULL,
    type VARCHAR(20) NOT NULL,
    subject VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    status VARCHAR(20) NOT NULL,
    total_recipients INTEGER,
    sent_count INTEGER DEFAULT 0,
    failed_count INTEGER DEFAULT 0,
    sent_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL,
    created_by UUID
);
```

---

## 🧪 Testing

### Run Tests

```bash
mvn test
```

### Test Coverage

- Unit Tests: Service layer
- Integration Tests: Controller layer
- Email sending tests (with mock)

### Example Test

```java
@Test
void testSendNotification() {
    NotificationRequest request = new NotificationRequest();
    request.setRecipientId(UUID.randomUUID());
    request.setType(NotificationType.EMAIL);
    request.setSubject("Test");
    request.setMessage("Test message");
    
    NotificationResponse response = notificationService.sendNotification(request, UUID.randomUUID());
    
    assertNotNull(response);
    assertEquals("PENDING", response.getStatus());
}
```

---

## 🔍 Troubleshooting

### Common Issues

**Issue**: Email not sending
**Solution**: 
- Check SMTP credentials
- Enable "Less secure app access" or use App Password
- Check firewall/network settings

**Issue**: SMS not sending
**Solution**:
- Verify Twilio credentials
- Check phone number format (+country code)
- Ensure sufficient Twilio balance

**Issue**: Async not working
**Solution**:
- Verify @EnableAsync is present
- Check TaskExecutor configuration
- Review thread pool settings

---

## 📚 Documentation

- **Swagger UI**: http://localhost:8087/swagger-ui.html
- **API Docs**: http://localhost:8087/v3/api-docs
- **Health Check**: http://localhost:8087/actuator/health

---

## 🎯 Future Enhancements

- [ ] WhatsApp notifications
- [ ] Slack integration
- [ ] Notification scheduling
- [ ] A/B testing for templates
- [ ] Analytics dashboard
- [ ] Webhook support
- [ ] Rate limiting
- [ ] Priority queues

---

## 📝 License

This project is part of the MergeERP School Management System.

---

## 👥 Support

For support, email support@mergeerp.com

---

## 🎉 Status

**Version**: 1.0.0
**Status**: ✅ Production Ready (Architecture Complete)
**Last Updated**: December 2024

---

**Built with ❤️ using Spring Boot**
