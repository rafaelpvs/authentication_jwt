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

Optional runtime toggle:

- `APP_MAIL_MOCK_ENABLED` (`false` by default)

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

### Mode A: Normal (without debugger)

```bash
docker compose --profile app up --build
```

With mock email enabled:

```bash
APP_MAIL_MOCK_ENABLED=true docker compose --profile app up --build
```

Stop:

```bash
docker compose --profile app down
```

View app logs (normal mode):

```bash
docker compose --profile app logs -f app
```

## 5) Run app in Docker debug mode

### Mode B: Debug (remote attach on `5005`)

Start database + app with remote debug enabled (`5005`):

```bash
docker compose --profile debug up --build
```

With mock email enabled:

```bash
APP_MAIL_MOCK_ENABLED=true docker compose --profile debug up --build
```

Attach debugger to:

- Host: `localhost`
- Port: `5005`
- VS Code config: `Attach to Docker (5005)`

Stop debug stack:

```bash
docker compose --profile debug down
```

View app logs (debug mode):

```bash
docker compose --profile debug logs -f app-debug
```

> Use the matching profile for `up` and `down`. This avoids containers from another mode keeping the network in use.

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
