# Student Certificate Management System

## 🚀 Quick Start

### Start the Application
```bash
./start-app.sh
```

This single command will:
- ✅ Check and configure Java 21
- ✅ Start the Spring Boot backend
- ✅ Wait for backend to be ready
- ✅ Create test user accounts
- ✅ Launch the JavaFX frontend

### Stop the Application
```bash
./stop-app.sh
```

This will cleanly stop both backend and frontend.

---

## 👥 Test Accounts

**Student Account:**
- Username: `student_demo`
- Password: `studentPass1!`

**Admin Account:**
- Username: `admin_demo`
- Password: `AdminPass1!`

---

## 🔗 Access URLs

- **JavaFX Client**: Automatically opens
- **Backend API**: http://localhost:8080
- **H2 Console**: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:devdb`
  - Username: `SA`
  - Password: _(leave empty)_

---

## 📁 Supported Upload Formats

- PDF (`.pdf`)
- PNG (`.png`)
- JPEG (`.jpg`, `.jpeg`)

---

## 📋 Features

### Student Dashboard
- Upload certificates (PDF/Image)
- View submitted certificates
- Track approval status
- View statistics and timeline

### Admin/Teacher Dashboard
- Approve/Reject certificates
- View all student submissions
- Add comments to certificates
- Manage student records

---

## 🛠️ Manual Commands

If you prefer to run components separately:

### Backend Only
```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### Frontend Only
```bash
cd javafx-client
mvn javafx:run -Djavafx.platform=mac-aarch64
```

### Create Users
```bash
# Student
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"student_demo","password":"studentPass1!","email":"student_demo@example.com","fullName":"Demo Student","role":"STUDENT"}'

# Admin
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"admin_demo","password":"AdminPass1!","email":"admin_demo@example.com","fullName":"Demo Admin","role":"TEACHER"}'
```

---

## 📝 Logs

Backend logs are saved to `backend.log`:
```bash
tail -f backend.log
```

---

## ⚙️ Technology Stack

- **Backend**: Spring Boot 3.2.12, Spring Security, JWT, H2 Database
- **Frontend**: JavaFX 20
- **Build**: Maven 3.9.11
- **Java**: Java 21

---

## 🐛 Troubleshooting

### Port 8080 already in use
```bash
./stop-app.sh
# Wait a few seconds
./start-app.sh
```

### Backend won't start
Check logs:
```bash
cat backend.log
```

### Frontend won't open
Make sure JavaFX dependencies are installed:
```bash
cd javafx-client
mvn clean install
```

---

## 📚 Project Structure

```
.
├── src/                          # Backend source code
│   ├── main/java/               # Java sources
│   └── main/resources/          # Application properties
├── javafx-client/               # Frontend source code
│   ├── src/main/java/          # JavaFX controllers
│   └── src/main/resources/     # FXML and CSS
├── start-app.sh                # 🚀 Start everything
├── stop-app.sh                 # 🛑 Stop everything
└── backend.log                 # Backend logs
```

---

## 📞 Support

For issues or questions, check:
1. `backend.log` for backend errors
2. Terminal output for frontend errors
3. H2 Console for database inspection

---

**Happy Certificate Managing! 🎓**
