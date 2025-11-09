#!/usr/bin/env bash
set -euo pipefail

# run-local.sh
# Run existing built jar with an env file. Assumes jar is already built under target/.
# Usage: ./run-local.sh [path-to-env-file]

ENV_FILE=${1:-./.env}

echo "Using env file: ${ENV_FILE}"
if [ -f "$ENV_FILE" ]; then
  # Load env file robustly (preserve quoted values)
  set -a
  # shellcheck disable=SC1090
  . "$ENV_FILE"
  set +a
fi

JAR=$(ls target/*.jar | head -n1)
if [ -z "$JAR" ]; then
  echo "No jar found in target/. Build first with mvn package" >&2
  exit 1
fi

echo "Running $JAR"
mkdir -p logs
nohup java ${JAVA_OPTS:-} -jar "$JAR" >> logs/app.log 2>&1 &
echo $! > run.pid
echo "Started (pid=$(cat run.pid)). Logs: logs/app.log"
