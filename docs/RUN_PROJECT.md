# Run Project (Step by Step)

## Prerequisites

- Java 21
- Docker + Docker Compose
- Optional: VS Code Dev Container

## 1) Configure environment variables

Create `.env` in repository root (if not present):

- `SMTP_HOST`
- `SMTP_PORT`
- `SMTP_USERNAME`
- `SMTP_PASSWORD`
- `SMTP_FROM`
- `APP_CONFIRMATION_BASE_URL`
- `CONFIRMATION_TOKEN_EXPIRATION_HOURS` (optional, default 24)

## 2) Start infrastructure (PostgreSQL)

From repository root:

```bash
docker compose up -d db
```

Check status:

```bash
docker ps
```

## 3) Run application locally (Gradle)

```bash
./gradlew bootRun
```

Application URL:

- `http://localhost:8080`

## 4) Run full stack with Docker Compose

```bash
docker compose up --build
```

Stop:

```bash
docker compose down
```

## 5) Run tests

```bash
./gradlew test
```

## 6) Useful logs

Application logs:

```bash
docker compose logs -f app
```

Database logs:

```bash
docker compose logs -f db
```

## 7) Dev Container note

If you run commands inside VS Code Dev Container, Docker commands may run in Docker-in-Docker environment. Keep using the same environment consistently when starting containers and checking status.
