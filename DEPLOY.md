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
| `DOMAIN` | `api.example.com` |

Optional:

| Secret | Default |
| --- | --- |
| `SSH_PORT` | `22` |
| `APP_PORT` | `8585` |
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
https://DOMAIN/swagger-ui.html
https://DOMAIN/api/project-info
```

The app is also bound to localhost on the server:

```text
http://localhost:8585/api/project-info
```

## Fix H2 volume permissions

If logs show `AccessDeniedException: /data/lexora-bank.trace.db`, the named Docker volume was created with the wrong ownership.

For a fresh training deployment where data can be deleted:

```bash
cd /opt/lexora-bank
docker compose down -v
docker compose up -d
```

This removes the old H2 volume and recreates it with the permissions from the image.

## Domain and HTTPS with Caddy

The compose file includes Caddy. Caddy receives traffic on ports `80` and `443`, proxies it to `lexora-bank:8080`, and automatically issues HTTPS certificates.

1. Create a DNS `A` record:

```text
DOMAIN -> SERVER_IP
```

Example:

```text
api.example.com -> 123.123.123.123
```

2. If your DNS provider also has an `AAAA` record, add it only when the server has IPv6 configured. A wrong `AAAA` record can break certificate issuing.

3. Open ports on the server or Hetzner firewall:

```bash
sudo ufw allow 80/tcp
sudo ufw allow 443/tcp
```

If you use Hetzner Cloud Firewall, also allow inbound TCP `80` and `443` there.

4. Add GitHub secret:

```text
DOMAIN=api.example.com
```

5. Deploy from GitHub Actions.

6. Check:

```bash
cd /opt/lexora-bank
docker compose ps
docker compose logs --tail=100 caddy
curl -I https://api.example.com/swagger-ui.html
```
