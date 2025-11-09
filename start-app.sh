#!/bin/bash

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
MAGENTA='\033[0;35m'
CYAN='\033[0;36m'
WHITE='\033[1;37m'
NC='\033[0m' # No Color

# Function to print colored messages
print_header() {
    echo -e "${CYAN}╔════════════════════════════════════════════════════════════╗${NC}"
    echo -e "${CYAN}║${WHITE}  $1${CYAN}║${NC}"
    echo -e "${CYAN}╚════════════════════════════════════════════════════════════╝${NC}"
}

print_success() {
    echo -e "${GREEN}✓${NC} $1"
}

print_error() {
    echo -e "${RED}✗${NC} $1"
}

print_info() {
    echo -e "${BLUE}ℹ${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}⚠${NC} $1"
}

# Function to check if port is in use
check_port() {
    lsof -iTCP:$1 -sTCP:LISTEN -n -P > /dev/null 2>&1
    return $?
}

# Function to wait for backend
wait_for_backend() {
    print_info "Waiting for backend to start..."
    local max_attempts=30
    local attempt=0
    
    while [ $attempt -lt $max_attempts ]; do
        if check_port 8080; then
            print_success "Backend is ready!"
            return 0
        fi
        echo -n "."
        sleep 1
        ((attempt++))
    done
    
    print_error "Backend failed to start within 30 seconds"
    return 1
}

# Main script
clear
print_header "   Student Certificate Management System - Launcher       "

# Step 1: Check Java
print_info "Checking Java installation..."
if command -v java &> /dev/null; then
    JAVA_VERSION=$(java -version 2>&1 | head -n 1)
    print_success "Java found: $JAVA_VERSION"
else
    print_error "Java not found! Please install Java 21"
    exit 1
fi

# Step 2: Set Java 21
print_info "Setting JAVA_HOME to Java 21..."
export JAVA_HOME=$(/usr/libexec/java_home -v 21 2>/dev/null)
if [ -z "$JAVA_HOME" ]; then
    print_warning "Java 21 not found, using default Java"
else
    print_success "JAVA_HOME set to: $JAVA_HOME"
fi

# Step 3: Check if backend is already running
print_info "Checking if backend is already running..."
if check_port 8080; then
    print_warning "Backend already running on port 8080"
    read -p "$(echo -e ${YELLOW}Do you want to restart it? [y/N]: ${NC})" -n 1 -r
    echo
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        print_info "Stopping existing backend..."
        PID=$(lsof -iTCP:8080 -sTCP:LISTEN -t)
        kill -9 $PID 2>/dev/null
        sleep 2
        print_success "Backend stopped"
    else
        print_info "Using existing backend instance"
        SKIP_BACKEND=true
    fi
fi

# Step 4: Start Backend
if [ "$SKIP_BACKEND" != true ]; then
    print_header "                    Starting Backend                      "
    print_info "Starting Spring Boot backend..."
    
    nohup mvn spring-boot:run -Dspring-boot.run.profiles=dev > backend.log 2>&1 &
    BACKEND_PID=$!
    echo $BACKEND_PID > backend.pid
    
    print_success "Backend process started (PID: $BACKEND_PID)"
    
    if wait_for_backend; then
        print_success "Backend is running on http://localhost:8080"
    else
        print_error "Backend startup failed. Check backend.log for details"
        exit 1
    fi
fi

# Step 5: Create test users
print_header "                  Creating Test Users                     "
print_info "Checking if users already exist..."

# Try to login with student_demo
LOGIN_RESPONSE=$(curl -s -X POST http://localhost:8080/api/auth/login \
    -H "Content-Type: application/json" \
    -d '{"username":"student_demo","password":"studentPass1!"}' 2>/dev/null)

if echo "$LOGIN_RESPONSE" | grep -q "token"; then
    print_warning "Users already exist, skipping creation"
else
    print_info "Creating student_demo user..."
    STUDENT_RESPONSE=$(curl -s -X POST http://localhost:8080/api/auth/register \
        -H "Content-Type: application/json" \
        -d '{"username":"student_demo","password":"studentPass1!","email":"student_demo@example.com","fullName":"Demo Student","role":"STUDENT"}')
    
    if echo "$STUDENT_RESPONSE" | grep -q "token"; then
        print_success "student_demo created successfully"
    else
        print_error "Failed to create student_demo"
    fi
    
    print_info "Creating teacher_demo user..."
    TEACHER_RESPONSE=$(curl -s -X POST http://localhost:8080/api/auth/register \
        -H "Content-Type: application/json" \
        -d '{"username":"teacher_demo","password":"teacherPass1!","email":"teacher_demo@example.com","fullName":"Demo Teacher","role":"TEACHER"}')
    
    if echo "$TEACHER_RESPONSE" | grep -q "token"; then
        print_success "teacher_demo created successfully"
    else
        print_error "Failed to create teacher_demo"
    fi
    
    print_info "Creating admin_demo user..."
    ADMIN_RESPONSE=$(curl -s -X POST http://localhost:8080/api/auth/register \
        -H "Content-Type: application/json" \
        -d '{"username":"admin_demo","password":"AdminPass1!","email":"admin_demo@example.com","fullName":"Demo Admin","role":"ADMIN"}')
    
    if echo "$ADMIN_RESPONSE" | grep -q "token"; then
        print_success "admin_demo created successfully"
    else
        print_error "Failed to create admin_demo"
    fi
fi

# Step 6: Start Frontend
print_header "                   Starting Frontend                      "
print_info "Starting JavaFX application..."
print_warning "This will open the application window..."

cd javafx-client
mvn javafx:run -Djavafx.platform=mac-aarch64 > /dev/null 2>&1 &
FRONTEND_PID=$!
cd ..

sleep 3
print_success "Frontend started (PID: $FRONTEND_PID)"

# Final summary
echo ""
print_header "              🎉 Application Started Successfully! 🎉     "
echo ""
echo -e "${WHITE}Backend:${NC}"
echo -e "  ${GREEN}►${NC} URL: ${CYAN}http://localhost:8080${NC}"
echo -e "  ${GREEN}►${NC} H2 Console: ${CYAN}http://localhost:8080/h2-console${NC}"
echo -e "  ${GREEN}►${NC} JDBC URL: ${CYAN}jdbc:h2:mem:devdb${NC}"
echo -e "  ${GREEN}►${NC} User: ${CYAN}SA${NC} / Password: ${CYAN}(empty)${NC}"
echo ""
echo -e "${WHITE}Test Accounts:${NC}"
echo -e "  ${GREEN}►${NC} Student: ${YELLOW}student_demo${NC} / ${YELLOW}studentPass1!${NC}"
echo -e "  ${GREEN}►${NC} Teacher: ${YELLOW}teacher_demo${NC} / ${YELLOW}teacherPass1!${NC}"
echo -e "  ${GREEN}►${NC} Admin:   ${YELLOW}admin_demo${NC} / ${YELLOW}AdminPass1!${NC}"
echo ""
echo -e "${WHITE}Logs:${NC}"
echo -e "  ${GREEN}►${NC} Backend: ${CYAN}tail -f backend.log${NC}"
echo ""
echo -e "${WHITE}Supported Upload Formats:${NC}"
echo -e "  ${GREEN}►${NC} PDF (.pdf), PNG (.png), JPEG (.jpg, .jpeg)"
echo ""
echo -e "${MAGENTA}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo -e "${WHITE}To stop the application, run: ${CYAN}./stop-app.sh${NC}"
echo -e "${MAGENTA}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo ""
