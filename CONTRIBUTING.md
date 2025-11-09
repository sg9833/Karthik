# 🤝 Contributing to Student Certificate Management System

Thank you for considering contributing to this project! This document provides guidelines for setting up the development environment and contributing code.

## 📋 Prerequisites for Development

Before you start, ensure you have:
- ✅ Java 21 installed
- ✅ Maven 3.9+ installed
- ✅ Git installed
- ✅ A GitHub account
- ✅ Basic knowledge of Spring Boot and JavaFX

## 🚀 Getting Started

### 1. Fork the Repository

Click the "Fork" button at the top right of the repository page.

### 2. Clone Your Fork

```bash
git clone https://github.com/YOUR_USERNAME/Karthik.git
cd Karthik
```

### 3. Add Upstream Remote

```bash
git remote add upstream https://github.com/ORIGINAL_OWNER/Karthik.git
```

### 4. Run First-Time Setup

```bash
./first-time-setup.sh
```

This will:
- Check and install prerequisites
- Install all dependencies
- Create necessary directories
- Verify the setup

### 5. Create a Feature Branch

```bash
git checkout -b feature/your-feature-name
```

Branch naming conventions:
- `feature/` - New features
- `bugfix/` - Bug fixes
- `docs/` - Documentation updates
- `refactor/` - Code refactoring
- `test/` - Adding tests

## 💻 Development Workflow

### Running the Application

#### Option 1: Using Scripts (Recommended)
```bash
./start-app.sh
```

#### Option 2: Manual Run
```bash
# Terminal 1 - Backend
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Terminal 2 - Frontend
cd javafx-client
mvn javafx:run -Djavafx.platform=mac-aarch64
```

### Making Changes

1. **Backend Changes**: Edit files in `src/main/java/com/example/studentcertificates/`
2. **Frontend Changes**: Edit files in `javafx-client/src/main/java/com/example/`
3. **UI Changes**: Edit FXML files in `javafx-client/src/main/resources/fxml/`
4. **Styles**: Edit CSS in `javafx-client/src/main/resources/css/`

### Testing Your Changes

```bash
# Run backend tests
mvn test

# Run frontend tests
cd javafx-client
mvn test
```

### Code Style

- Follow Java naming conventions
- Use meaningful variable and method names
- Add comments for complex logic
- Keep methods small and focused
- Write unit tests for new features

### Commit Messages

Use clear and descriptive commit messages:

```bash
# Good examples
git commit -m "Add certificate approval notification feature"
git commit -m "Fix login button alignment in student dashboard"
git commit -m "Refactor authentication service for better error handling"

# Bad examples
git commit -m "fixed stuff"
git commit -m "updates"
git commit -m "asdf"
```

## 🧪 Testing Guidelines

### Writing Tests

1. **Unit Tests**: Test individual methods/classes
   ```java
   @Test
   void shouldCreateCertificate() {
       // Given
       Certificate cert = new Certificate();
       
       // When
       Certificate saved = certificateService.save(cert);
       
       // Then
       assertNotNull(saved.getId());
   }
   ```

2. **Integration Tests**: Test API endpoints
   ```java
   @SpringBootTest
   @AutoConfigureMockMvc
   class CertificateControllerTest {
       // Test implementation
   }
   ```

### Running Tests

```bash
# All tests
mvn test

# Specific test class
mvn test -Dtest=CertificateServiceTest

# With coverage
mvn test jacoco:report
```

## 📝 Pull Request Process

### 1. Update Your Branch

Before submitting, sync with upstream:

```bash
git fetch upstream
git rebase upstream/main
```

### 2. Push to Your Fork

```bash
git push origin feature/your-feature-name
```

### 3. Create Pull Request

1. Go to your fork on GitHub
2. Click "New Pull Request"
3. Select your feature branch
4. Fill in the PR template:

```markdown
## Description
Brief description of changes

## Type of Change
- [ ] Bug fix
- [ ] New feature
- [ ] Breaking change
- [ ] Documentation update

## Testing
- [ ] Tests pass locally
- [ ] Added new tests
- [ ] Manual testing performed

## Screenshots (if applicable)
Add screenshots here

## Checklist
- [ ] Code follows project style guidelines
- [ ] Self-reviewed the code
- [ ] Commented complex code
- [ ] Updated documentation
- [ ] No new warnings
```

### 4. Code Review

- Respond to feedback promptly
- Make requested changes
- Update your PR by pushing to the same branch

### 5. Merge

Once approved, a maintainer will merge your PR.

## 🐛 Reporting Bugs

### Before Reporting

1. Check if the bug is already reported
2. Try to reproduce it consistently
3. Check `backend.log` for errors

### Bug Report Template

```markdown
**Describe the bug**
A clear description of the bug

**To Reproduce**
Steps to reproduce:
1. Go to '...'
2. Click on '...'
3. See error

**Expected behavior**
What should happen

**Screenshots**
Add screenshots if applicable

**Environment:**
- OS: [e.g., macOS 14.0]
- Java Version: [e.g., 21]
- Maven Version: [e.g., 3.9.5]

**Logs**
```
Paste relevant logs from backend.log
```
```

## 💡 Feature Requests

### Feature Request Template

```markdown
**Is your feature related to a problem?**
Description of the problem

**Describe the solution**
How should it work?

**Describe alternatives**
Other solutions you've considered

**Additional context**
Any other information
```

## 🏗️ Project Structure

```
src/
├── main/
│   ├── java/com/example/studentcertificates/
│   │   ├── controller/     # REST API endpoints
│   │   ├── model/         # Entity models
│   │   ├── repository/    # Data access layer
│   │   ├── service/       # Business logic
│   │   ├── security/      # Security config
│   │   └── config/        # Spring configuration
│   └── resources/
│       ├── application*.properties
│       └── data.sql
└── test/                  # Test files

javafx-client/src/main/
├── java/com/example/
│   ├── controllers/       # JavaFX controllers
│   ├── models/           # Data models
│   ├── services/         # API services
│   └── utils/            # Utilities
└── resources/
    ├── fxml/             # UI layouts
    └── css/              # Styles
```

## 📚 Resources

### Learning Resources
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [JavaFX Documentation](https://openjfx.io/)
- [JWT Guide](https://jwt.io/introduction)
- [Maven Guide](https://maven.apache.org/guides/)

### Tools
- [IntelliJ IDEA](https://www.jetbrains.com/idea/) (Recommended IDE)
- [VS Code](https://code.visualstudio.com/) with Java extensions
- [Postman](https://www.postman.com/) for API testing
- [Scene Builder](https://gluonhq.com/products/scene-builder/) for FXML editing

## ❓ Questions?

- Check existing [Issues](https://github.com/ORIGINAL_OWNER/Karthik/issues)
- Review [SETUP.md](SETUP.md) for setup help
- Check [QUICK_START.md](QUICK_START.md) for quick reference

## 📜 Code of Conduct

- Be respectful and inclusive
- Provide constructive feedback
- Focus on the code, not the person
- Help others learn and grow

## 🎉 Recognition

Contributors will be recognized in:
- README.md Contributors section
- Release notes
- Project documentation

Thank you for contributing! 🚀
