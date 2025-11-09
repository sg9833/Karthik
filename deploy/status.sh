#!/usr/bin/env zsh
# Shows whether the application is running and prints last few log lines
# Usage: ./deploy/status.sh [lines]

set -euo pipefail

BASEDIR="$(cd "$(dirname "$0")/.." && pwd)"
PIDFILE="$BASEDIR/deploy/app.pid"
LOGFILE="$BASEDIR/logs/app.log"
LINES=${1:-25}

if [[ -f "$PIDFILE" ]]; then
  PID=$(cat "$PIDFILE" 2>/dev/null || echo "")
  if [[ -n "$PID" ]] && kill -0 "$PID" >/dev/null 2>&1; then
    echo "Application is running (pid=$PID)."
  else
    echo "PID file exists but process not running (stale pid: $PID)."
  fi
else
  echo "Application is not running (no PID file at $PIDFILE)."
fi

if [[ -f "$LOGFILE" ]]; then
  echo "\nLast $LINES lines from log ($LOGFILE):"
  tail -n "$LINES" "$LOGFILE"
else
  echo "No log file found at $LOGFILE"
fi
