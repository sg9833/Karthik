# API Testing Guide - Student Certificate Management System

Complete guide for testing all backend endpoints using curl commands.

## Table of Contents
1. [Authentication Endpoints](#authentication-endpoints)
2. [Student Endpoints](#student-endpoints)
3. [Teacher Endpoints](#teacher-endpoints)
4. [Admin Endpoints](#admin-endpoints)
5. [File Upload/Download](#file-uploaddownload)
6. [Public Endpoints](#public-endpoints)

---

## Prerequisites

**Base URL**: `http://localhost:8080/api`

**Test Accounts**:
- Student: `student_demo` / `studentPass1!`
- Teacher: `teacher_demo` / `teacherPass1!`
- Admin: `admin_demo` / `AdminPass1!`

---

## Authentication Endpoints

### 1. Register New User
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "TestPass123!",
    "email": "test@example.com",
    "fullName": "Test User"
  }'
```

**Expected Response**:
```json
{
  "user": {
    "id": 4,
    "username": "testuser",
    "email": "test@example.com",
    "fullName": "Test User",
    "role": "STUDENT",
    "active": true
  },
  "auth": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "expiresInMs": 3600000
  }
}
```

### 2. Login (Student)
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "student_demo",
    "password": "studentPass1!"
  }'
```

### 3. Login (Teacher)
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "teacher_demo",
    "password": "teacherPass1!"
  }'
```

### 4. Login (Admin)
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin_demo",
    "password": "AdminPass1!"
  }'
```

### 5. Get Current User Info
```bash
# Replace TOKEN with actual token from login response
curl -X GET http://localhost:8080/api/auth/me \
  -H "Authorization: Bearer TOKEN"
```

**Expected Response**:
```json
{
  "id": 1,
  "username": "student_demo",
  "email": "student_demo@example.com",
  "fullName": "Demo Student",
  "role": "STUDENT",
  "active": true
}
```

---

## Student Endpoints

**Note**: Replace `STUDENT_TOKEN` with the token from student login.

### 1. Get My Certificates
```bash
curl -X GET http://localhost:8080/api/certificates/my \
  -H "Authorization: Bearer STUDENT_TOKEN"
```

### 2. Upload Certificate
```bash
# First, create a test PDF or use an existing one
curl -X POST http://localhost:8080/api/certificates/upload \
  -H "Authorization: Bearer STUDENT_TOKEN" \
  -F "file=@/path/to/certificate.pdf" \
  -F "title=Java Programming Certificate" \
  -F "category=Programming" \
  -F "description=Completed Java course with distinction" \
  -F "issuer=Coursera" \
  -F "issueDate=2025-01-15"
```

**Expected Response**:
```json
{
  "id": 1,
  "title": "Java Programming Certificate",
  "category": "Programming",
  "description": "Completed Java course with distinction",
  "issuer": "Coursera",
  "issueDate": "2025-01-15",
  "approvalStatus": "PENDING",
  "fileName": "certificate.pdf",
  "fileDownloadUrl": "/api/files/1",
  "uploadedAt": "2025-11-09T10:30:00"
}
```

### 3. Get Certificate by ID
```bash
curl -X GET http://localhost:8080/api/certificates/1 \
  -H "Authorization: Bearer STUDENT_TOKEN"
```

### 4. Update Certificate
```bash
curl -X PUT http://localhost:8080/api/certificates/1 \
  -H "Authorization: Bearer STUDENT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Advanced Java Programming",
    "category": "Programming",
    "description": "Updated description",
    "issuer": "Coursera",
    "issueDate": "2025-01-15"
  }'
```

### 5. Delete Certificate
```bash
curl -X DELETE http://localhost:8080/api/certificates/1 \
  -H "Authorization: Bearer STUDENT_TOKEN"
```

### 6. Get Student Statistics
```bash
curl -X GET http://localhost:8080/api/certificates/my/stats \
  -H "Authorization: Bearer STUDENT_TOKEN"
```

**Expected Response**:
```json
{
  "total": 5,
  "approved": 3,
  "pending": 1,
  "rejected": 1,
  "categories": {
    "Programming": 2,
    "Design": 1,
    "Business": 2
  }
}
```

---

## Teacher Endpoints

**Note**: Replace `TEACHER_TOKEN` with the token from teacher login.

### 1. Get Pending Certificates
```bash
curl -X GET http://localhost:8080/api/teacher/certificates/pending \
  -H "Authorization: Bearer TEACHER_TOKEN"
```

### 2. Get All Certificates (Teacher View)
```bash
curl -X GET http://localhost:8080/api/teacher/certificates \
  -H "Authorization: Bearer TEACHER_TOKEN"
```

### 3. Approve Certificate
```bash
curl -X PUT http://localhost:8080/api/teacher/certificates/1/approve \
  -H "Authorization: Bearer TEACHER_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "comments": "Certificate verified and approved"
  }'
```

### 4. Reject Certificate
```bash
curl -X PUT http://localhost:8080/api/teacher/certificates/1/reject \
  -H "Authorization: Bearer TEACHER_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "comments": "Certificate details are unclear, please resubmit"
  }'
```

### 5. Get Students List
```bash
curl -X GET http://localhost:8080/api/teacher/students \
  -H "Authorization: Bearer TEACHER_TOKEN"
```

### 6. Get Student Details with Certificates
```bash
curl -X GET http://localhost:8080/api/teacher/students/1 \
  -H "Authorization: Bearer TEACHER_TOKEN"
```

### 7. Get Teacher Statistics
```bash
curl -X GET http://localhost:8080/api/teacher/stats \
  -H "Authorization: Bearer TEACHER_TOKEN"
```

**Expected Response**:
```json
{
  "totalStudents": 10,
  "totalCertificates": 25,
  "pendingApprovals": 5,
  "approvedToday": 3,
  "rejectedToday": 1
}
```

---

## Admin Endpoints

**Note**: Replace `ADMIN_TOKEN` with the token from admin login.

### 1. Get All Users
```bash
curl -X GET http://localhost:8080/api/admin/users \
  -H "Authorization: Bearer ADMIN_TOKEN"
```

**Expected Response**:
```json
[
  {
    "id": 1,
    "username": "student_demo",
    "email": "student_demo@example.com",
    "fullName": "Demo Student",
    "role": "STUDENT",
    "active": true
  },
  {
    "id": 2,
    "username": "teacher_demo",
    "email": "teacher_demo@example.com",
    "fullName": "Demo Teacher",
    "role": "TEACHER",
    "active": true
  }
]
```

### 2. Set User Active/Inactive
```bash
# Deactivate user
curl -X PUT http://localhost:8080/api/admin/users/1/active \
  -H "Authorization: Bearer ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "active": false
  }'

# Activate user
curl -X PUT http://localhost:8080/api/admin/users/1/active \
  -H "Authorization: Bearer ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "active": true
  }'
```

### 3. Change User Role
```bash
# Promote to TEACHER
curl -X PUT http://localhost:8080/api/admin/users/1/role \
  -H "Authorization: Bearer ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "role": "TEACHER"
  }'

# Promote to ADMIN
curl -X PUT http://localhost:8080/api/admin/users/2/role \
  -H "Authorization: Bearer ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "role": "ADMIN"
  }'

# Demote to STUDENT
curl -X PUT http://localhost:8080/api/admin/users/2/role \
  -H "Authorization: Bearer ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "role": "STUDENT"
  }'
```

### 4. Get All Certificates (Admin)
```bash
curl -X GET http://localhost:8080/api/admin/certificates \
  -H "Authorization: Bearer ADMIN_TOKEN"
```

### 5. Get Categories
```bash
curl -X GET http://localhost:8080/api/admin/categories \
  -H "Authorization: Bearer ADMIN_TOKEN"
```

**Expected Response**:
```json
[
  "Programming",
  "Design",
  "Business",
  "Marketing",
  "Data Science"
]
```

### 6. Delete Category
```bash
curl -X DELETE "http://localhost:8080/api/admin/categories/Programming" \
  -H "Authorization: Bearer ADMIN_TOKEN"
```

**Note**: URL encode category name if it contains spaces:
```bash
curl -X DELETE "http://localhost:8080/api/admin/categories/Data%20Science" \
  -H "Authorization: Bearer ADMIN_TOKEN"
```

### 7. Get System Summary Report
```bash
curl -X GET http://localhost:8080/api/admin/reports/summary \
  -H "Authorization: Bearer ADMIN_TOKEN"
```

**Expected Response**:
```json
{
  "totalUsers": 15,
  "totalCertificates": 45,
  "approved": 30,
  "pending": 10,
  "rejected": 5
}
```

---

## File Upload/Download

### 1. Upload File (Detailed)
```bash
# PDF file
curl -X POST http://localhost:8080/api/certificates/upload \
  -H "Authorization: Bearer STUDENT_TOKEN" \
  -F "file=@/path/to/document.pdf" \
  -F "title=Spring Boot Certification" \
  -F "category=Programming" \
  -F "description=Advanced Spring Boot course completion" \
  -F "issuer=Udemy" \
  -F "issueDate=2025-02-01"

# PNG image
curl -X POST http://localhost:8080/api/certificates/upload \
  -H "Authorization: Bearer STUDENT_TOKEN" \
  -F "file=@/path/to/certificate.png" \
  -F "title=AWS Certification" \
  -F "category=Cloud Computing" \
  -F "description=AWS Solutions Architect Associate" \
  -F "issuer=Amazon" \
  -F "issueDate=2025-03-10"

# JPEG image
curl -X POST http://localhost:8080/api/certificates/upload \
  -H "Authorization: Bearer STUDENT_TOKEN" \
  -F "file=@/path/to/cert.jpg" \
  -F "title=Google Cloud Certification" \
  -F "category=Cloud Computing" \
  -F "description=Professional Cloud Architect" \
  -F "issuer=Google" \
  -F "issueDate=2025-04-15"
```

### 2. Download Certificate File
```bash
# Download file by certificate ID (no auth required)
curl -X GET http://localhost:8080/api/files/1 \
  -o downloaded_certificate.pdf

# Or open in browser
open http://localhost:8080/api/files/1
```

### 3. Check File Exists
```bash
curl -I http://localhost:8080/api/files/1
```

**Expected Response**: HTTP 200 OK or HTTP 404 Not Found

---

## Public Endpoints

### 1. Health Check
```bash
curl -X GET http://localhost:8080/api/health
```

**Expected Response**:
```json
{
  "status": "UP",
  "timestamp": "2025-11-09T10:30:00"
}
```

### 2. H2 Database Console
```bash
# Open in browser
open http://localhost:8080/h2-console
```

**Connection Details**:
- JDBC URL: `jdbc:h2:mem:devdb`
- User: `SA`
- Password: (empty)

---

## Complete Testing Workflow

### Scenario 1: Student Uploads and Gets Approved

```bash
# 1. Student logs in
STUDENT_RESPONSE=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"student_demo","password":"studentPass1!"}')

STUDENT_TOKEN=$(echo $STUDENT_RESPONSE | jq -r '.auth.token')
echo "Student Token: $STUDENT_TOKEN"

# 2. Student uploads certificate
CERT_RESPONSE=$(curl -s -X POST http://localhost:8080/api/certificates/upload \
  -H "Authorization: Bearer $STUDENT_TOKEN" \
  -F "file=@certificate.pdf" \
  -F "title=Java Certification" \
  -F "category=Programming" \
  -F "description=Oracle Java SE Certification" \
  -F "issuer=Oracle" \
  -F "issueDate=2025-01-20")

CERT_ID=$(echo $CERT_RESPONSE | jq -r '.id')
echo "Certificate ID: $CERT_ID"

# 3. Student checks their certificates
curl -X GET http://localhost:8080/api/certificates/my \
  -H "Authorization: Bearer $STUDENT_TOKEN"

# 4. Teacher logs in
TEACHER_RESPONSE=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"teacher_demo","password":"teacherPass1!"}')

TEACHER_TOKEN=$(echo $TEACHER_RESPONSE | jq -r '.auth.token')
echo "Teacher Token: $TEACHER_TOKEN"

# 5. Teacher views pending certificates
curl -X GET http://localhost:8080/api/teacher/certificates/pending \
  -H "Authorization: Bearer $TEACHER_TOKEN"

# 6. Teacher approves the certificate
curl -X PUT "http://localhost:8080/api/teacher/certificates/$CERT_ID/approve" \
  -H "Authorization: Bearer $TEACHER_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"comments":"Verified and approved"}'

# 7. Student checks updated status
curl -X GET "http://localhost:8080/api/certificates/$CERT_ID" \
  -H "Authorization: Bearer $STUDENT_TOKEN"
```

### Scenario 2: Admin Management

```bash
# 1. Admin logs in
ADMIN_RESPONSE=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin_demo","password":"AdminPass1!"}')

ADMIN_TOKEN=$(echo $ADMIN_RESPONSE | jq -r '.auth.token')
echo "Admin Token: $ADMIN_TOKEN"

# 2. View all users
curl -X GET http://localhost:8080/api/admin/users \
  -H "Authorization: Bearer $ADMIN_TOKEN"

# 3. Get system summary
curl -X GET http://localhost:8080/api/admin/reports/summary \
  -H "Authorization: Bearer $ADMIN_TOKEN"

# 4. View all certificates
curl -X GET http://localhost:8080/api/admin/certificates \
  -H "Authorization: Bearer $ADMIN_TOKEN"

# 5. View categories
curl -X GET http://localhost:8080/api/admin/categories \
  -H "Authorization: Bearer $ADMIN_TOKEN"

# 6. Promote user to teacher
curl -X PUT http://localhost:8080/api/admin/users/1/role \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"role":"TEACHER"}'
```

---

## Error Testing

### Test Invalid Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"invalid","password":"wrong"}'
```

**Expected**: HTTP 401 Unauthorized

### Test Unauthorized Access
```bash
# Try to access admin endpoint without token
curl -X GET http://localhost:8080/api/admin/users
```

**Expected**: HTTP 403 Forbidden

### Test Expired Token
```bash
# Use an old or invalid token
curl -X GET http://localhost:8080/api/certificates/my \
  -H "Authorization: Bearer invalid_token"
```

**Expected**: HTTP 403 Forbidden

### Test Student Accessing Teacher Endpoint
```bash
# Student tries to access teacher endpoint
curl -X GET http://localhost:8080/api/teacher/certificates/pending \
  -H "Authorization: Bearer STUDENT_TOKEN"
```

**Expected**: HTTP 403 Forbidden

### Test Invalid File Upload
```bash
# Try to upload unsupported file type
curl -X POST http://localhost:8080/api/certificates/upload \
  -H "Authorization: Bearer STUDENT_TOKEN" \
  -F "file=@document.txt" \
  -F "title=Test"
```

**Expected**: HTTP 400 Bad Request

---

## Useful Tips

### Save Token to Variable
```bash
# Login and extract token
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"student_demo","password":"studentPass1!"}' \
  | jq -r '.auth.token')

# Use token in subsequent requests
curl -X GET http://localhost:8080/api/certificates/my \
  -H "Authorization: Bearer $TOKEN"
```

### Pretty Print JSON Response
```bash
curl -X GET http://localhost:8080/api/certificates/my \
  -H "Authorization: Bearer $TOKEN" | jq '.'
```

### Check Response Headers
```bash
curl -i -X GET http://localhost:8080/api/certificates/my \
  -H "Authorization: Bearer $TOKEN"
```

### Verbose Mode (Debug)
```bash
curl -v -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"student_demo","password":"studentPass1!"}'
```

### Save Response to File
```bash
curl -X GET http://localhost:8080/api/admin/reports/summary \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -o report.json
```

---

## Quick Reference

| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/auth/register` | POST | No | Register new user |
| `/api/auth/login` | POST | No | Login |
| `/api/auth/me` | GET | Yes | Get current user |
| `/api/certificates/my` | GET | Student | Get my certificates |
| `/api/certificates/upload` | POST | Student | Upload certificate |
| `/api/certificates/{id}` | GET | Student | Get certificate details |
| `/api/certificates/{id}` | PUT | Student | Update certificate |
| `/api/certificates/{id}` | DELETE | Student | Delete certificate |
| `/api/teacher/certificates/pending` | GET | Teacher | Get pending certificates |
| `/api/teacher/certificates/{id}/approve` | PUT | Teacher | Approve certificate |
| `/api/teacher/certificates/{id}/reject` | PUT | Teacher | Reject certificate |
| `/api/admin/users` | GET | Admin | Get all users |
| `/api/admin/users/{id}/role` | PUT | Admin | Change user role |
| `/api/admin/certificates` | GET | Admin | Get all certificates |
| `/api/admin/reports/summary` | GET | Admin | Get system summary |
| `/api/files/{id}` | GET | No | Download certificate file |

---

## Notes

- All timestamps are in ISO-8601 format
- File uploads support: PDF, PNG, JPEG
- Maximum file size: Check application properties
- Token expires in 1 hour (3600000ms)
- All dates in format: `YYYY-MM-DD`

---

**Last Updated**: November 9, 2025
**Backend Version**: 0.0.1-SNAPSHOT
**API Base URL**: `http://localhost:8080/api`
