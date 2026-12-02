#!/usr/bin/env bash
# Deploy LearnGrid API to a Linux VM (e.g. an Oracle Cloud instance) with Docker.
#
# Usage:
#   deploy/deploy.sh <user@host> <path-to-ssh-key> [proxy-network]
#
# Builds the jar locally, uploads it with the compose files, and starts the stack.
# Without proxy-network the API is published on port 8081 of the VM.
# With proxy-network (the Docker network of an existing reverse proxy such as Caddy),
# the app joins that network as "learngrid-app" and is only published on localhost.
#
# The first run generates .env on the server with random DB, JWT and admin secrets.
# Later runs keep it, so data and logins survive redeploys.
set -euo pipefail

if [ $# -lt 2 ]; then
  echo "Usage: $0 <user@host> <ssh-key> [proxy-network]" >&2
  exit 1
fi

TARGET=$1
KEY=$2
PROXY_NETWORK=${3:-}
SSH_OPTS=(-i "$KEY" -o IdentitiesOnly=yes -o StrictHostKeyChecking=accept-new)
ROOT=$(cd "$(dirname "$0")/.." && pwd)

echo "==> Building the jar"
(cd "$ROOT" && ./mvnw -q -B clean package -DskipTests)
JAR=$(ls "$ROOT"/target/*.jar | grep -v plain | head -1)

echo "==> Uploading to $TARGET"
ssh "${SSH_OPTS[@]}" "$TARGET" 'mkdir -p ~/learngrid'
scp "${SSH_OPTS[@]}" -q "$JAR" "$TARGET:learngrid/app.jar"
scp "${SSH_OPTS[@]}" -q "$ROOT"/deploy/Dockerfile.run "$ROOT"/deploy/docker-compose.prod.yml \
    "$ROOT"/deploy/docker-compose.proxy.yml "$TARGET:learngrid/"

echo "==> Starting on the server"
ssh "${SSH_OPTS[@]}" "$TARGET" PROXY_NETWORK="$PROXY_NETWORK" bash -s <<'REMOTE'
set -euo pipefail
cd ~/learngrid
sed -i 's/\r$//' Dockerfile.run docker-compose.*.yml

if ! command -v docker >/dev/null 2>&1; then
  echo "==> Installing Docker"
  curl -fsSL https://get.docker.com | sudo sh
fi

if [ ! -f .env ]; then
  echo "==> Generating secrets in ~/learngrid/.env"
  umask 077
  cat > .env <<ENV
DB_PASSWORD=$(openssl rand -hex 24)
JWT_SECRET=$(openssl rand -hex 48)
DEMO_ADMIN_EMAIL=admin@learngrid.dev
DEMO_ADMIN_PASSWORD=$(openssl rand -base64 18 | tr -d '/+=')
ENV
fi

FILES=(-f docker-compose.prod.yml)
if [ -n "$PROXY_NETWORK" ]; then
  FILES+=(-f docker-compose.proxy.yml)
  export PROXY_NETWORK
else
  export APP_BIND=0.0.0.0
fi

sudo -E docker compose "${FILES[@]}" up -d --build --remove-orphans
sudo docker image prune -f >/dev/null
sudo -E docker compose "${FILES[@]}" ps

echo "==> Waiting for the API"
for i in $(seq 1 60); do
  if curl -fsS -o /dev/null http://localhost:8081/v3/api-docs; then echo "API is up"; exit 0; fi
  sleep 3
done
echo "API did not come up; recent logs:" >&2
sudo docker compose -f docker-compose.prod.yml logs --tail 50 app >&2
exit 1
REMOTE
