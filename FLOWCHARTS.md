# 📊 Setup Process Flow

This document provides a visual overview of the setup and running process.

## 🔄 Setup Flow

```
┌─────────────────────────────────────────────────────────────┐
│                     FIRST TIME SETUP                        │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
                    ┌──────────────────┐
                    │  Download/Clone  │
                    │    Repository    │
                    └────────┬─────────┘
                             │
                             ▼
              ┌──────────────────────────────┐
              │  Install Prerequisites       │
              │  • Java 21                   │
              │  • Maven 3.9+                │
              └────────┬─────────────────────┘
                       │
                       ▼
              ┌──────────────────────────────┐
              │  Run Setup Script            │
              │  ./first-time-setup.sh       │
              └────────┬─────────────────────┘
                       │
                       ├─────► Check Java ──────────┐
                       │                             │
                       ├─────► Check Maven ──────────┤
                       │                             │
                       ├─────► Install Dependencies ─┤
                       │                             │
                       └─────► Create Directories ───┘
                                      │
                                      ▼
                          ┌──────────────────────┐
                          │   Setup Complete!    │
                          └──────────────────────┘
```

---

## 🚀 Application Startup Flow

```
┌─────────────────────────────────────────────────────────────┐
│                    ./start-app.sh                           │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
                    ┌──────────────────┐
                    │  Configure Java  │
                    │     (Java 21)    │
                    └────────┬─────────┘
                             │
                             ▼
                    ┌──────────────────┐
                    │  Check Port 8080 │
                    └────────┬─────────┘
                             │
                    ┌────────┴────────┐
                    │                 │
              Port Free         Port In Use
                    │                 │
                    │                 ▼
                    │         ┌──────────────┐
                    │         │ Ask to       │
                    │         │ Restart?     │
                    │         └──────┬───────┘
                    │                │
                    │         ┌──────┴──────┐
                    │      Yes│            No│
                    │         │             │
                    │         ▼             ▼
                    │    Kill Process   Use Existing
                    │         │             │
                    └─────────┴─────────────┘
                              │
                              ▼
                    ┌──────────────────┐
                    │  Start Backend   │
                    │  (Spring Boot)   │
                    └────────┬─────────┘
                             │
                             ▼
                    ┌──────────────────┐
                    │ Wait for Backend │
                    │   (30 seconds)   │
                    └────────┬─────────┘
                             │
                    ┌────────┴────────┐
                    │                 │
              Backend Ready     Timeout
                    │                 │
                    │                 ▼
                    │         ┌──────────────┐
                    │         │ Show Error   │
                    │         │ Check Logs   │
                    │         └──────────────┘
                    │
                    ▼
            ┌──────────────────┐
            │ Create Test      │
            │ Accounts         │
            └────────┬─────────┘
                     │
                     ▼
            ┌──────────────────┐
            │ Start Frontend   │
            │   (JavaFX)       │
            └────────┬─────────┘
                     │
                     ▼
            ┌──────────────────┐
            │  Application     │
            │    Running!      │
            └──────────────────┘
```

---

## 🛑 Application Shutdown Flow

```
┌─────────────────────────────────────────────────────────────┐
│                    ./stop-app.sh                            │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
                    ┌──────────────────┐
                    │ Find Backend PID │
                    │ (from .pid file  │
                    │  or port 8080)   │
                    └────────┬─────────┘
                             │
                             ▼
                    ┌──────────────────┐
                    │ Stop Backend     │
                    │ (kill process)   │
                    └────────┬─────────┘
                             │
                             ▼
                    ┌──────────────────┐
                    │ Find Frontend    │
                    │ JavaFX Process   │
                    └────────┬─────────┘
                             │
                             ▼
                    ┌──────────────────┐
                    │ Stop Frontend    │
                    │ (kill process)   │
                    └────────┬─────────┘
                             │
                             ▼
                    ┌──────────────────┐
                    │ Clean PID files  │
                    └────────┬─────────┘
                             │
                             ▼
                    ┌──────────────────┐
                    │ Application      │
                    │   Stopped!       │
                    └──────────────────┘
```

---

## 🔐 Authentication Flow

```
┌─────────────────────────────────────────────────────────────┐
│                    User Opens App                           │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
                    ┌──────────────────┐
                    │  Login Screen    │
                    │  (JavaFX)        │
                    └────────┬─────────┘
                             │
                    ┌────────┴────────┐
                    │                 │
                Register          Login
                    │                 │
                    ▼                 ▼
         ┌──────────────────┐   ┌──────────────────┐
         │ POST /api/auth/  │   │ POST /api/auth/  │
         │    register      │   │     login        │
         └────────┬─────────┘   └────────┬─────────┘
                  │                       │
                  └───────────┬───────────┘
                              │
                              ▼
                    ┌──────────────────┐
                    │ Backend Validates│
                    │   Credentials    │
                    └────────┬─────────┘
                             │
                    ┌────────┴────────┐
                    │                 │
                Valid            Invalid
                    │                 │
                    ▼                 ▼
         ┌──────────────────┐   ┌──────────────────┐
         │ Generate JWT     │   │ Return Error     │
         │ Token            │   │ Message          │
         └────────┬─────────┘   └────────┬─────────┘
                  │                       │
                  ▼                       ▼
         ┌──────────────────┐   ┌──────────────────┐
         │ Return Token +   │   │ Show Error       │
         │ User Info        │   │ on Login Screen  │
         └────────┬─────────┘   └──────────────────┘
                  │
                  ▼
         ┌──────────────────┐
         │ Store Token      │
         │ in Frontend      │
         └────────┬─────────┘
                  │
                  ▼
         ┌──────────────────┐
         │ Navigate to      │
         │ Dashboard        │
         └──────────────────┘
```

---

