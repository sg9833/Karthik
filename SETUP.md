# 🚀 Setup Guide for Student Certificate Management System

This guide will help you set up the project on your Mac after downloading it from GitHub.

## 📋 Prerequisites

Before running the application, you need to install the following:

### 1. **Java 21** (Required)
```bash
# Check if Java is installed
java -version

# If not installed or wrong version, install Java 21 via Homebrew
brew install openjdk@21

# Add to your shell profile (~/.zshrc or ~/.bash_profile)
echo 'export PATH="/opt/homebrew/opt/openjdk@21/bin:$PATH"' >> ~/.zshrc
source ~/.zshrc

# Verify installation
java -version  # Should show version 21
```

### 2. **Maven 3.9+** (Required)
```bash
# Check if Maven is installed
mvn -version

# If not installed, install via Homebrew
brew install maven

# Verify installation
mvn -version
```

### 3. **Git** (Required)
```bash
# Check if Git is installed
git --version

# If not installed
brew install git
```

### 4. **curl** (Usually pre-installed on Mac)
```bash
# Verify curl is available
curl --version
```

---

## 📥 Initial Setup Steps

### Step 1: Clone or Download the Repository

If you haven't already:
```bash
# Clone via HTTPS
git clone https://github.com/YOUR_USERNAME/Karthik.git
cd Karthik

# OR if you downloaded ZIP, extract and navigate to it
cd Karthik
```

### Step 2: Make Scripts Executable

The project uses shell scripts that need execution permissions:
```bash
chmod +x start-app.sh
chmod +x stop-app.sh
```

### Step 3: Install Dependencies

Build the project and download all dependencies:
```bash
# Install backend dependencies
mvn clean install -DskipTests

# Install frontend dependencies
cd javafx-client
mvn clean install -DskipTests
cd ..
```

This will download all required libraries (Spring Boot, JavaFX, etc.). This might take a few minutes on first run.

### Step 4: Create Required Directories

Ensure upload directories exist:
```bash
mkdir -p uploads/certificates
mkdir -p logs
```

---

## 🎯 Running the Application

### Quick Start (Recommended)

Simply run:
```bash
./start-app.sh
```

This single command will:
- ✅ Set up Java 21 environment
- ✅ Start the Spring Boot backend
- ✅ Wait for backend to be ready
- ✅ Create test user accounts
- ✅ Launch the JavaFX frontend

### Stopping the Application

```bash
./stop-app.sh
```

---

## 👥 Test Accounts

After the first run, these accounts will be automatically created:

**Student Account:**
- Username: `student_demo`
- Password: `studentPass1!`

**Teacher Account:**
- Username: `teacher_demo`
- Password: `teacherPass1!`

**Admin Account:**
- Username: `admin_demo`
- Password: `AdminPass1!`

---

## 🔧 Common Issues & Solutions

### Issue 1: "Java 21 not found"

**Solution:**
```bash
# Install Java 21
brew install openjdk@21

# Set JAVA_HOME
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
```

### Issue 2: "Port 8080 already in use"

**Solution:**
```bash
# Stop any existing processes
./stop-app.sh

# Or manually find and kill the process
lsof -i :8080
kill -9 <PID>

# Then restart
./start-app.sh
```

### Issue 3: "mvn: command not found"

**Solution:**
```bash
# Install Maven
brew install maven

# Verify
mvn -version
```

### Issue 4: "Permission denied" when running scripts

**Solution:**
```bash
chmod +x start-app.sh
chmod +x stop-app.sh
```

### Issue 5: JavaFX window doesn't open

**Solution:**
```bash
# Clean and rebuild
cd javafx-client
mvn clean install
cd ..

# Try starting again
./start-app.sh
```

### Issue 6: Backend fails to start

**Solution:**
```bash
# Check the logs
cat backend.log

# Common fixes:
# 1. Clear target directories
mvn clean

# 2. Rebuild
mvn install -DskipTests

# 3. Check if port 8080 is free
lsof -i :8080
```

