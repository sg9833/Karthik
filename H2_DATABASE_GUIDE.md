# H2 Database Console Guide - Student Certificate Management System

Complete guide for using the H2 Database Console for development, debugging, and database management.

## Table of Contents
1. [What is H2 Console?](#what-is-h2-console)
2. [Who Should Use It?](#who-should-use-it)
3. [Accessing H2 Console](#accessing-h2-console)
4. [Database Schema Overview](#database-schema-overview)
5. [Common SQL Queries](#common-sql-queries)
6. [User Management](#user-management)
7. [Certificate Management](#certificate-management)
8. [Debugging and Troubleshooting](#debugging-and-troubleshooting)
9. [Security Considerations](#security-considerations)

---

## What is H2 Console?

H2 Console is a **web-based database management interface** that comes built-in with H2 Database. It allows you to:

- ✅ Browse database tables and data
- ✅ Execute SQL queries directly
- ✅ View and modify records
- ✅ Analyze database structure
- ✅ Debug data issues
- ✅ Test SQL queries before implementing them in code

**Important**: H2 is an **in-memory database** in this project, meaning:
- 🔴 All data is lost when the application stops
- 🔴 Database is recreated on each startup
- 🟢 Perfect for development and testing
- 🟢 Fast and lightweight

---

## Who Should Use It?

### 👨‍💻 **Developers** (Primary Users)
- Debug data issues during development
- Test SQL queries before implementing
- Verify data integrity after operations
- Understand database structure
- Create test data manually

### 🧪 **QA/Testers**
- Verify data correctness after testing
- Create specific test scenarios
- Check data consistency
- Validate business logic at database level

### 👨‍🔧 **System Administrators** (In Production)
- Monitor database state
- Troubleshoot issues
- Perform emergency data fixes
- Generate reports

### ❌ **NOT for End Users**
- Students, Teachers, and Admins should use the JavaFX application UI
- H2 Console bypasses application security and validation
- Direct database access requires SQL knowledge

---

## Accessing H2 Console

### Step 1: Start the Application
```bash
cd /Users/garinesaiajay/Downloads/Karthik
./start-app.sh
```

Wait for the message:
```
✓ Backend is running on http://localhost:8080
```

### Step 2: Open H2 Console in Browser
```bash
# Option 1: Use the direct URL
open http://localhost:8080/h2-console

# Option 2: Navigate manually
# Open any browser and go to: http://localhost:8080/h2-console
```

### Step 3: Login to Database
Fill in the connection details:

| Field | Value |
|-------|-------|
| **JDBC URL** | `jdbc:h2:mem:devdb` |
| **User Name** | `SA` |
| **Password** | *(leave empty)* |
| **Driver Class** | `org.h2.Driver` *(auto-filled)* |

Click **"Connect"** button.

---

## Database Schema Overview

### Tables in the Database

#### 1. **USERS** Table
Stores all user accounts (students, teachers, admins)

```sql
-- View table structure
SELECT * FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_NAME = 'USERS';
```

**Columns:**
- `id` (BIGINT) - Primary key, auto-generated
- `username` (VARCHAR) - Unique username
- `password` (VARCHAR) - Encrypted password (BCrypt)
- `email` (VARCHAR) - User email
- `full_name` (VARCHAR) - Display name
- `role` (VARCHAR) - STUDENT, TEACHER, or ADMIN
- `active` (BOOLEAN) - Account status

#### 2. **CERTIFICATE** Table
Stores all uploaded certificates

```sql
-- View table structure
SELECT * FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_NAME = 'CERTIFICATE';
```

**Columns:**
- `id` (BIGINT) - Primary key
- `user_id` (BIGINT) - Foreign key to USERS
- `title` (VARCHAR) - Certificate title
- `category` (VARCHAR) - Category (Programming, Design, etc.)
- `description` (TEXT) - Detailed description
- `issuer` (VARCHAR) - Issuing organization
- `issue_date` (DATE) - Date of issuance
- `file_path` (VARCHAR) - Path to uploaded file
- `approval_status` (VARCHAR) - PENDING, APPROVED, REJECTED
- `approval_comments` (TEXT) - Teacher's comments
- `approved_by` (BIGINT) - Foreign key to USERS (teacher)
- `approved_at` (TIMESTAMP) - Approval timestamp
- `created_at` (TIMESTAMP) - Upload timestamp
- `updated_at` (TIMESTAMP) - Last modification

---

## Common SQL Queries

### Viewing Data

#### 1. View All Users
```sql
-- Simple view
SELECT id, username, email, full_name, role, active 
FROM USERS
ORDER BY id;

-- With formatted output
SELECT 
    id AS "User ID",
    username AS "Username",
    email AS "Email",
    full_name AS "Full Name",
    role AS "Role",
    CASE WHEN active THEN 'Active' ELSE 'Inactive' END AS "Status"
FROM USERS
ORDER BY role, username;
```

#### 2. View All Certificates
```sql
-- Basic certificate list
SELECT 
    c.id,
    u.username AS student,
    c.title,
    c.category,
    c.approval_status,
    c.created_at
FROM CERTIFICATE c
JOIN USERS u ON c.user_id = u.id
ORDER BY c.created_at DESC;

-- Detailed view with approval info
SELECT 
    c.id AS "Cert ID",
    u.username AS "Student",
    c.title AS "Title",
    c.category AS "Category",
    c.issuer AS "Issuer",
    c.issue_date AS "Issue Date",
    c.approval_status AS "Status",
    t.username AS "Approved By",
    c.approved_at AS "Approval Date"
FROM CERTIFICATE c
JOIN USERS u ON c.user_id = u.id
LEFT JOIN USERS t ON c.approved_by = t.id
ORDER BY c.created_at DESC;
```

#### 3. View Statistics
```sql
-- Overall system statistics
SELECT 
    (SELECT COUNT(*) FROM USERS) AS "Total Users",
    (SELECT COUNT(*) FROM USERS WHERE role = 'STUDENT') AS "Students",
    (SELECT COUNT(*) FROM USERS WHERE role = 'TEACHER') AS "Teachers",
    (SELECT COUNT(*) FROM USERS WHERE role = 'ADMIN') AS "Admins",
    (SELECT COUNT(*) FROM CERTIFICATE) AS "Total Certificates",
    (SELECT COUNT(*) FROM CERTIFICATE WHERE approval_status = 'PENDING') AS "Pending",
    (SELECT COUNT(*) FROM CERTIFICATE WHERE approval_status = 'APPROVED') AS "Approved",
    (SELECT COUNT(*) FROM CERTIFICATE WHERE approval_status = 'REJECTED') AS "Rejected";

-- Category breakdown
SELECT 
    category AS "Category",
    COUNT(*) AS "Count",
    ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM CERTIFICATE), 2) AS "Percentage"
FROM CERTIFICATE
GROUP BY category
ORDER BY COUNT(*) DESC;
```

---

## User Management

### Creating Users

#### 1. Create a New Student
```sql
INSERT INTO USERS (username, password, email, full_name, role, active)
VALUES (
    'new_student',
    '$2a$10$XYZ...', -- Use BCrypt encrypted password
    'student@example.com',
    'New Student Name',
    'STUDENT',
    TRUE
);
```

**Note**: For password encryption, use the registration API or copy an existing encrypted password.

#### 2. Promote User to Teacher
```sql
UPDATE USERS
SET role = 'TEACHER'
WHERE username = 'student_demo';
```

#### 3. Promote User to Admin
```sql
UPDATE USERS
SET role = 'ADMIN'
WHERE username = 'teacher_demo';
```

#### 4. Deactivate User Account
```sql
UPDATE USERS
SET active = FALSE
WHERE username = 'problematic_user';
```

#### 5. Reset User Account
```sql
-- Reactivate and reset to student
UPDATE USERS
SET 
    active = TRUE,
    role = 'STUDENT'
WHERE username = 'user_to_reset';
```

### Finding Users

#### 1. Find Users by Role
```sql
-- All teachers
SELECT * FROM USERS WHERE role = 'TEACHER';

-- All active students
SELECT * FROM USERS WHERE role = 'STUDENT' AND active = TRUE;

-- All admins
SELECT * FROM USERS WHERE role = 'ADMIN';
```

#### 2. Find User by Email
```sql
SELECT * FROM USERS WHERE email = 'admin_demo@example.com';
```

#### 3. Find Inactive Users
```sql
SELECT 
    id, username, email, full_name, role
FROM USERS
WHERE active = FALSE;
```

---

## Certificate Management

### Viewing Certificates

#### 1. View Certificates by Status
```sql
-- Pending certificates
SELECT 
    c.id,
    u.username AS student,
    c.title,
    c.category,
    c.created_at
FROM CERTIFICATE c
JOIN USERS u ON c.user_id = u.id
WHERE c.approval_status = 'PENDING'
ORDER BY c.created_at;

-- Approved certificates
SELECT * FROM CERTIFICATE WHERE approval_status = 'APPROVED';

-- Rejected certificates
SELECT * FROM CERTIFICATE WHERE approval_status = 'REJECTED';
```

#### 2. View Student's Certificates
```sql
SELECT 
    c.id,
    c.title,
    c.category,
    c.approval_status,
    c.created_at
FROM CERTIFICATE c
JOIN USERS u ON c.user_id = u.id
WHERE u.username = 'student_demo'
ORDER BY c.created_at DESC;
```

#### 3. View Certificates Approved by Teacher
```sql
SELECT 
    c.id,
    s.username AS student,
    c.title,
    c.approved_at
FROM CERTIFICATE c
JOIN USERS s ON c.user_id = s.id
JOIN USERS t ON c.approved_by = t.id
WHERE t.username = 'teacher_demo'
ORDER BY c.approved_at DESC;
```

### Modifying Certificates

#### 1. Manually Approve Certificate
```sql
UPDATE CERTIFICATE
SET 
    approval_status = 'APPROVED',
    approved_by = (SELECT id FROM USERS WHERE username = 'teacher_demo'),
    approved_at = CURRENT_TIMESTAMP,
    approval_comments = 'Manually approved via H2 console'
WHERE id = 1;
```

#### 2. Reject Certificate
```sql
UPDATE CERTIFICATE
SET 
    approval_status = 'REJECTED',
    approved_by = (SELECT id FROM USERS WHERE username = 'teacher_demo'),
    approved_at = CURRENT_TIMESTAMP,
    approval_comments = 'Invalid certificate details'
WHERE id = 2;
```

#### 3. Reset Certificate to Pending
```sql
UPDATE CERTIFICATE
SET 
    approval_status = 'PENDING',
    approved_by = NULL,
    approved_at = NULL,
    approval_comments = NULL
WHERE id = 3;
```

#### 4. Change Certificate Category
```sql
UPDATE CERTIFICATE
SET category = 'Programming'
WHERE id = 5;
```

#### 5. Delete Certificate
```sql
-- Be careful! This permanently deletes the record
DELETE FROM CERTIFICATE WHERE id = 10;

-- Delete all certificates of a user
DELETE FROM CERTIFICATE 
WHERE user_id = (SELECT id FROM USERS WHERE username = 'test_user');
```

---

## Debugging and Troubleshooting

### Common Debugging Queries

#### 1. Find Orphaned Certificates (No Owner)
```sql
SELECT c.*
FROM CERTIFICATE c
LEFT JOIN USERS u ON c.user_id = u.id
WHERE u.id IS NULL;
```

#### 2. Find Duplicate Usernames
```sql
SELECT username, COUNT(*) AS count
FROM USERS
GROUP BY username
HAVING COUNT(*) > 1;
```

#### 3. Find Duplicate Emails
```sql
SELECT email, COUNT(*) AS count
FROM USERS
GROUP BY email
HAVING COUNT(*) > 1;
```

#### 4. Find Certificates Without Files
```sql
SELECT * FROM CERTIFICATE
WHERE file_path IS NULL OR file_path = '';
```

#### 5. Find Recently Modified Records
```sql
-- Certificates updated in last hour
SELECT * FROM CERTIFICATE
WHERE updated_at > DATEADD('HOUR', -1, CURRENT_TIMESTAMP)
ORDER BY updated_at DESC;
```

### Fixing Common Issues

#### 1. Fix Missing Approval Status
```sql
-- Set all NULL statuses to PENDING
UPDATE CERTIFICATE
SET approval_status = 'PENDING'
WHERE approval_status IS NULL;
```

#### 2. Clean Up Test Data
```sql
-- Delete all test users and their certificates
DELETE FROM CERTIFICATE 
WHERE user_id IN (SELECT id FROM USERS WHERE username LIKE 'test_%');

DELETE FROM USERS 
WHERE username LIKE 'test_%';
```

#### 3. Reset All Certificates to Pending
```sql
UPDATE CERTIFICATE
SET 
    approval_status = 'PENDING',
    approved_by = NULL,
    approved_at = NULL,
    approval_comments = NULL;
```

---

## Advanced Queries

### Analytics and Reports

#### 1. Student Performance Report
```sql
SELECT 
    u.username AS "Student",
    u.full_name AS "Name",
    COUNT(c.id) AS "Total Certificates",
    SUM(CASE WHEN c.approval_status = 'APPROVED' THEN 1 ELSE 0 END) AS "Approved",
    SUM(CASE WHEN c.approval_status = 'PENDING' THEN 1 ELSE 0 END) AS "Pending",
    SUM(CASE WHEN c.approval_status = 'REJECTED' THEN 1 ELSE 0 END) AS "Rejected",
    ROUND(
        SUM(CASE WHEN c.approval_status = 'APPROVED' THEN 1 ELSE 0 END) * 100.0 / COUNT(c.id), 
        2
    ) AS "Approval Rate %"
FROM USERS u
LEFT JOIN CERTIFICATE c ON u.id = c.user_id
WHERE u.role = 'STUDENT'
GROUP BY u.id, u.username, u.full_name
HAVING COUNT(c.id) > 0
ORDER BY "Approval Rate %" DESC;
```

#### 2. Teacher Activity Report
```sql
SELECT 
    t.username AS "Teacher",
    t.full_name AS "Name",
    COUNT(c.id) AS "Certificates Reviewed",
    SUM(CASE WHEN c.approval_status = 'APPROVED' THEN 1 ELSE 0 END) AS "Approved",
    SUM(CASE WHEN c.approval_status = 'REJECTED' THEN 1 ELSE 0 END) AS "Rejected",
    MIN(c.approved_at) AS "First Review",
    MAX(c.approved_at) AS "Last Review"
FROM USERS t
LEFT JOIN CERTIFICATE c ON t.id = c.approved_by
WHERE t.role = 'TEACHER'
GROUP BY t.id, t.username, t.full_name
ORDER BY "Certificates Reviewed" DESC;
```

#### 3. Monthly Certificate Trends
```sql
SELECT 
    FORMATDATETIME(created_at, 'yyyy-MM') AS "Month",
    COUNT(*) AS "Uploads",
    SUM(CASE WHEN approval_status = 'APPROVED' THEN 1 ELSE 0 END) AS "Approved",
    SUM(CASE WHEN approval_status = 'REJECTED' THEN 1 ELSE 0 END) AS "Rejected",
    SUM(CASE WHEN approval_status = 'PENDING' THEN 1 ELSE 0 END) AS "Pending"
FROM CERTIFICATE
GROUP BY FORMATDATETIME(created_at, 'yyyy-MM')
ORDER BY "Month" DESC;
```

#### 4. Category Popularity by Role
```sql
SELECT 
    c.category AS "Category",
    COUNT(*) AS "Total",
    AVG(CASE WHEN c.approval_status = 'APPROVED' THEN 1.0 ELSE 0.0 END) * 100 AS "Approval Rate"
FROM CERTIFICATE c
GROUP BY c.category
ORDER BY "Total" DESC;
```

---

## Useful Tips and Tricks

### 1. Export Query Results
```sql
-- In H2 Console, after running a query:
-- Click "Export" button to download as CSV
```

### 2. Format Query Results
```sql
-- Use AS to rename columns for better readability
SELECT 
    username AS "Username",
    email AS "Email Address",
    role AS "User Role"
FROM USERS;
```

### 3. Use LIMIT for Large Tables
```sql
-- View first 10 records
SELECT * FROM CERTIFICATE
ORDER BY created_at DESC
LIMIT 10;
```

### 4. Count Records Efficiently
```sql
-- Fast count
SELECT COUNT(*) FROM USERS;

-- Count with condition
SELECT COUNT(*) FROM CERTIFICATE WHERE approval_status = 'PENDING';
```

### 5. Find Records Between Dates
```sql
SELECT * FROM CERTIFICATE
WHERE created_at BETWEEN '2025-01-01' AND '2025-12-31';
```

---

## Security Considerations

### ⚠️ Important Security Notes

#### 1. **Production Environment**
```properties
# DISABLE H2 Console in production!
# In application.properties:
spring.h2.console.enabled=false
```

#### 2. **Access Control**
- H2 Console should only be accessible to developers/admins
- Never expose H2 Console to public internet
- Use firewall rules to restrict access

#### 3. **Password Security**
- Never store plain text passwords
- Always use BCrypt encryption
- Don't share database credentials

#### 4. **Data Privacy**
- Be careful when querying sensitive data
- Don't export user data unnecessarily
- Follow GDPR/privacy regulations

#### 5. **Audit Trail**
```sql
-- Track who made changes (requires application-level logging)
-- H2 Console doesn't track changes by default
```

---

## Quick Reference Commands

### Most Used Queries

```sql
-- 1. View all tables
SHOW TABLES;

-- 2. Describe table structure
SHOW COLUMNS FROM USERS;

-- 3. Count all users
SELECT COUNT(*) FROM USERS;

-- 4. Count pending certificates
SELECT COUNT(*) FROM CERTIFICATE WHERE approval_status = 'PENDING';

-- 5. View recent uploads (last 10)
SELECT * FROM CERTIFICATE ORDER BY created_at DESC LIMIT 10;

-- 6. Find user by username
SELECT * FROM USERS WHERE username = 'student_demo';

-- 7. View all categories
SELECT DISTINCT category FROM CERTIFICATE;

-- 8. Get system overview
SELECT 
    (SELECT COUNT(*) FROM USERS) AS users,
    (SELECT COUNT(*) FROM CERTIFICATE) AS certificates;
```

---

## Sample Workflow: Testing Certificate Approval

### Scenario: Test the approval workflow manually

```sql
-- Step 1: Create a test student
INSERT INTO USERS (username, password, email, full_name, role, active)
VALUES ('test_student', '$2a$10$...', 'test@example.com', 'Test Student', 'STUDENT', TRUE);

-- Step 2: Get student ID
SELECT id FROM USERS WHERE username = 'test_student';
-- Let's say ID is 10

-- Step 3: Create a test certificate
INSERT INTO CERTIFICATE (
    user_id, title, category, description, issuer, 
    issue_date, file_path, approval_status, created_at, updated_at
)
VALUES (
    10,
    'Test Certificate',
    'Programming',
    'Test description',
    'Test Issuer',
    CURRENT_DATE,
    '/uploads/test.pdf',
    'PENDING',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

-- Step 4: View pending certificate
SELECT * FROM CERTIFICATE WHERE approval_status = 'PENDING';

-- Step 5: Approve it as teacher
UPDATE CERTIFICATE
SET 
    approval_status = 'APPROVED',
    approved_by = (SELECT id FROM USERS WHERE username = 'teacher_demo'),
    approved_at = CURRENT_TIMESTAMP,
    approval_comments = 'Test approval'
WHERE title = 'Test Certificate';

-- Step 6: Verify approval
SELECT 
    c.title,
    c.approval_status,
    t.username AS approved_by,
    c.approved_at
FROM CERTIFICATE c
LEFT JOIN USERS t ON c.approved_by = t.id
WHERE c.title = 'Test Certificate';

-- Step 7: Cleanup
DELETE FROM CERTIFICATE WHERE user_id = 10;
DELETE FROM USERS WHERE id = 10;
```

---

## Troubleshooting H2 Console

### Can't Connect?

**Problem**: "Connection refused" or "Database not found"

**Solutions**:
1. Make sure backend is running: `ps aux | grep java`
2. Check URL is correct: `http://localhost:8080/h2-console`
3. Verify JDBC URL: `jdbc:h2:mem:devdb`
4. Check if H2 console is enabled in `application.properties`

### Data Disappeared?

**Problem**: All data is gone after restart

**Explanation**: H2 is configured as in-memory database
- Data is stored in RAM only
- Lost on application restart
- This is intentional for development

**Solution**: If you need persistent data, change to file-based H2:
```properties
spring.datasource.url=jdbc:h2:file:./data/devdb
```

### Query Not Working?

**Problem**: SQL query returns error

**Tips**:
- H2 SQL syntax is slightly different from other databases
- Use `FORMATDATETIME()` instead of `DATE_FORMAT()`
- Use `||` for string concatenation
- Use `DATEADD()` for date arithmetic
- Check H2 documentation: http://www.h2database.com/html/functions.html

---

## Summary

### When to Use H2 Console

✅ **Use for:**
- Development and debugging
- Testing SQL queries
- Creating test data
- Analyzing data issues
- Learning database structure
- Quick data fixes

❌ **Don't use for:**
- Production data management
- Regular user operations
- Bypassing application security
- Automated tasks (use APIs instead)

### Best Practices

1. ✅ Use H2 Console during development only
2. ✅ Disable in production environments
3. ✅ Always test queries on test data first
4. ✅ Document any manual changes made
5. ✅ Use transactions for multiple updates
6. ✅ Back up data before major changes (if using file-based H2)
7. ✅ Keep credentials secure
8. ✅ Log all administrative actions

---

**Last Updated**: November 9, 2025  
**Database Type**: H2 In-Memory  
**Console URL**: http://localhost:8080/h2-console  
**Default Credentials**: SA / (empty password)

---

## Additional Resources

- **H2 Documentation**: http://www.h2database.com/html/main.html
- **SQL Tutorial**: https://www.w3schools.com/sql/
- **Spring Boot H2**: https://spring.io/guides/gs/accessing-data-h2/
- **BCrypt Password Encoder**: https://bcrypt-generator.com/

For questions or issues, consult the development team or check application logs.
