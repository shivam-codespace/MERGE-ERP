# 💳 Payment-Service-API

## Overview

Complete payment processing service for MERGE ERP School Management System. Handles subscription payments, employee salary payments, and student fee payments with Razorpay and Stripe integration.

## Features

✅ **Subscription Payments** - School plan upgrades  
✅ **Salary Payments** - Single & bulk employee salary processing  
✅ **Fee Payments** - Student fee collection with invoicing  
✅ **Razorpay Integration** - Complete payment gateway support  
✅ **Stripe Integration** - Alternative payment gateway  
✅ **Transaction Logging** - Complete audit trail  
✅ **Payment Verification** - Signature validation  
✅ **Swagger Documentation** - Interactive API docs  

## Tech Stack

- **Framework**: Spring Boot 3.2.0
- **Database**: PostgreSQL
- **Payment Gateways**: Razorpay 1.4.3, Stripe 24.3.0
- **Service Discovery**: Eureka Client
- **Documentation**: SpringDoc OpenAPI 2.3.0
- **Security**: Spring Security + JWT

## Quick Start

```bash
# 1. Configure application.properties
# 2. Build
mvn clean install

# 3. Run
mvn spring-boot:run

# 4. Access
http://localhost:9083/swagger-ui.html
```

## API Endpoints

### Subscription
- `POST /api/v1/payment/subscription/create-order`
- `POST /api/v1/payment/subscription/verify`
- `GET /api/v1/payment/subscription/history/{schoolId}`

### Salary
- `POST /api/v1/payment/salary/pay-one`
- `POST /api/v1/payment/salary/pay-bulk`
- `GET /api/v1/payment/salary/history/{employeeId}`

### Fees
- `POST /api/v1/payment/fees/create-order`
- `POST /api/v1/payment/fees/verify`
- `GET /api/v1/payment/fees/student/{studentId}`

## Documentation

- **Quick Start**: [QUICK-START.md](QUICK-START.md)
- **Complete Guide**: [PAYMENT-SERVICE-100-PERCENT-COMPLETE.md](PAYMENT-SERVICE-100-PERCENT-COMPLETE.md)
- **Implementation**: [PAYMENT-SERVICE-COMPLETE-IMPLEMENTATION.md](PAYMENT-SERVICE-COMPLETE-IMPLEMENTATION.md)

## Configuration

```properties
# Server
server.port=9083

# Database
spring.datasource.url=jdbc:postgresql://localhost:5432/erp_db

# Razorpay
razorpay.key.id=your_key_id
razorpay.key.secret=your_key_secret

# Stripe
stripe.api.key=your_api_key

# Gateway Selection
payment.gateway.default=RAZORPAY
```

## Status

🟢 **Production Ready** - 100% Complete

## License

MIT License

## Support

For issues or questions, check the documentation or contact the development team.
