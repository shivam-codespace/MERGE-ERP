# 🚀 POSTMAN QUICK START GUIDE

## ⚡ Get Started in 5 Minutes

### Step 1: Import Collection (1 minute)

1. Open Postman
2. Click **Import** button (top left)
3. Click **Upload Files**
4. Select `POSTMAN-COLLECTION.json` from Backend folder
5. Click **Import**

✅ You should now see "MergeERP Backend API Collection" in your Collections

---

### Step 2: Create Environment (2 minutes)

1. Click **Environments** icon (left sidebar)
2. Click **+** button to create new environment
3. Name it: `MergeERP Local`
4. Add these variables:

| Variable | Initial Value | Current Value |
|----------|---------------|---------------|
| auth_url | http://localhost:9081/api/v1 | http://localhost:9081/api/v1 |
| user_url | http://localhost:3002/api/v1 | http://localhost:3002/api/v1 |
| school_url | http://localhost:3003/api/v1 | http://localhost:3003/api/v1 |
| student_url | http://localhost:3005/api/v1 | http://localhost:3005/api/v1 |
| utils_url | http://localhost:3013/api/v1 | http://localhost:3013/api/v1 |
| notification_url | http://localhost:8087 | http://localhost:8087 |
| test_email | admin@school.com | admin@school.com |
| test_password | admin123 | admin123 |
| access_token | (leave empty) | (leave empty) |
| refresh_token | (leave empty) | (leave empty) |
| user_id | (leave empty) | (leave empty) |
| school_id | (leave empty) | (leave empty) |
| student_id | (leave empty) | (leave empty) |

5. Click **Save**

---

### Step 3: Select Environment (10 seconds)

1. Click environment dropdown (top right corner)
2. Select **MergeERP Local**

✅ You should see "MergeERP Local" displayed in top right

---

### Step 4: Start Testing! (2 minutes)

#### Test 1: Health Check
```
1. Expand "1. Auth Service (9081)"
2. Click "Health Check"
3. Click "Send"
4. ✅ Should get 200 OK with {"status":"UP"}
```

#### Test 2: Register User
```
1. Click "Register User"
2. Click "Send"
3. ✅ Should get 201 Created
4. ✅ user_id automatically saved to environment
```

#### Test 3: Login
```
1. Click "Login"
2. Click "Send"
3. ✅ Should get 200 OK with access_token
4. ✅ access_token automatically saved to environment
```

#### Test 4: Create School
```
1. Expand "3. School Service (3003)"
2. Click "Create School"
3. Click "Send"
4. ✅ Should get 201 Created
5. ✅ school_id automatically saved to environment
```

---

## 🎯 TESTING WORKFLOW

### Complete User Flow (5 minutes)

**Run these requests in order:**

1. **Auth Service** → Register User
2. **Auth Service** → Login (saves token)
3. **School Service** → Create School (saves school_id)
4. **School Service** → Create Class (saves class_id)
5. **Student Service** → Create Student (saves student_id)
6. **Utils Service** → Generate ID Card
7. **Utils Service** → Generate Timetable

✅ **All requests will use saved tokens and IDs automatically!**

---

## 📋 COMMON REQUESTS

### Authentication
```
POST {{auth_url}}/auth/register
POST {{auth_url}}/auth/login
POST {{auth_url}}/auth/refresh
POST {{auth_url}}/auth/logout
```

### School Management
```
POST {{school_url}}/schools
GET {{school_url}}/schools/{{school_id}}
GET {{school_url}}/schools
PUT {{school_url}}/schools/{{school_id}}
```

### Student Management
```
POST {{student_url}}/students
GET {{student_url}}/students/{{student_id}}
GET {{student_url}}/students?schoolId={{school_id}}
PUT {{student_url}}/students/{{student_id}}
```

### Document Generation
```
POST {{utils_url}}/timetable/generate
POST {{utils_url}}/exam/admit-card/generate
POST {{utils_url}}/fees/slip/generate
POST {{utils_url}}/id-card/generate
POST {{utils_url}}/result/generate
```

---

## 🔧 TROUBLESHOOTING

### ❌ Error: "Could not get any response"
**Solution**: 
- Ensure service is running
- Check port number is correct
- Verify URL in environment variables

### ❌ Error: 401 Unauthorized
**Solution**:
- Run "Login" request first
- Check if access_token is saved in environment
- Token may have expired - login again

### ❌ Error: 404 Not Found
**Solution**:
- Check endpoint URL is correct
- Verify service is running on correct port
- Check if resource ID exists

### ❌ Error: 500 Internal Server Error
**Solution**:
- Check service logs
- Verify all required fields are provided
- Ensure database is running

---

## 💡 PRO TIPS

### Tip 1: Use Test Scripts
All requests have test scripts that automatically save important values (tokens, IDs) to environment variables.

### Tip 2: Check Console
Open Postman Console (View → Show Postman Console) to see detailed request/response logs.

### Tip 3: Use Variables
Always use `{{variable_name}}` instead of hardcoding values.

### Tip 4: Organize Requests
Create folders for different test scenarios:
- "Happy Path Tests"
- "Error Handling Tests"
- "Integration Tests"

### Tip 5: Save Responses
Click "Save Response" to save example responses for documentation.

---

## 📊 TESTING CHECKLIST

### Basic Tests
- [ ] All services health checks pass
- [ ] User registration works
- [ ] Login returns access token
- [ ] Token refresh works
- [ ] Logout works

### CRUD Tests
- [ ] Create operations work (POST)
- [ ] Read operations work (GET)
- [ ] Update operations work (PUT)
- [ ] Delete operations work (DELETE)

### Integration Tests
- [ ] Auth → User integration works
- [ ] School → Class integration works
- [ ] Student → Parent integration works
- [ ] Utils → All services integration works

### Error Handling Tests
- [ ] Invalid credentials return 401
- [ ] Missing fields return 400
- [ ] Non-existent resources return 404
- [ ] Unauthorized access returns 403

---

## 🎓 NEXT STEPS

1. ✅ Import collection
2. ✅ Create environment
3. ✅ Run basic tests
4. 📖 Read [POSTMAN-TESTING-GUIDE.md](./POSTMAN-TESTING-GUIDE.md) for detailed documentation
5. 🧪 Create custom test scenarios
6. 📊 Generate test reports
7. 🤖 Set up automated testing with Newman

---

## 📞 NEED HELP?

- **Detailed Guide**: See [POSTMAN-TESTING-GUIDE.md](./POSTMAN-TESTING-GUIDE.md)
- **API Documentation**: Check Swagger UI at http://localhost:{PORT}/swagger-ui.html
- **Port Mapping**: See [PORT-ALLOCATION.md](./PORT-ALLOCATION.md)
- **Service Status**: See [BACKEND-FIXES-APPLIED.md](./BACKEND-FIXES-APPLIED.md)

---

**Happy Testing! 🎉**

**Version**: 1.0  
**Last Updated**: December 1, 2024  
**Status**: ✅ Ready to Use
