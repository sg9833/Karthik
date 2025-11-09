#!/usr/bin/env bash
set -euo pipefail

# build-and-run.sh
# Build the project with Maven and run the produced jar using an env file.
# Usage: ./build-and-run.sh [path-to-env-file]

ENV_FILE=${1:-./.env}

echo "Using env file: ${ENV_FILE}"

if [ -f "$ENV_FILE" ]; then
  # Load env file robustly (preserve quoted values)
  set -a
  # shellcheck disable=SC1090
  . "$ENV_FILE"
  set +a
fi

echo "Building project (skip tests)..."
mvn -DskipTests package

JAR=$(ls target/*.jar | head -n1)
if [ -z "$JAR" ]; then
  echo "No jar found in target/. Build failed?" >&2
  exit 1
fi

echo "Starting application: $JAR"
mkdir -p logs
nohup java ${JAVA_OPTS:-} -jar "$JAR" >> logs/app.log 2>&1 &
echo $! > run.pid
echo "Started (pid=$(cat run.pid)). Logs: logs/app.log"
