# 🚀 Library Service API - Deployment Guide

## 📋 Table of Contents
1. [Deployment Overview](#deployment-overview)
2. [Local Deployment](#local-deployment)
3. [Docker Deployment](#docker-deployment)
4. [Production Deployment](#production-deployment)
5. [Configuration Management](#configuration-management)
6. [Monitoring & Maintenance](#monitoring--maintenance)

---

## 🎯 Deployment Overview

### Deployment Options
- **Local Development**: Maven + Java
- **Docker**: Containerized deployment
- **Production**: Cloud deployment (AWS, Azure, GCP)

### Prerequisites
- Java 17+
- Maven 3.6+
- PostgreSQL 12+
- Docker (optional)
- Kubernetes (optional for production)

---

## 💻 Local Deployment

### Step 1: Environment Setup

#### 1.1 Install Java 17
```bash
# Verify Java installation
java -version

# Should show Java 17 or higher
```

#### 1.2 Install Maven
```bash
# Verify Maven installation
mvn -version

# Should show Maven 3.6+
```

#### 1.3 Install PostgreSQL
```bash
# Verify PostgreSQL installation
psql --version

# Should show PostgreSQL 12+
```

### Step 2: Database Setup

```sql
-- Connect to PostgreSQL
psql -U postgres

-- Create database
CREATE DATABASE erp_db;

-- Create user (optional)
CREATE USER library_user WITH PASSWORD 'secure_password';

-- Grant privileges
GRANT ALL PRIVILEGES ON DATABASE erp_db TO library_user;

-- Verify
\l
\q
```

### Step 3: Configuration

#### 3.1 Update application.yml

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/erp_db
    username: postgres
    password: your_password

auth-service:
  url: http://localhost:8080

eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
```

#### 3.2 Or Use Environment Variables

```bash
# Windows
set DB_URL=jdbc:postgresql://localhost:5432/erp_db
set DB_USER=postgres
set DB_PWD=your_password
set AUTH_SERVICE_URL=http://localhost:8080
set EUREKA_URL=http://localhost:8761/eureka/

# Linux/Mac
export DB_URL=jdbc:postgresql://localhost:5432/erp_db
export DB_USER=postgres
export DB_PWD=your_password
export AUTH_SERVICE_URL=http://localhost:8080
export EUREKA_URL=http://localhost:8761/eureka/
```

### Step 4: Build the Application

```bash
# Navigate to project directory
cd Backend/Library-Service-API

# Clean and build
mvn clean install

# Skip tests (optional)
mvn clean install -DskipTests
```

### Step 5: Run the Application

#### Option 1: Using Maven
```bash
mvn spring-boot:run
```

#### Option 2: Using JAR
```bash
java -jar target/library-service-0.0.1-SNAPSHOT.jar
```

#### Option 3: With Custom Profile
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### Step 6: Verify Deployment

```bash
# Health check
curl http://localhost:9075/actuator/health

# Expected: {"status":"UP"}

# Swagger UI
# Open: http://localhost:9075/swagger-ui.html

# Test API
curl http://localhost:9075/api/categories
```

---

## 🐳 Docker Deployment

### Step 1: Create Dockerfile

Create `Dockerfile` in project root:

```dockerfile
# Build stage
FROM maven:3.8.6-openjdk-17-slim AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Run stage
FROM openjdk:17-jdk-slim
WORKDIR /app
COPY --from=build /app/target/library-service-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 9075

ENTRYPOINT ["java", "-jar", "app.jar"]
```

### Step 2: Create docker-compose.yml

```yaml
version: '3.8'

services:
  postgres:
    image: postgres:13
    container_name: library-postgres
    environment:
      POSTGRES_DB: erp_db
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: postgres
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data
    networks:
      - library-network
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U postgres"]
      interval: 10s
      timeout: 5s
      retries: 5

  library-service:
    build: .
    container_name: library-service
    environment:
      DB_URL: jdbc:postgresql://postgres:5432/erp_db
      DB_USER: postgres
      DB_PWD: postgres
      AUTH_SERVICE_URL: http://auth-service:8080
      EUREKA_URL: http://eureka-server:8761/eureka/
    ports:
      - "9075:9075"
    depends_on:
      postgres:
        condition: service_healthy
    networks:
      - library-network
    restart: unless-stopped

volumes:
  postgres_data:

networks:
  library-network:
    driver: bridge
```

### Step 3: Build and Run

```bash
# Build and start all services
docker-compose up -d

# View logs
docker-compose logs -f library-service

# Stop services
docker-compose down

# Stop and remove volumes
docker-compose down -v
```

### Step 4: Verify Docker Deployment

```bash
# Check containers
docker ps

# Check logs
docker logs library-service

# Test API
curl http://localhost:9075/actuator/health
```

---

## 🌐 Production Deployment

### Option 1: AWS Deployment

#### 1.1 AWS RDS (Database)

```bash
# Create RDS PostgreSQL instance
aws rds create-db-instance \
  --db-instance-identifier library-db \
  --db-instance-class db.t3.micro \
  --engine postgres \
  --master-username admin \
  --master-user-password YourPassword123 \
  --allocated-storage 20

# Get endpoint
aws rds describe-db-instances \
  --db-instance-identifier library-db \
  --query 'DBInstances[0].Endpoint.Address'
```

#### 1.2 AWS ECS (Container Service)

```bash
# Create ECR repository
aws ecr create-repository --repository-name library-service

# Build and push Docker image
docker build -t library-service .
docker tag library-service:latest <account-id>.dkr.ecr.<region>.amazonaws.com/library-service:latest
docker push <account-id>.dkr.ecr.<region>.amazonaws.com/library-service:latest

# Create ECS task definition
# Create ECS service
```

#### 1.3 AWS Elastic Beanstalk

```bash
# Initialize EB
eb init -p docker library-service

# Create environment
eb create library-service-env

# Deploy
eb deploy

# Open application
eb open
```

### Option 2: Azure Deployment

#### 2.1 Azure Database for PostgreSQL

```bash
# Create resource group
az group create --name library-rg --location eastus

# Create PostgreSQL server
az postgres server create \
  --resource-group library-rg \
  --name library-db-server \
  --location eastus \
  --admin-user adminuser \
  --admin-password YourPassword123 \
  --sku-name B_Gen5_1

# Create database
az postgres db create \
  --resource-group library-rg \
  --server-name library-db-server \
  --name erp_db
```

#### 2.2 Azure Container Instances

```bash
# Build and push to ACR
az acr create --resource-group library-rg --name libraryacr --sku Basic
az acr build --registry libraryacr --image library-service:latest .

# Deploy container
az container create \
  --resource-group library-rg \
  --name library-service \
  --image libraryacr.azurecr.io/library-service:latest \
  --dns-name-label library-service \
  --ports 9075
```

### Option 3: Kubernetes Deployment

#### 3.1 Create Kubernetes Manifests

**deployment.yaml**:
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: library-service
spec:
  replicas: 3
  selector:
    matchLabels:
      app: library-service
  template:
    metadata:
      labels:
        app: library-service
    spec:
      containers:
      - name: library-service
        image: library-service:latest
        ports:
        - containerPort: 9075
        env:
        - name: DB_URL
          valueFrom:
            secretKeyRef:
              name: library-secrets
              key: db-url
        - name: DB_USER
          valueFrom:
            secretKeyRef:
              name: library-secrets
              key: db-user
        - name: DB_PWD
          valueFrom:
            secretKeyRef:
              name: library-secrets
              key: db-pwd
        livenessProbe:
          httpGet:
            path: /actuator/health
            port: 9075
          initialDelaySeconds: 60
          periodSeconds: 10
        readinessProbe:
          httpGet:
            path: /actuator/health
            port: 9075
          initialDelaySeconds: 30
          periodSeconds: 5
```

**service.yaml**:
```yaml
apiVersion: v1
kind: Service
metadata:
  name: library-service
spec:
  type: LoadBalancer
  ports:
  - port: 80
    targetPort: 9075
  selector:
    app: library-service
```

**secrets.yaml**:
```yaml
apiVersion: v1
kind: Secret
metadata:
  name: library-secrets
type: Opaque
stringData:
  db-url: jdbc:postgresql://postgres:5432/erp_db
  db-user: postgres
  db-pwd: postgres
```

#### 3.2 Deploy to Kubernetes

```bash
# Create secrets
kubectl apply -f secrets.yaml

# Deploy application
kubectl apply -f deployment.yaml
kubectl apply -f service.yaml

# Check status
kubectl get pods
kubectl get services

# View logs
kubectl logs -f deployment/library-service

# Scale
kubectl scale deployment library-service --replicas=5
```

---

## ⚙️ Configuration Management

### Environment-Specific Configurations

#### application-dev.yml (Development)
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/erp_db_dev
  jpa:
    show-sql: true
    hibernate:
      ddl-auto: update

logging:
  level:
    in.mergeerp.library: DEBUG
```

#### application-prod.yml (Production)
```yaml
spring:
  datasource:
    url: ${DB_URL}
  jpa:
    show-sql: false
    hibernate:
      ddl-auto: validate

logging:
  level:
    in.mergeerp.library: INFO
```

### Using Profiles

```bash
# Development
java -jar app.jar --spring.profiles.active=dev

# Production
java -jar app.jar --spring.profiles.active=prod
```

### External Configuration

#### Using Config Server
```yaml
spring:
  cloud:
    config:
      uri: http://config-server:8888
      name: library-service
      profile: prod
```

#### Using Environment Variables
```bash
# All configurations can be overridden via environment variables
export SPRING_DATASOURCE_URL=jdbc:postgresql://prod-db:5432/erp_db
export SPRING_DATASOURCE_USERNAME=prod_user
export SPRING_DATASOURCE_PASSWORD=prod_password
```

---

## 📊 Monitoring & Maintenance

### Health Checks

```bash
# Application health
curl http://localhost:9075/actuator/health

# Detailed health
curl http://localhost:9075/actuator/health/db
```

### Metrics

```bash
# All metrics
curl http://localhost:9075/actuator/metrics

# Specific metric
curl http://localhost:9075/actuator/metrics/jvm.memory.used
```

### Logging

#### Configure Log Aggregation

**logback-spring.xml**:
```xml
<configuration>
    <appender name="FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
        <file>logs/library-service.log</file>
        <rollingPolicy class="ch.qos.logback.core.rolling.TimeBasedRollingPolicy">
            <fileNamePattern>logs/library-service.%d{yyyy-MM-dd}.log</fileNamePattern>
            <maxHistory>30</maxHistory>
        </rollingPolicy>
        <encoder>
            <pattern>%d{yyyy-MM-dd HH:mm:ss} - %msg%n</pattern>
        </encoder>
    </appender>
    
    <root level="INFO">
        <appender-ref ref="FILE" />
    </root>
</configuration>
```

### Monitoring Tools

#### Prometheus Integration

Add to `pom.xml`:
```xml
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-registry-prometheus</artifactId>
</dependency>
```

Add to `application.yml`:
```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  metrics:
    export:
      prometheus:
        enabled: true
```

#### Grafana Dashboard

1. Add Prometheus as data source
2. Import Spring Boot dashboard
3. Monitor:
   - Request rate
   - Response time
   - Error rate
   - JVM metrics
   - Database connections

---

## 🔒 Security Considerations

### Production Checklist

- [ ] Change default passwords
- [ ] Use HTTPS/TLS
- [ ] Enable authentication
- [ ] Configure CORS properly
- [ ] Use secrets management
- [ ] Enable audit logging
- [ ] Set up firewall rules
- [ ] Regular security updates
- [ ] Database encryption
- [ ] API rate limiting

### SSL/TLS Configuration

```yaml
server:
  port: 9075
  ssl:
    enabled: true
    key-store: classpath:keystore.p12
    key-store-password: ${KEYSTORE_PASSWORD}
    key-store-type: PKCS12
    key-alias: library-service
```

---

## 🔄 CI/CD Pipeline

### GitHub Actions Example

**.github/workflows/deploy.yml**:
```yaml
name: Deploy Library Service

on:
  push:
    branches: [ main ]

jobs:
  build-and-deploy:
    runs-on: ubuntu-latest
    
    steps:
    - uses: actions/checkout@v2
    
    - name: Set up JDK 17
      uses: actions/setup-java@v2
      with:
        java-version: '17'
        distribution: 'adopt'
    
    - name: Build with Maven
      run: mvn clean package -DskipTests
    
    - name: Build Docker image
      run: docker build -t library-service:${{ github.sha }} .
    
    - name: Push to registry
      run: |
        docker tag library-service:${{ github.sha }} registry/library-service:latest
        docker push registry/library-service:latest
    
    - name: Deploy to Kubernetes
      run: kubectl set image deployment/library-service library-service=registry/library-service:latest
```

---

## 📋 Deployment Checklist

### Pre-Deployment
- [ ] Code reviewed and tested
- [ ] All tests passing
- [ ] Documentation updated
- [ ] Configuration verified
- [ ] Database migrations ready
- [ ] Backup strategy in place

### Deployment
- [ ] Database deployed
- [ ] Application deployed
- [ ] Health checks passing
- [ ] Smoke tests completed
- [ ] Monitoring configured
- [ ] Logs accessible

### Post-Deployment
- [ ] Verify all endpoints
- [ ] Check error rates
- [ ] Monitor performance
- [ ] Verify integrations
- [ ] Update documentation
- [ ] Notify stakeholders

---

## 🆘 Rollback Procedure

### Quick Rollback

```bash
# Kubernetes
kubectl rollout undo deployment/library-service

# Docker Compose
docker-compose down
docker-compose up -d --build

# Manual
# Stop current version
# Deploy previous version
# Verify health
```

---

## 📞 Support & Troubleshooting

### Common Issues

1. **Service won't start**
   - Check logs: `docker logs library-service`
   - Verify database connection
   - Check port availability

2. **Database connection failed**
   - Verify credentials
   - Check network connectivity
   - Verify database is running

3. **High memory usage**
   - Check JVM settings
   - Monitor heap usage
   - Consider scaling

### Getting Help

- Check logs: `/logs/library-service.log`
- Health endpoint: `/actuator/health`
- Metrics endpoint: `/actuator/metrics`
- Documentation: README.md

---

## 🎉 Deployment Complete!

Your Library Service API is now deployed and ready to serve requests!

**Next Steps**:
1. Monitor application health
2. Set up alerts
3. Regular backups
4. Performance tuning
5. Security audits

---

**Happy Deploying! 🚀**
