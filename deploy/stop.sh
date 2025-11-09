#!/usr/bin/env zsh
# Stops the background application started by deploy/run.sh
# Usage: ./deploy/stop.sh

set -euo pipefail

BASEDIR="$(cd "$(dirname "$0")/.." && pwd)"
PIDFILE="$BASEDIR/deploy/app.pid"

if [[ ! -f "$PIDFILE" ]]; then
  echo "No PID file found at $PIDFILE. Is the app running?" >&2
  exit 1
fi

PID=$(cat "$PIDFILE" 2>/dev/null || echo "")
if [[ -z "$PID" ]]; then
  echo "PID file exists but is empty. Removing and exiting." >&2
  rm -f "$PIDFILE"
  exit 1
fi

if ! kill -0 "$PID" >/dev/null 2>&1; then
  echo "Process $PID not running. Removing stale PID file." >&2
  rm -f "$PIDFILE"
  exit 0
fi

# Try graceful shutdown
kill "$PID" >/dev/null 2>&1 || true

# wait up to 15s
for i in {1..15}; do
  if kill -0 "$PID" >/dev/null 2>&1; then
    sleep 1
  else
    break
  fi
done

if kill -0 "$PID" >/dev/null 2>&1; then
  echo "Process did not exit after SIGTERM; sending SIGKILL." >&2
  kill -9 "$PID" >/dev/null 2>&1 || true
fi

rm -f "$PIDFILE"
echo "Stopped process $PID and removed $PIDFILE"
