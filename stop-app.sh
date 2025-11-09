#!/bin/bash

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
WHITE='\033[1;37m'
NC='\033[0m' # No Color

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

clear
print_header "              Stopping Application                        "

# Stop backend
print_info "Stopping backend..."
if [ -f backend.pid ]; then
    BACKEND_PID=$(cat backend.pid)
    if ps -p $BACKEND_PID > /dev/null 2>&1; then
        kill $BACKEND_PID 2>/dev/null
        sleep 2
        if ps -p $BACKEND_PID > /dev/null 2>&1; then
            kill -9 $BACKEND_PID 2>/dev/null
        fi
        print_success "Backend stopped (PID: $BACKEND_PID)"
    else
        print_info "Backend not running"
    fi
    rm -f backend.pid
else
    # Try to find and kill by port
    BACKEND_PID=$(lsof -iTCP:8080 -sTCP:LISTEN -t 2>/dev/null)
    if [ ! -z "$BACKEND_PID" ]; then
        kill -9 $BACKEND_PID 2>/dev/null
        print_success "Backend stopped (PID: $BACKEND_PID)"
    else
        print_info "Backend not running"
    fi
fi

# Stop frontend
print_info "Stopping frontend..."
FRONTEND_PIDS=$(ps aux | grep "[j]avafx:run" | awk '{print $2}')
if [ ! -z "$FRONTEND_PIDS" ]; then
    echo "$FRONTEND_PIDS" | while read pid; do
        kill $pid 2>/dev/null
    done
    sleep 1
    print_success "Frontend stopped"
else
    print_info "Frontend not running"
fi

# Stop any remaining Java processes from Maven
pkill -f "javafx-maven-plugin" 2>/dev/null

echo ""
print_success "Application stopped successfully!"
echo ""
