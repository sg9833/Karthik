#!/usr/bin/env zsh
# Starts the application jar as a background process using a PID file and log file.
# Usage: ./deploy/run.sh [path-to-env-file]

set -euo pipefail

BASEDIR="$(cd "$(dirname "$0")/.." && pwd)"
# args: [env-file] [jar-path]
ENVFILE="${1:-$BASEDIR/.env}"
JAR="${2:-}"

# auto-detect JAR in target/ if not provided
if [[ -z "$JAR" ]]; then
  # find newest jar in target (non-sources/test jars)
  LATEST_JAR=$(ls -1t "$BASEDIR"/target/*.jar 2>/dev/null | grep -v "-sources.jar\|-javadoc.jar\|-original.jar" | head -n1 || true)
  if [[ -n "$LATEST_JAR" ]]; then
    JAR="$LATEST_JAR"
  else
    JAR="$BASEDIR/target/student-certificates-0.0.1-SNAPSHOT.jar"
  fi
fi
PIDFILE="$BASEDIR/deploy/app.pid"
LOGDIR="$BASEDIR/logs"
LOGFILE="$LOGDIR/app.log"
JAVA_CMD="${JAVA_HOME:-}" 
if [[ -n "$JAVA_CMD" && -x "$JAVA_CMD/bin/java" ]]; then
  JAVA="$JAVA_CMD/bin/java"
else
  JAVA="java"
fi

# load env file if present
if [[ -f "$ENVFILE" ]]; then
  # shellcheck disable=SC1090
  source "$ENVFILE"
fi

mkdir -p "$LOGDIR"

if [[ -f "$PIDFILE" ]]; then
  PID=$(cat "$PIDFILE" 2>/dev/null || echo "")
  if [[ -n "$PID" ]] && kill -0 "$PID" >/dev/null 2>&1; then
    echo "Application appears to be running (pid=$PID). Use deploy/status.sh or deploy/stop.sh." >&2
    exit 0
  else
    echo "Stale PID file found, removing." >&2
    rm -f "$PIDFILE"
  fi
fi

if [[ ! -f "$JAR" ]]; then
  echo "ERROR: JAR not found: $JAR" >&2
  echo "Build the project first (mvn -DskipTests package) or adjust the JAR path in deploy/run.sh" >&2
  exit 2
fi

nohup "$JAVA" -jar "$JAR" >> "$LOGFILE" 2>&1 &
PID=$!
# give it a moment
sleep 1
if kill -0 "$PID" >/dev/null 2>&1; then
  echo "$PID" > "$PIDFILE"
  echo "Started application (pid=$PID). Logs: $LOGFILE"
else
  # If the launched PID exited quickly, try to detect any running java process that matches the JAR path
  # try matching by full path first, then by JAR basename (handles relative vs absolute cmdlines)
  FOUND=$(pgrep -f "${JAR}" | head -n1 || true)
  if [[ -z "$FOUND" ]]; then
    JARNAME=$(basename "$JAR")
    FOUND=$(pgrep -f "$JARNAME" | head -n1 || true)
  fi
  if [[ -n "$FOUND" ]]; then
    echo "$FOUND" > "$PIDFILE"
    echo "Started application (detected existing pid=$FOUND) after launch. Logs: $LOGFILE"
  else
    echo "Failed to start application. Check logs: $LOGFILE" >&2
    exit 3
  fi
fi

# Smoke-check: wait for HTTP service to respond (actuator/health or root) up to 30s
HEALTH_URLS=("http://localhost:8080/actuator/health" "http://localhost:8080/health" "http://localhost:8080/")
echo "Checking service health..."
OK=0
for i in {1..30}; do
  for u in "${HEALTH_URLS[@]}"; do
    if curl -s -f -I "$u" >/dev/null 2>&1; then
      echo "Service healthy (responded at $u)"
      OK=1
      break 2
    fi
    # treat 401/403 as up (service running but secured)
    if curl -s -o /dev/null -w "%{http_code}" -I "$u" 2>/dev/null | grep -E "^(401|403)$" >/dev/null; then
      echo "Service reachable (secured) at $u"
      OK=1
      break 2
    fi
  done
  sleep 1
done
if [[ $OK -ne 1 ]]; then
  echo "Warning: service did not report healthy within 30s. Check logs: $LOGFILE" >&2
fi
