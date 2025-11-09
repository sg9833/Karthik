# Deployment (non-container) helper scripts

This folder contains helper scripts and examples to deploy the `student-certificates` Spring Boot
application as a standalone JAR or as a systemd service on a Linux host.

Files:

- `build-and-run.sh` — Build (maven package) and run the produced jar in background. Writes `run.pid` and `logs/app.log`.
- `run-local.sh` — Run already-built jar using `.env` environment file.
- `stop-local.sh` — Stop the process started by the scripts (uses `run.pid`).
- `install-systemd.sh` — Create a systemd unit at `/etc/systemd/system/student-certificates.service` (requires root). Copy your jar to `/opt/student-certificates/app.jar` and create `/etc/student-certificates/.env` before enabling.
- `env.example` — Example environment variables to copy to `.env` or `/etc/student-certificates/.env`.

Quick local run (development):

1. Copy example env:

```bash
cp deploy/env.example .env
```

2. Build & run:

```bash
./deploy/build-and-run.sh .env
```

3. Tail logs:

```bash
tail -f logs/app.log
```

Stop locally:

```bash
./deploy/stop-local.sh
```

Install as systemd service (production, remote server):

1. Copy jar to `/opt/student-certificates/app.jar` on the server.
2. Place environment file at `/etc/student-certificates/.env` (create the dir and file as root).
3. Ensure log dir exists and is writable by service user:

```bash
mkdir -p /var/log/student-certificates
chown -R www-data:www-data /var/log/student-certificates /opt/student-certificates
```

4. Run the installer (as root):

```bash
sudo deploy/install-systemd.sh /etc/student-certificates/.env
sudo systemctl daemon-reload
sudo systemctl enable student-certificates
sudo systemctl start student-certificates
sudo journalctl -u student-certificates -f
```

Notes and caveats:
- These scripts are intentionally simple. For production you should:
  - Use a proper process user (not root), secure file permissions, and a secrets manager.
  - Configure log rotation and monitoring.
  - Run the app behind a reverse proxy (nginx) to handle TLS.
