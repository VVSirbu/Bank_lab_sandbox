# Deploy Lexora Bank

This project can be deployed to a small VPS with Docker Compose.

## 1. Install Docker on the server

For Ubuntu servers:

```bash
sudo apt update
sudo apt install -y ca-certificates curl
sudo install -m 0755 -d /etc/apt/keyrings
sudo curl -fsSL https://download.docker.com/linux/ubuntu/gpg -o /etc/apt/keyrings/docker.asc
sudo chmod a+r /etc/apt/keyrings/docker.asc
echo "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.asc] https://download.docker.com/linux/ubuntu $(. /etc/os-release && echo "$VERSION_CODENAME") stable" | sudo tee /etc/apt/sources.list.d/docker.list > /dev/null
sudo apt update
sudo apt install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin
```

Check:

```bash
docker --version
docker compose version
```

If your server runs Debian instead of Ubuntu, use Docker's Debian repository instructions or tell me the OS version and I will adapt this section.

## 2. Create a deploy user or use your SSH user

The GitHub Action deploys to:

```text
/opt/lexora-bank
```

Make sure your SSH user can run Docker. For a non-root user:

```bash
sudo usermod -aG docker $USER
```

Then log out and log in again.

## 3. Add GitHub repository secrets

In GitHub: `Settings -> Secrets and variables -> Actions -> New repository secret`.

Required:

| Secret | Example |
| --- | --- |
| `SSH_HOST` | `123.123.123.123` |
| `SSH_USER` | `root` or `deploy` |
| `SSH_PRIVATE_KEY` | private SSH key for deploy |
| `JWT_SECRET` | long random secret for JWT signing |
| `POSTGRES_PASSWORD` | strong password for PostgreSQL |

Optional:

| Secret | Default |
| --- | --- |
| `SSH_PORT` | `22` |
| `APP_PORT` | `8585` |
| `POSTGRES_DB` | `lexora_bank` |
| `POSTGRES_USER` | `lexora` |
| `DOCKER_PLATFORM` | `linux/arm64` |

Check server CPU architecture:

```bash
uname -m
```

Use:

- `linux/arm64` for `aarch64` / ARM64 servers.
- `linux/amd64` for `x86_64` servers.

## 4. Deploy

Push to `master`, or run the workflow manually from the GitHub Actions tab.

After deployment:

```text
https://api.example.com/swagger-ui.html
https://api.example.com/api/project-info
```

The app is also bound to localhost on the server:

```text
http://localhost:8585/api/project-info
```

Public HTTPS is handled by the server's existing nginx.

## PostgreSQL data

Docker Compose runs PostgreSQL in a separate container and stores data in the `postgres-data` named volume.

Do not use this command unless you intentionally want to delete database data:

```bash
cd /opt/lexora-bank
docker compose down -v
```

Use this for ordinary restarts:

```bash
cd /opt/lexora-bank
docker compose down
docker compose up -d
```

If you are upgrading from the old H2 setup, data is not migrated automatically. PostgreSQL will start with a fresh database unless you export and import data manually.

## Domain and HTTPS with existing nginx

The server already uses nginx for other projects, so Lexora Bank should not bind public ports `80` and `443` directly. Docker Compose binds the app only to `127.0.0.1:8585`, and nginx proxies the public domain to that local port.

1. Create a DNS `A` record:

```text
DOMAIN -> SERVER_IP
```

Example:

```text
api.example.com -> 123.123.123.123
```

2. If your DNS provider also has an `AAAA` record, add it only when the server has IPv6 configured. A wrong `AAAA` record can break certificate issuing.

3. Make sure ports `80` and `443` are open on the server or Hetzner firewall:

```bash
sudo ufw allow 80/tcp
sudo ufw allow 443/tcp
```

If you use Hetzner Cloud Firewall, also allow inbound TCP `80` and `443` there.

4. Create nginx config:

```bash
sudo nano /etc/nginx/sites-available/lexora-bank
```

Use this config, replacing `api.example.com` with your real domain:

```nginx
server {
    listen 80;
    server_name api.example.com;

    location / {
        proxy_pass http://127.0.0.1:8585;
        proxy_http_version 1.1;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

The same template is available in `deploy/nginx-lexora-bank.conf`.

5. Enable the site:

```bash
sudo ln -s /etc/nginx/sites-available/lexora-bank /etc/nginx/sites-enabled/lexora-bank
sudo nginx -t
sudo systemctl reload nginx
```

6. Install certbot and issue HTTPS certificate:

```bash
sudo apt update
sudo apt install -y certbot python3-certbot-nginx
sudo certbot --nginx -d api.example.com
```

7. Check:

```bash
curl -I https://api.example.com/swagger-ui.html
```

If nginx returns `502 Bad Gateway`, check that the app is running:

```bash
cd /opt/lexora-bank
docker compose ps
curl http://localhost:8585/api/project-info
```
If certbot cannot issue a certificate, check DNS:

```bash
dig +short api.example.com
```
