# Run Project (Step by Step)

## Prerequisites

- Java 21
- Docker + Docker Compose

## 1) Configure environment variables

Copy `.env.example` to `.env` and fill in the values:

```bash
cp .env.example .env
```

- `SMTP_HOST`, `SMTP_PORT`, `SMTP_USERNAME`, `SMTP_PASSWORD`, `SMTP_FROM`
- `APP_CONFIRMATION_BASE_URL`
- `CONFIRMATION_TOKEN_EXPIRATION_HOURS` (optional, default 24)
- `APP_JWT_ACCESS_TOKEN_EXPIRATION_MINUTES` (optional, default 15)
- `APP_JWT_REFRESH_TOKEN_EXPIRATION_DAYS` (optional, default 7)

Optional runtime toggle:

- `APP_MAIL_MOCK_ENABLED` (`false` by default)

Production only:

- `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`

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

## 6) Run app in production mode

### Mode C: Production

All variables must be set as system environment variables — no `.env` file is used in production.

Required variables:

- `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`
- `SMTP_HOST`, `SMTP_PORT`, `SMTP_USERNAME`, `SMTP_PASSWORD`, `SMTP_FROM`
- `APP_CONFIRMATION_BASE_URL`

Start:

```bash
docker compose --profile production up --build
```

Stop:

```bash
docker compose --profile production down
```

View logs:

```bash
docker compose --profile production logs -f app-prod
```

> Production uses `application-prod.yaml`: no SQL debug logs, `restart: unless-stopped`, and reads all credentials from system environment variables.

## 7) Run tests

```bash
./gradlew test
```

## 8) Useful logs

Application logs:

```bash
docker compose logs -f app
```

Database logs:

```bash
docker compose logs -f db
```
