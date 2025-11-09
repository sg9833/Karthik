# 🎓 Student Certificate Management System

A comprehensive full-stack application for managing student certificates with role-based access control. Built with Spring Boot backend and JavaFX frontend.

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.12-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![JavaFX](https://img.shields.io/badge/JavaFX-20-blue.svg)](https://openjfx.io/)
[![Maven](https://img.shields.io/badge/Maven-3.9+-red.svg)](https://maven.apache.org/)

---

## ✨ Features

### 👨‍🎓 Student Dashboard
- 📤 Upload certificates (PDF, PNG, JPEG)
- 📋 View submitted certificates
- ✅ Track approval status (Pending, Approved, Rejected)
- 📊 View statistics and achievement timeline
- 👤 Profile management

### 👨‍🏫 Teacher/Admin Dashboard
- ✔️ Approve or reject certificate submissions
- 📝 Add comments to certificates
- 👥 View all student submissions
- 📈 View statistics and analytics
- 🔍 Filter and search certificates
- 👤 User management

### 🔐 Security Features
- JWT-based authentication
- Role-based access control (Student, Teacher, Admin)
- Secure password storage with BCrypt
- Session management
- Protected API endpoints

---

## 🚀 Quick Start

> **👋 First time here?** → See **[GETTING_STARTED.md](GETTING_STARTED.md)** for a simple 3-step setup guide!

### Prerequisites
- **Java 21** - [How to Install](#-super-quick-setup)
- **Maven 3.9+** - [How to Install](#-super-quick-setup)
- **macOS** (tested on macOS, works with other OS with adjustments)

### ⚡ Super Quick Setup

Just run this automated setup script:
```bash
cd Karthik
chmod +x first-time-setup.sh
./first-time-setup.sh
```

This will automatically:
- ✅ Check and install Java 21
- ✅ Check and install Maven
- ✅ Install all dependencies
- ✅ Create required directories
- ✅ Verify everything is ready

Then start the app:
```bash
./start-app.sh
```

### 📝 Manual Installation (Alternative)

If you prefer to do it manually:

1. **Install prerequisites:**
   ```bash
   brew install openjdk@21 maven
   export JAVA_HOME=$(/usr/libexec/java_home -v 21)
   ```

2. **Clone and setup:**
   ```bash
   git clone https://github.com/YOUR_USERNAME/Karthik.git
   cd Karthik
   chmod +x *.sh
   ```

3. **Install dependencies:**
   ```bash
   mvn clean install -DskipTests
   ```

4. **Start application:**
   ```bash
   ./start-app.sh
   ```

### Stop the Application
```bash
./stop-app.sh
```

---

## 📖 Documentation

- **[GETTING_STARTED.md](GETTING_STARTED.md)** - 🚀 Simple 3-step setup (START HERE!)
- **[SETUP.md](SETUP.md)** - 🔧 Detailed setup with troubleshooting
- **[CHECKLIST.md](CHECKLIST.md)** - ✅ Step-by-step verification checklist
- **[QUICK_START.md](QUICK_START.md)** - 📋 Quick reference guide
- **[CONTRIBUTING.md](CONTRIBUTING.md)** - 🤝 How to contribute

---

## 👥 Default Test Accounts

| Role | Username | Password |
|------|----------|----------|
| Student | `student_demo` | `studentPass1!` |
| Teacher | `teacher_demo` | `teacherPass1!` |
| Admin | `admin_demo` | `AdminPass1!` |

---

## 🌐 Access URLs

- **Frontend (JavaFX)**: Opens automatically
- **Backend API**: http://localhost:8080
- **H2 Database Console**: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:devdb`
  - Username: `sa`
  - Password: _(empty)_

---

## 📁 Project Structure

```
Karthik/
├── src/                                  # Backend (Spring Boot)
│   ├── main/
│   │   ├── java/com/example/
│   │   │   └── studentcertificates/
│   │   │       ├── controller/          # REST API controllers
│   │   │       ├── model/              # Entity models
│   │   │       ├── repository/         # JPA repositories
│   │   │       ├── service/            # Business logic
│   │   │       └── security/           # Security configuration
│   │   └── resources/
│   │       ├── application.properties   # Main config
│   │       └── application-dev.properties
│   └── test/                            # Backend tests
│
├── javafx-client/                       # Frontend (JavaFX)
│   └── src/main/
│       ├── java/com/example/
│       │   ├── controllers/            # JavaFX controllers
│       │   ├── models/                 # Data models
│       │   ├── services/               # API client services
│       │   └── utils/                  # Utility classes
│       └── resources/
│           ├── fxml/                   # UI layout files
│           └── css/                    # Stylesheets
│
├── uploads/certificates/               # Uploaded files storage
├── logs/                              # Application logs
├── backend-db/                        # Database migrations
├── deploy/                            # Deployment scripts
│
├── start-app.sh                       # 🚀 Quick start script
├── stop-app.sh                        # 🛑 Stop script
├── SETUP.md                           # Detailed setup guide
├── QUICK_START.md                     # Quick reference
└── pom.xml                           # Maven configuration
```

---

## 🛠️ Technology Stack

### Backend
- **Framework**: Spring Boot 3.2.12
- **Security**: Spring Security + JWT
- **Database**: H2 (in-memory for dev), MySQL (for production)
- **ORM**: Spring Data JPA / Hibernate
- **Validation**: Bean Validation (JSR-380)
- **Build Tool**: Maven

### Frontend
- **Framework**: JavaFX 20
- **HTTP Client**: HttpURLConnection
- **JSON Processing**: Jackson
- **UI**: FXML + CSS

---

## 🔌 API Endpoints

### Authentication
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login and get JWT token

### Certificates
- `GET /api/certificates` - Get all certificates (paginated)
- `GET /api/certificates/{id}` - Get certificate by ID
- `POST /api/certificates` - Upload new certificate
- `PUT /api/certificates/{id}/approve` - Approve certificate
- `PUT /api/certificates/{id}/reject` - Reject certificate
- `DELETE /api/certificates/{id}` - Delete certificate

### Users
- `GET /api/users/me` - Get current user profile
- `GET /api/users` - Get all users (admin only)
- `PUT /api/users/{id}` - Update user

For detailed API documentation, see [API_TESTING.md](API_TESTING.md).

---

## 💾 Database

### Development Mode (Default)
Uses **H2 in-memory database** - no external database setup required!

Access H2 Console at: http://localhost:8080/h2-console

### Production Mode
Configure MySQL in `application-prod.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/student_certificates_db
spring.datasource.username=your_username
spring.datasource.password=your_password
```

See [H2_DATABASE_GUIDE.md](H2_DATABASE_GUIDE.md) for more details.

---

## 🧪 Running Tests

```bash
# Run all tests
mvn test

# Run backend tests only
mvn test -pl .

# Run frontend tests only
cd javafx-client
mvn test
```

---

## 📦 Building for Production

```bash
# Build backend JAR
mvn clean package -DskipTests

# Run production build
java -jar target/student-certificates-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

---

## 🐛 Troubleshooting

### Common Issues

**1. "Java 21 not found"**
```bash
brew install openjdk@21
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
```

**2. "Port 8080 already in use"**
```bash
./stop-app.sh
# Wait 5 seconds
./start-app.sh
```

**3. "mvn: command not found"**
```bash
brew install maven
```

**4. Build failures**
```bash
mvn clean install -DskipTests -U
```

For more troubleshooting, see **[SETUP.md](SETUP.md)**.

---

## 📝 Development

### Running in Development Mode

**Terminal 1 - Backend:**
```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

**Terminal 2 - Frontend:**
```bash
cd javafx-client
mvn javafx:run -Djavafx.platform=mac-aarch64
```

### View Logs
```bash
# Real-time logs
tail -f backend.log

# All logs
cat backend.log
```

---

## 🐳 Docker Support

Build and run with Docker:
```bash
docker build -t student-certificates .
docker run -p 8080:8080 student-certificates
```

---

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

---

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

---

## 🙏 Acknowledgments

- Spring Boot team for the excellent framework
- OpenJFX team for JavaFX
- All contributors and users

---

## 📞 Support

- **Issues**: [GitHub Issues](https://github.com/YOUR_USERNAME/Karthik/issues)
- **Documentation**: Check [SETUP.md](SETUP.md) and [QUICK_START.md](QUICK_START.md)
- **Logs**: Always check `backend.log` for errors

---

## 🎯 Roadmap

- [ ] Email notifications for certificate approvals
- [ ] PDF generation for certificates
- [ ] Bulk certificate upload
- [ ] Advanced search and filtering
- [ ] Mobile app support
- [ ] Analytics dashboard
- [ ] Export to Excel/PDF

---

**Built with ❤️ using Spring Boot and JavaFX**

---

## 📚 Additional Resources

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [JavaFX Documentation](https://openjfx.io/)
- [JWT Introduction](https://jwt.io/introduction)
- [H2 Database](https://www.h2database.com/)

---

### ⚡ TL;DR - Get Started in 3 Steps

```bash
# 1. Install prerequisites (Java 21 + Maven)
brew install openjdk@21 maven

# 2. Clone and setup
git clone https://github.com/YOUR_USERNAME/Karthik.git
cd Karthik && chmod +x *.sh && mvn clean install -DskipTests

# 3. Run
./start-app.sh
```

Login with: `student_demo` / `studentPass1!`

---

**Need help?** Check [SETUP.md](SETUP.md) for detailed instructions! 🚀
