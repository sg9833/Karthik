#!/usr/bin/env bash
set -euo pipefail

# stop-local.sh
# Stop the locally started application (expects run.pid)

if [ ! -f run.pid ]; then
  echo "No run.pid found in current directory. Can't stop." >&2
  exit 1
fi

PID=$(cat run.pid)
if kill -0 "$PID" 2>/dev/null; then
  echo "Stopping pid $PID"
  kill "$PID"
  rm -f run.pid
  echo "Stopped"
else
  echo "Process $PID not running. Removing stale run.pid"
  rm -f run.pid
fi
