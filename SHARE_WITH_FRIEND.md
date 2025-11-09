# 📧 Setup Instructions for Your Friend

**Hey! Thanks for trying out the Student Certificate Management System!** 👋

After downloading the project from GitHub, follow these steps to get it running on your Mac.

---

## 🎯 TL;DR - Three Commands to Run

```bash
# 1. Install prerequisites
brew install openjdk@21 maven

# 2. Run automated setup
cd Karthik
./first-time-setup.sh

# 3. Start the app
./start-app.sh
```

Done! Login with `student_demo` / `studentPass1!`

---

## 📝 Detailed Steps

### Before You Start

Make sure you have Homebrew installed. If not:
```bash
/bin/bash -c "$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)"
```

### Step 1: Install Java 21 and Maven

Open Terminal and run:
```bash
# Install Java 21
brew install openjdk@21

# Install Maven
brew install maven

# Configure Java path
echo 'export PATH="/opt/homebrew/opt/openjdk@21/bin:$PATH"' >> ~/.zshrc
source ~/.zshrc

# Verify (should show Java 21 and Maven 3.9+)
java -version
mvn -version
```

### Step 2: Navigate to Project

```bash
cd Karthik  # or wherever you extracted the project
```

### Step 3: Run Automated Setup

This script will handle everything automatically:
```bash
chmod +x first-time-setup.sh
./first-time-setup.sh
```

**What it does:**
- ✅ Checks Java and Maven installation
- ✅ Downloads all dependencies (takes 2-5 minutes first time)
- ✅ Creates required directories
- ✅ Builds the project
- ✅ Verifies everything is ready

### Step 4: Start the Application

```bash
./start-app.sh
```

**What happens:**
- Backend starts on port 8080 (takes ~30 seconds)
- Test accounts are created automatically
- JavaFX window opens with login screen

### Step 5: Login and Test

Use these pre-created accounts:

**Student Account:**
- Username: `student_demo`
- Password: `studentPass1!`

**Admin Account:**
- Username: `admin_demo`
- Password: `AdminPass1!`

---

## 🛑 Stopping the App

When you're done:
```bash
./stop-app.sh
```

---

## 🆘 Common Issues

### "Java 21 not found"
```bash
brew install openjdk@21
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
./start-app.sh
```

### "Permission denied"
```bash
chmod +x *.sh
```

### "Port 8080 already in use"
```bash
./stop-app.sh
sleep 5
./start-app.sh
```

### "mvn: command not found"
```bash
brew install maven
```

### Application won't start
```bash
# Check the logs
cat backend.log

# Try a clean rebuild
mvn clean install -DskipTests
./start-app.sh
```

---

## 📚 Documentation Files

I've created several helpful guides:

- **GETTING_STARTED.md** - Simple 3-step guide (start here!)
- **SETUP.md** - Detailed setup with troubleshooting
- **CHECKLIST.md** - Step-by-step checklist to verify setup
- **QUICK_START.md** - Quick reference for daily use
- **FLOWCHARTS.md** - Visual process flows
- **CONTRIBUTING.md** - How to contribute

---

## 💡 What You Can Do

### As a Student:
1. Upload certificates (PDF, PNG, JPEG)
2. View your submitted certificates
3. Track approval status
4. View statistics

### As an Admin:
1. Review pending certificates
2. Approve or reject submissions
3. Add comments
4. View all students' submissions

---

## 🌐 Access Points

After starting:
- **Frontend**: Opens automatically (JavaFX window)
- **Backend API**: http://localhost:8080
- **Database Console**: http://localhost:8080/h2-console
  - URL: `jdbc:h2:mem:devdb`
  - Username: `sa`
  - Password: _(leave blank)_

---

## 🎯 Quick Test

To verify everything works:

1. **Start the app**: `./start-app.sh`
2. **Login** with `student_demo` / `studentPass1!`
3. **Upload a test certificate** (any PDF or image)
4. **Logout and login** as `admin_demo` / `AdminPass1!`
5. **Approve the certificate** you just uploaded

If all these work, you're good to go! 🎉

---

## 📞 Need Help?

1. **Check logs**: `cat backend.log` for detailed error messages
2. **Read SETUP.md**: Comprehensive troubleshooting guide
3. **Check CHECKLIST.md**: Verify you completed all steps
4. **Create GitHub Issue**: If problem persists, include:
   - Error message
   - Contents of `backend.log`
   - Output of `java -version` and `mvn -version`
   - What you've already tried

---

## 🔄 Daily Usage

After the initial setup, using the app is simple:

```bash
# Start working
./start-app.sh

# ... do your work ...

# Stop when done
./stop-app.sh
```

That's it!

---

## ⚙️ System Requirements

- **OS**: macOS (tested on Big Sur, Monterey, Ventura, Sonoma)
- **Java**: Version 21
- **Maven**: Version 3.9+
- **RAM**: 2GB minimum (4GB recommended)
- **Disk**: ~500MB for dependencies + uploads

---

## 🎉 You're All Set!

If you followed all steps and can login successfully, you're ready to use the application!

**Questions or issues?** Check the documentation files or create a GitHub issue.

**Happy coding!** 🚀

---

**P.S.** The first run will be slower as Maven downloads all dependencies (~200MB). Subsequent runs will be much faster!
