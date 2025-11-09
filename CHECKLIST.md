# ✅ First-Time Setup Checklist

Use this checklist to ensure you've completed all necessary steps after downloading the project.

## 📦 Installation Checklist

### Step 1: Prerequisites
- [ ] **Java 21 installed**
  ```bash
  java -version  # Should show version 21
  ```
  If not installed:
  ```bash
  brew install openjdk@21
  export JAVA_HOME=$(/usr/libexec/java_home -v 21)
  ```

- [ ] **Maven 3.9+ installed**
  ```bash
  mvn -version  # Should show 3.9 or higher
  ```
  If not installed:
  ```bash
  brew install maven
  ```

- [ ] **Git installed**
  ```bash
  git --version
  ```
  If not installed:
  ```bash
  brew install git
  ```

### Step 2: Project Setup
- [ ] **Clone/Download repository**
  ```bash
  git clone https://github.com/YOUR_USERNAME/Karthik.git
  cd Karthik
  ```

- [ ] **Make scripts executable**
  ```bash
  chmod +x *.sh
  ```

- [ ] **Create required directories**
  ```bash
  mkdir -p uploads/certificates
  mkdir -p logs
  ```

### Step 3: Install Dependencies
- [ ] **Clean any previous builds**
  ```bash
  mvn clean
  ```

- [ ] **Install backend dependencies**
  ```bash
  mvn install -DskipTests
  ```

- [ ] **Install frontend dependencies**
  ```bash
  cd javafx-client
  mvn install -DskipTests
  cd ..
  ```

### Step 4: First Run
- [ ] **Start the application**
  ```bash
  ./start-app.sh
  ```

- [ ] **Verify backend is running**
  - Open http://localhost:8080 in browser
  - You should see a login page or API response

- [ ] **Verify frontend opened**
  - JavaFX window should open automatically
  - Login screen should be visible

### Step 5: Test Login
- [ ] **Login with student account**
  - Username: `student_demo`
  - Password: `studentPass1!`

- [ ] **Login with admin account**
  - Username: `admin_demo`
  - Password: `AdminPass1!`

### Step 6: Verify Functionality
- [ ] **Upload a test certificate** (as student)
- [ ] **View certificates** (as student)
- [ ] **Approve/reject certificates** (as admin)
- [ ] **Check statistics** (both roles)

---

## 🚨 Troubleshooting Checklist

If something doesn't work, check these:

### Backend Issues
- [ ] **Check if port 8080 is available**
  ```bash
  lsof -i :8080
  ```

- [ ] **View backend logs**
  ```bash
  cat backend.log
  # or
  tail -f backend.log
  ```

- [ ] **Verify JAVA_HOME**
  ```bash
  echo $JAVA_HOME
  /usr/libexec/java_home -V
  ```

- [ ] **Clean and rebuild**
  ```bash
  mvn clean install -DskipTests -U
  ```

### Frontend Issues
- [ ] **Rebuild frontend**
  ```bash
  cd javafx-client
  mvn clean install -DskipTests
  cd ..
  ```

- [ ] **Check JavaFX dependencies**
  ```bash
  cd javafx-client
  mvn dependency:tree | grep javafx
  cd ..
  ```

### Common Fixes
- [ ] **Stop all processes**
  ```bash
  ./stop-app.sh
  ```

- [ ] **Kill any stuck processes**
  ```bash
  lsof -i :8080 | grep LISTEN | awk '{print $2}' | xargs kill -9
  ```

- [ ] **Remove generated files**
  ```bash
  rm -rf target/ javafx-client/target/
  rm -f *.pid *.log
  ```

---

## 🎯 Quick Commands Reference

### Starting & Stopping
```bash
# Start everything
./start-app.sh

# Stop everything
./stop-app.sh

# View logs in real-time
tail -f backend.log
```

### Manual Start (if scripts fail)
```bash
# Terminal 1 - Backend
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Terminal 2 - Frontend
cd javafx-client
mvn javafx:run -Djavafx.platform=mac-aarch64
```

### Testing
```bash
# Run all tests
mvn test

# Run specific test
mvn test -Dtest=CertificateServiceTest
```

### Database Access
- **H2 Console**: http://localhost:8080/h2-console
- **JDBC URL**: `jdbc:h2:mem:devdb`
- **Username**: `sa`
- **Password**: _(leave empty)_

---

## 📚 Documentation Links

- [ ] **Read README.md** - Project overview
- [ ] **Read SETUP.md** - Detailed setup guide
- [ ] **Read QUICK_START.md** - Quick reference
- [ ] **Read API_TESTING.md** - API examples
- [ ] **Read CONTRIBUTING.md** - If you want to contribute

---

## ✨ Optional Automated Setup

Instead of doing all steps manually, run:
```bash
./first-time-setup.sh
```

This script will:
- ✅ Check prerequisites
- ✅ Install missing dependencies
- ✅ Create directories
- ✅ Install all packages
- ✅ Verify setup

---

## 📞 Still Need Help?

1. **Check logs**: `cat backend.log`
2. **Search issues**: Look for similar problems on GitHub
3. **Create issue**: If problem persists, create a GitHub issue with:
   - Error message
   - Logs from `backend.log`
   - Your OS and Java version
   - Steps you've already tried

---

## ✅ Final Verification

After completing all steps, you should be able to:
- [ ] Start the app with `./start-app.sh`
- [ ] See backend running on http://localhost:8080
- [ ] See JavaFX window open
- [ ] Login with test accounts
- [ ] Upload, view, and manage certificates

---

**If all checkboxes are checked, you're ready to go! 🎉**

Run `./start-app.sh` and start using the application!
