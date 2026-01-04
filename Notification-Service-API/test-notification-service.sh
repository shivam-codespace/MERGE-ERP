#!/bin/bash

# Notification Service API Test Script
# This script tests all major endpoints of the Notification Service

BASE_URL="http://localhost:9085"
JWT_TOKEN="YOUR_JWT_TOKEN_HERE"

echo "🔔 Notification Service API Test Script"
echo "========================================"
echo ""

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Test 1: Health Check
echo -e "${YELLOW}Test 1: Health Check${NC}"
response=$(curl -s -w "\n%{http_code}" "$BASE_URL/actuator/health")
http_code=$(echo "$response" | tail -n1)
body=$(echo "$response" | sed '$d')

if [ "$http_code" == "200" ]; then
    echo -e "${GREEN}✓ Health check passed${NC}"
    echo "$body" | jq '.'
else
    echo -e "${RED}✗ Health check failed (HTTP $http_code)${NC}"
fi
echo ""

# Test 2: Swagger UI
echo -e "${YELLOW}Test 2: Swagger UI${NC}"
response=$(curl -s -w "\n%{http_code}" "$BASE_URL/swagger-ui.html")
http_code=$(echo "$response" | tail -n1)

if [ "$http_code" == "200" ]; then
    echo -e "${GREEN}✓ Swagger UI accessible${NC}"
else
    echo -e "${RED}✗ Swagger UI not accessible (HTTP $http_code)${NC}"
fi
echo ""

# Test 3: API Docs
echo -e "${YELLOW}Test 3: API Documentation${NC}"
response=$(curl -s -w "\n%{http_code}" "$BASE_URL/v3/api-docs")
http_code=$(echo "$response" | tail -n1)

if [ "$http_code" == "200" ]; then
    echo -e "${GREEN}✓ API docs accessible${NC}"
else
    echo -e "${RED}✗ API docs not accessible (HTTP $http_code)${NC}"
fi
echo ""

# Test 4: Send Notification (requires JWT)
echo -e "${YELLOW}Test 4: Send Notification (requires JWT)${NC}"
if [ "$JWT_TOKEN" == "YOUR_JWT_TOKEN_HERE" ]; then
    echo -e "${YELLOW}⚠ Skipping - Please set JWT_TOKEN variable${NC}"
else
    response=$(curl -s -w "\n%{http_code}" -X POST "$BASE_URL/api/v1/notifications/send" \
        -H "Authorization: Bearer $JWT_TOKEN" \
        -H "Content-Type: application/json" \
        -H "Idempotency-Key: test-$(date +%s)" \
        -d '{
            "recipientId": "00000000-0000-0000-0000-000000000001",
            "type": "EMAIL",
            "subject": "Test Notification",
            "message": "This is a test notification",
            "recipientEmail": "test@example.com"
        }')
    http_code=$(echo "$response" | tail -n1)
    body=$(echo "$response" | sed '$d')
    
    if [ "$http_code" == "201" ]; then
        echo -e "${GREEN}✓ Notification sent successfully${NC}"
        echo "$body" | jq '.'
    else
        echo -e "${RED}✗ Failed to send notification (HTTP $http_code)${NC}"
        echo "$body"
    fi
fi
echo ""

# Test 5: Internal Endpoint (no auth required)
echo -e "${YELLOW}Test 5: Internal Notification Endpoint${NC}"
response=$(curl -s -w "\n%{http_code}" -X POST "$BASE_URL/internal/notifications/send" \
    -H "Content-Type: application/json" \
    -H "X-Service-Name: test-script" \
    -d '{
        "recipientId": "00000000-0000-0000-0000-000000000001",
        "type": "EMAIL",
        "subject": "Internal Test",
        "message": "This is an internal test notification",
        "recipientEmail": "test@example.com"
    }')
http_code=$(echo "$response" | tail -n1)
body=$(echo "$response" | sed '$d')

if [ "$http_code" == "201" ]; then
    echo -e "${GREEN}✓ Internal notification sent successfully${NC}"
    echo "$body" | jq '.'
else
    echo -e "${RED}✗ Failed to send internal notification (HTTP $http_code)${NC}"
    echo "$body"
fi
echo ""

# Test 6: Metrics
echo -e "${YELLOW}Test 6: Prometheus Metrics${NC}"
response=$(curl -s -w "\n%{http_code}" "$BASE_URL/actuator/prometheus")
http_code=$(echo "$response" | tail -n1)

if [ "$http_code" == "200" ]; then
    echo -e "${GREEN}✓ Metrics endpoint accessible${NC}"
    echo "Sample metrics:"
    echo "$response" | sed '$d' | grep "jvm_memory" | head -3
else
    echo -e "${RED}✗ Metrics not accessible (HTTP $http_code)${NC}"
fi
echo ""

# Summary
echo "========================================"
echo -e "${GREEN}Test Summary${NC}"
echo "========================================"
echo "✓ Tests completed"
echo ""
echo "Next steps:"
echo "1. Set JWT_TOKEN variable to test authenticated endpoints"
echo "2. Configure email/SMS/push providers in application.yml"
echo "3. Run full integration tests"
echo "4. Check logs for any errors"
echo ""
echo "Swagger UI: $BASE_URL/swagger-ui.html"
echo "Health Check: $BASE_URL/actuator/health"
echo "Metrics: $BASE_URL/actuator/prometheus"
