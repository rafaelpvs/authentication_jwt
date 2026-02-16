# Run Project (Step by Step)

## Prerequisites

- Java 21
- Docker + Docker Compose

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
docker compose --profile app up --build
```

Stop:

```bash
docker compose down
```

## 5) Run app in Docker debug mode

Start database + app with remote debug enabled (`5005`):

```bash
docker compose --profile debug up --build
```

Attach debugger to:

- Host: `localhost`
- Port: `5005`

Stop debug stack:

```bash
docker compose --profile debug down
```

## 6) Run tests

```bash
./gradlew test
```

## 7) Useful logs

Application logs:

```bash
docker compose logs -f app
```

Database logs:

```bash
docker compose logs -f db
```