### Issue 7: Database errors

The application uses H2 in-memory database in dev mode, so no external database setup is needed. If you see database errors:

```bash
# Delete existing database files (if any)
rm -rf *.mv.db *.trace.db

# Restart the application
./stop-app.sh
./start-app.sh
```

---

## 🌐 Access URLs

After successful startup:

- **JavaFX Client**: Opens automatically
- **Backend API**: http://localhost:8080
- **H2 Console**: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:devdb`
  - Username: `sa`
  - Password: _(leave empty)_

---

## 📝 Manual Run (If Scripts Don't Work)

### Terminal 1 - Backend:
```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### Terminal 2 - Frontend:
```bash
cd javafx-client
mvn javafx:run -Djavafx.platform=mac-aarch64
```

### Terminal 3 - Create Users:
```bash
# Wait for backend to start, then:

# Create Student
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"student_demo","password":"studentPass1!","email":"student_demo@example.com","fullName":"Demo Student","role":"STUDENT"}'

# Create Admin
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"admin_demo","password":"AdminPass1!","email":"admin_demo@example.com","fullName":"Demo Admin","role":"TEACHER"}'
```

---

## 🧪 Testing the Application

### Test Backend is Running:
```bash
curl http://localhost:8080/api/auth/health || echo "Check if endpoint exists"
```

### View Logs:
```bash
# Real-time backend logs
tail -f backend.log

# Or check full log
cat backend.log
```

---

## 📂 Project Structure

```
Karthik/
├── src/                          # Backend Spring Boot source
│   ├── main/java/               # Java source files
│   └── main/resources/          # Configuration files
├── javafx-client/               # Frontend JavaFX application
│   ├── src/main/java/          # JavaFX controllers
│   └── src/main/resources/     # FXML files and CSS
├── uploads/                     # Certificate uploads directory
├── logs/                        # Application logs
├── start-app.sh                # 🚀 Start script
├── stop-app.sh                 # 🛑 Stop script
├── QUICK_START.md              # Quick reference
└── pom.xml                     # Maven configuration
```

---

## ⚙️ Technology Stack

- **Java**: 21
- **Backend**: Spring Boot 3.2.12
- **Frontend**: JavaFX 20
- **Database**: H2 (in-memory for dev)
- **Security**: Spring Security + JWT
- **Build Tool**: Maven 3.9+

---

## 🐛 Still Having Issues?

1. **Check logs**: `cat backend.log`
2. **Clean everything**:
   ```bash
   mvn clean
   rm -rf target/ javafx-client/target/
   rm -f backend.pid run.pid
   mvn install -DskipTests
   ```
3. **Verify Java version**: `java -version` (must be 21)
4. **Verify Maven version**: `mvn -version` (must be 3.9+)
5. **Check environment**:
   ```bash
   echo $JAVA_HOME
   /usr/libexec/java_home -V  # List all Java versions
   ```

---

## 📚 Additional Documentation

- **QUICK_START.md** - Quick reference guide
- **API_TESTING.md** - API testing examples
- **H2_DATABASE_GUIDE.md** - Database information

---

## 💡 Tips

1. **First run takes time**: Maven needs to download all dependencies (200+ MB)
2. **Keep logs**: Check `backend.log` if something goes wrong
3. **Clean builds**: If strange errors occur, run `mvn clean install`
4. **Restart fresh**: Use `./stop-app.sh` then `./start-app.sh`

---

## ✅ Checklist for First-Time Setup

- [ ] Java 21 installed and verified
- [ ] Maven 3.9+ installed and verified
- [ ] Repository cloned/downloaded
- [ ] Scripts made executable (`chmod +x *.sh`)
- [ ] Dependencies installed (`mvn clean install`)
- [ ] Directories created (`uploads/`, `logs/`)
- [ ] Application started (`./start-app.sh`)
- [ ] Can login with test accounts

---

**Happy Coding! 🎓**

If you encounter any issues not covered here, please check the logs in `backend.log` or create an issue on GitHub.