## 📤 Certificate Upload Flow (Student)

```
Student Dashboard
        │
        ▼
┌──────────────────┐
│ Click "Upload    │
│  Certificate"    │
└────────┬─────────┘
         │
         ▼
┌──────────────────┐
│ Select File      │
│ (PDF/Image)      │
└────────┬─────────┘
         │
         ▼
┌──────────────────┐
│ Fill Details:    │
│ • Title          │
│ • Description    │
│ • Category       │
└────────┬─────────┘
         │
         ▼
┌──────────────────┐
│ Click Submit     │
└────────┬─────────┘
         │
         ▼
┌──────────────────┐
│ POST /api/       │
│ certificates     │
│ (with JWT token) │
└────────┬─────────┘
         │
         ▼
┌──────────────────┐
│ Backend:         │
│ • Validate file  │
│ • Save to disk   │
│ • Save to DB     │
└────────┬─────────┘
         │
         ▼
┌──────────────────┐
│ Return Success   │
│ + Certificate ID │
└────────┬─────────┘
         │
         ▼
┌──────────────────┐
│ Show Success     │
│ Message          │
└────────┬─────────┘
         │
         ▼
┌──────────────────┐
│ Refresh List     │
│ Status: PENDING  │
└──────────────────┘
```

---

## ✅ Certificate Approval Flow (Admin)

```
Admin Dashboard
        │
        ▼
┌──────────────────┐
│ View Pending     │
│ Certificates     │
└────────┬─────────┘
         │
         ▼
┌──────────────────┐
│ Click on         │
│ Certificate      │
└────────┬─────────┘
         │
         ▼
┌──────────────────┐
│ View Details:    │
│ • File preview   │
│ • Student info   │
│ • Submission date│
└────────┬─────────┘
         │
    ┌────┴────┐
    │         │
Approve    Reject
    │         │
    ▼         ▼
┌────────┐ ┌────────┐
│ Add    │ │ Add    │
│Comment │ │Comment │
└───┬────┘ └───┬────┘
    │          │
    ▼          ▼
┌────────┐ ┌────────┐
│ PUT    │ │ PUT    │
│ /api/  │ │ /api/  │
│ .../   │ │ .../   │
│approve │ │reject  │
└───┬────┘ └───┬────┘
    │          │
    └────┬─────┘
         │
         ▼
┌──────────────────┐
│ Backend:         │
│ • Update status  │
│ • Add comment    │
│ • Update DB      │
└────────┬─────────┘
         │
         ▼
┌──────────────────┐
│ Return Success   │
└────────┬─────────┘
         │
         ▼
┌──────────────────┐
│ Refresh List     │
│ (remove from     │
│  pending)        │
└──────────────────┘
```

---

## 🗂️ File Structure Flow

```
User uploads certificate
         │
         ▼
┌──────────────────────┐
│ File sent to backend │
│ via multipart/form   │
└──────────┬───────────┘
           │
           ▼
┌──────────────────────┐
│ CertificateController│
│ receives file        │
└──────────┬───────────┘
           │
           ▼
┌──────────────────────┐
│ FileStorageService   │
│ validates & saves    │
└──────────┬───────────┘
           │
           ▼
┌──────────────────────┐
│ Save to:             │
│ uploads/certificates/│
│ {uuid}_{filename}    │
└──────────┬───────────┘
           │
           ▼
┌──────────────────────┐
│ CertificateService   │
│ creates DB record    │
└──────────┬───────────┘
           │
           ▼
┌──────────────────────┐
│ Save to H2 Database: │
│ • ID                 │
│ • Title              │
│ • File path          │
│ • User ID            │
│ • Status (PENDING)   │
│ • Timestamps         │
└──────────────────────┘
```

---

## 🔄 Data Flow Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                       JavaFX Frontend                       │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐    │
│  │  Controllers │  │    Models    │  │   Services   │    │
│  └──────┬───────┘  └──────────────┘  └──────┬───────┘    │
│         │                                     │             │
│         └──────────────┬──────────────────────┘             │
└────────────────────────┼────────────────────────────────────┘
                         │
                         │ HTTP/REST (JSON)
                         │ + JWT Token
                         │
┌────────────────────────┼────────────────────────────────────┐
│                        │      Spring Boot Backend           │
│         ┌──────────────▼──────────────┐                     │
│         │     REST Controllers         │                     │
│         └──────────────┬──────────────┘                     │
│                        │                                     │
│         ┌──────────────▼──────────────┐                     │
│         │      Service Layer           │                     │
│         │  • Business Logic            │                     │
│         │  • Validation                │                     │
│         └──────────────┬──────────────┘                     │
│                        │                                     │
│         ┌──────────────▼──────────────┐                     │
│         │    Repository Layer          │                     │
│         │  • JPA/Hibernate             │                     │
│         └──────────────┬──────────────┘                     │
│                        │                                     │
│         ┌──────────────▼──────────────┐                     │
│         │      H2 Database             │                     │
│         │  • Users                     │                     │
│         │  • Certificates              │                     │
│         │  • Roles                     │                     │
│         └──────────────────────────────┘                     │
└─────────────────────────────────────────────────────────────┘
```

---

## 📚 Quick Reference

### Essential Commands
- **Setup**: `./first-time-setup.sh`
- **Start**: `./start-app.sh`
- **Stop**: `./stop-app.sh`
- **Logs**: `tail -f backend.log`

### Port Usage
- **8080**: Backend API
- **H2 Console**: http://localhost:8080/h2-console

### File Locations
- **Backend Code**: `src/main/java/`
- **Frontend Code**: `javafx-client/src/main/java/`
- **Config**: `src/main/resources/application*.properties`
- **Uploads**: `uploads/certificates/`
- **Logs**: `backend.log`
