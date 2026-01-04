# 🚀 PAYMENT-SERVICE-API QUICK START

## ⚡ **5-MINUTE SETUP**

### Step 1: Configure Database (1 min)
```properties
# Edit: src/main/resources/application.properties

spring.datasource.url=jdbc:postgresql://localhost:5432/erp_db
spring.datasource.username=postgres
spring.datasource.password=your_password
```

### Step 2: Configure Payment Gateways (1 min)
```properties
# Razorpay
razorpay.key.id=rzp_test_your_key_id
razorpay.key.secret=your_key_secret
razorpay.webhook.secret=your_webhook_secret

# Stripe
stripe.api.key=sk_test_your_stripe_key
stripe.webhook.secret=whsec_your_webhook_secret

# Select default gateway
payment.gateway.default=RAZORPAY
```

### Step 3: Build & Run (3 min)
```bash
cd Backend/Payment-Service-API

# Build
mvn clean install

# Run
mvn spring-boot:run
```

### Step 4: Verify
```bash
# Health Check
curl http://localhost:9083/actuator/health

# Swagger UI
Open: http://localhost:9083/swagger-ui.html
```

---

## 🎯 **QUICK TEST**

### Test Subscription Payment
```bash
curl -X POST http://localhost:9083/api/v1/payment/subscription/create-order \
  -H "Content-Type: application/json" \
  -d '{
    "schoolId": "123e4567-e89b-12d3-a456-426614174000",
    "planType": "PREMIUM",
    "planAmount": 10000.00,
    "durationMonths": 12,
    "currency": "INR"
  }'
```

### Test Salary Payment
```bash
curl -X POST http://localhost:9083/api/v1/payment/salary/pay-one \
  -H "Content-Type: application/json" \
  -d '{
    "schoolId": "123e4567-e89b-12d3-a456-426614174000",
    "employeeId": "123e4567-e89b-12d3-a456-426614174001",
    "month": 12,
    "year": 2024,
    "basicSalary": 50000.00,
    "allowances": 5000.00,
    "deductions": 2000.00
  }'
```

### Test Fee Payment
```bash
curl -X POST http://localhost:9083/api/v1/payment/fees/create-order \
  -H "Content-Type: application/json" \
  -d '{
    "schoolId": "123e4567-e89b-12d3-a456-426614174000",
    "studentId": "123e4567-e89b-12d3-a456-426614174002",
    "parentId": "123e4567-e89b-12d3-a456-426614174003",
    "feeType": "TUITION",
    "totalAmount": 15000.00,
    "currency": "INR"
  }'
```

---

## 📊 **AVAILABLE ENDPOINTS**

### Subscription (4 endpoints)
- POST `/api/v1/payment/subscription/create-order`
- POST `/api/v1/payment/subscription/verify`
- GET `/api/v1/payment/subscription/history/{schoolId}`
- GET `/api/v1/payment/subscription/active/{schoolId}`

### Salary (5 endpoints)
- POST `/api/v1/payment/salary/pay-one`
- POST `/api/v1/payment/salary/pay-bulk`
- GET `/api/v1/payment/salary/history/{employeeId}`
- GET `/api/v1/payment/salary/list-pending`
- GET `/api/v1/payment/salary/{id}`

### Fees (5 endpoints)
- POST `/api/v1/payment/fees/create-order`
- POST `/api/v1/payment/fees/verify`
- GET `/api/v1/payment/fees/student/{studentId}`
- GET `/api/v1/payment/fees/invoice/{invoiceNumber}`
- GET `/api/v1/payment/fees/{id}`

---

## 🔧 **TROUBLESHOOTING**

### Service won't start?
```bash
# Check Java version
java -version  # Should be 17+

# Check port availability
netstat -ano | findstr :9083

# Check database connection
psql -h localhost -U postgres -d erp_db
```

### Payment gateway errors?
- Verify API keys are correct
- Check if keys are for test/live mode
- Ensure webhook secrets match

### Database errors?
- Verify PostgreSQL is running
- Check database exists: `erp_db`
- Verify credentials in application.properties

---

## 📚 **DOCUMENTATION**

- **Complete Guide**: `PAYMENT-SERVICE-100-PERCENT-COMPLETE.md`
- **Implementation Details**: `PAYMENT-SERVICE-COMPLETE-IMPLEMENTATION.md`
- **Swagger UI**: http://localhost:9083/swagger-ui.html

---

**Quick Start Guide**  
**Version**: 1.0.0  
**Status**: ✅ Ready to Use
