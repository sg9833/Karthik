#!/usr/bin/env bash
set -euo pipefail

# install-systemd.sh
# Generate a systemd service unit for the app and enable it.
# Usage: sudo ./install-systemd.sh [path-to-env-file]

ENV_FILE=${1:-/etc/student-certificates/.env}
SERVICE_NAME=student-certificates
SERVICE_FILE=/etc/systemd/system/${SERVICE_NAME}.service

if [ "$EUID" -ne 0 ]; then
  echo "This script must be run as root to write to /etc/systemd/system" >&2
  exit 1
fi

cat > ${SERVICE_FILE} <<EOF
[Unit]
Description=Student Certificates Application
After=network.target

[Service]
Type=simple
EnvironmentFile=${ENV_FILE}
WorkingDirectory=/opt/${SERVICE_NAME}
ExecStart=/usr/bin/java ${JAVA_OPTS:-} -jar /opt/${SERVICE_NAME}/app.jar
User=www-data
Restart=on-failure
StandardOutput=append:/var/log/${SERVICE_NAME}/app.log
StandardError=append:/var/log/${SERVICE_NAME}/app.log

[Install]
WantedBy=multi-user.target
EOF

echo "Created ${SERVICE_FILE}. Copy your jar to /opt/${SERVICE_NAME}/app.jar and ensure ${ENV_FILE} exists."
echo "Create log dir and set ownership:"
echo "  mkdir -p /var/log/${SERVICE_NAME} && chown -R www-data:www-data /var/log/${SERVICE_NAME} /opt/${SERVICE_NAME}"
echo "Enable and start service:"
echo "  systemctl daemon-reload && systemctl enable ${SERVICE_NAME} && systemctl start ${SERVICE_NAME}"
