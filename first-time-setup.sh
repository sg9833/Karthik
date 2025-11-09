#!/bin/bash

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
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

clear
print_header "   Student Certificate System - First-Time Setup          "
echo ""

# Step 1: Check Java
print_info "Checking Java installation..."
if command -v java &> /dev/null; then
    JAVA_VERSION=$(java -version 2>&1 | head -n 1)
    print_success "Java found: $JAVA_VERSION"
    
    # Check if Java 21 is available
    if /usr/libexec/java_home -v 21 &> /dev/null; then
        print_success "Java 21 is available"
        export JAVA_HOME=$(/usr/libexec/java_home -v 21)
    else
        print_warning "Java 21 not found. Attempting to install..."
        if command -v brew &> /dev/null; then
            print_info "Installing Java 21 via Homebrew..."
            brew install openjdk@21
            
            # Add to PATH
            echo 'export PATH="/opt/homebrew/opt/openjdk@21/bin:$PATH"' >> ~/.zshrc
            source ~/.zshrc
            
            export JAVA_HOME=$(/usr/libexec/java_home -v 21 2>/dev/null)
            if [ ! -z "$JAVA_HOME" ]; then
                print_success "Java 21 installed successfully"
            else
                print_error "Failed to install Java 21. Please install manually."
                exit 1
            fi
        else
            print_error "Homebrew not found. Please install Java 21 manually:"
            echo "  brew install openjdk@21"
            exit 1
        fi
    fi
else
    print_error "Java not found!"
    if command -v brew &> /dev/null; then
        print_info "Installing Java 21 via Homebrew..."
        brew install openjdk@21
        print_success "Java 21 installed"
    else
        print_error "Please install Homebrew first:"
        echo '  /bin/bash -c "$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)"'
        exit 1
    fi
fi

# Step 2: Check Maven
print_info "Checking Maven installation..."
if command -v mvn &> /dev/null; then
    MVN_VERSION=$(mvn -version | head -n 1)
    print_success "Maven found: $MVN_VERSION"
else
    print_warning "Maven not found. Installing..."
    if command -v brew &> /dev/null; then
        brew install maven
        print_success "Maven installed successfully"
    else
        print_error "Please install Maven manually: brew install maven"
        exit 1
    fi
fi

# Step 3: Make scripts executable
print_info "Making scripts executable..."
chmod +x start-app.sh
chmod +x stop-app.sh
print_success "Scripts are now executable"

# Step 4: Create required directories
print_info "Creating required directories..."
mkdir -p uploads/certificates
mkdir -p logs
print_success "Directories created"

# Step 5: Install dependencies
print_header "                Installing Dependencies                   "
print_info "This may take a few minutes on first run..."

# Clean any previous builds
print_info "Cleaning previous builds..."
mvn clean > /dev/null 2>&1

# Install backend dependencies
print_info "Installing backend dependencies..."
if mvn install -DskipTests; then
    print_success "Backend dependencies installed"
else
    print_error "Failed to install backend dependencies"
    print_info "Try running: mvn clean install -DskipTests -U"
    exit 1
fi

# Install frontend dependencies
print_info "Installing frontend dependencies..."
cd javafx-client
if mvn install -DskipTests; then
    print_success "Frontend dependencies installed"
else
    print_error "Failed to install frontend dependencies"
    exit 1
fi
cd ..

# Final summary
echo ""
print_header "              🎉 Setup Complete! 🎉                         "
echo ""
echo -e "${WHITE}Next Steps:${NC}"
echo -e "  ${GREEN}1.${NC} Run ${CYAN}./start-app.sh${NC} to start the application"
echo -e "  ${GREEN}2.${NC} Login with test account:"
echo -e "      Username: ${YELLOW}student_demo${NC}"
echo -e "      Password: ${YELLOW}studentPass1!${NC}"
echo ""
echo -e "${WHITE}Quick Commands:${NC}"
echo -e "  ${GREEN}►${NC} Start:  ${CYAN}./start-app.sh${NC}"
echo -e "  ${GREEN}►${NC} Stop:   ${CYAN}./stop-app.sh${NC}"
echo -e "  ${GREEN}►${NC} Logs:   ${CYAN}tail -f backend.log${NC}"
echo ""
echo -e "${WHITE}Documentation:${NC}"
echo -e "  ${GREEN}►${NC} Setup Guide:  ${CYAN}SETUP.md${NC}"
echo -e "  ${GREEN}►${NC} Quick Start:  ${CYAN}QUICK_START.md${NC}"
echo -e "  ${GREEN}►${NC} API Testing:  ${CYAN}API_TESTING.md${NC}"
echo ""
echo -e "${MAGENTA}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo -e "${WHITE}Ready to launch! Run: ${CYAN}./start-app.sh${NC}"
echo -e "${MAGENTA}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo ""
