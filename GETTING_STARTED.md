# 🚀 Quick Setup Guide for New Users

**Welcome!** This is a simple 3-step guide to get the Student Certificate Management System running on your Mac.

---

## ⚡ Super Quick Start (3 Steps)

### 1️⃣ Install Prerequisites

Open Terminal and run:
```bash
# Install Java 21
brew install openjdk@21

# Install Maven
brew install maven

# Add Java to PATH
echo 'export PATH="/opt/homebrew/opt/openjdk@21/bin:$PATH"' >> ~/.zshrc
source ~/.zshrc

# Verify installations
java -version    # Should show version 21
mvn -version     # Should show 3.9+
```

### 2️⃣ Setup Project

```bash
# Navigate to project directory
cd Karthik

# Run automated setup (does everything for you!)
chmod +x first-time-setup.sh
./first-time-setup.sh
```

### 3️⃣ Start Application

```bash
./start-app.sh
```

**That's it!** 🎉

---

## 🎯 What to Expect

After running `./start-app.sh`:

1. **Backend starts** - Wait ~30 seconds
2. **Test accounts created** automatically
3. **JavaFX window opens** - Login screen appears

### Test Accounts (Already Created!)

| Role | Username | Password |
|------|----------|----------|
| Student | `student_demo` | `studentPass1!` |
| Admin | `admin_demo` | `AdminPass1!` |

---

## 🆘 If Something Goes Wrong

### Problem: "Java 21 not found"
```bash
brew install openjdk@21
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
```

### Problem: "Port 8080 already in use"
```bash
./stop-app.sh
# Wait 5 seconds
./start-app.sh
```

### Problem: "mvn command not found"
```bash
brew install maven
```

### Problem: Scripts won't run
```bash
chmod +x *.sh
```

### Problem: Build fails
```bash
mvn clean install -DskipTests -U
```

### Check Logs
```bash
cat backend.log
```

---

## 📁 Important Files

- **README.md** - Full project documentation
- **SETUP.md** - Detailed setup with troubleshooting
- **CHECKLIST.md** - Step-by-step checklist
- **QUICK_START.md** - Quick reference guide

---

## 🎓 Using the Application

### As Student:
1. Login with `student_demo` / `studentPass1!`
2. Click "Upload Certificate"
3. Select a PDF or image file
4. Fill in certificate details
5. Submit for approval

### As Admin:
1. Login with `admin_demo` / `AdminPass1!`
2. View pending certificates
3. Click on a certificate to review
4. Approve or reject with comments

---

## 🛑 Stopping the Application

```bash
./stop-app.sh
```

---

## 💡 Tips

1. **First run takes time** - Maven downloads 200+ MB of dependencies
2. **Always check logs** - `cat backend.log` shows detailed errors
3. **Clean start** - If issues persist, run `mvn clean` then restart
4. **Ports** - Backend uses 8080, make sure it's free

---

## 📞 Need More Help?

1. **Check SETUP.md** for detailed troubleshooting
2. **Check backend.log** for error details
3. **Check CHECKLIST.md** to verify all steps
4. **Create GitHub issue** with error details

---

## 🎬 Complete Command Flow

For reference, here's what happens behind the scenes:

```bash
# 1. Install prerequisites (one-time)
brew install openjdk@21 maven

# 2. Setup (one-time)
cd Karthik
chmod +x *.sh
./first-time-setup.sh

# 3. Daily use
./start-app.sh     # Start
./stop-app.sh      # Stop
```

---

## ✅ Success Indicators

You'll know everything is working when:

- ✅ Terminal shows "Application Started Successfully!"
- ✅ Browser can access http://localhost:8080
- ✅ JavaFX window is open
- ✅ You can login with test accounts
- ✅ You can upload and view certificates

---

## 🔗 Access Points

After starting:

- **Frontend**: JavaFX window (automatic)
- **Backend API**: http://localhost:8080
- **H2 Database**: http://localhost:8080/h2-console
  - URL: `jdbc:h2:mem:devdb`
  - User: `sa`
  - Password: _(empty)_

---

## 🚀 Ready to Go!

If you can run these without errors, you're all set:

```bash
java -version      # Shows Java 21
mvn -version       # Shows Maven 3.9+
./start-app.sh     # Starts application
```

**Happy coding!** 🎉

---

**Last Updated**: November 2025
**Tested On**: macOS with Apple Silicon (M1/M2/M3)
