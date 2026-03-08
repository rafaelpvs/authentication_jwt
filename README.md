# Authentication JWT

## Documentation

- Repository overview: this file
- AI development conventions: [docs/AI_GUIDELINES.md](docs/AI_GUIDELINES.md)
- Step-by-step run guide: [docs/RUN_PROJECT.md](docs/RUN_PROJECT.md)

## Overview
This project provides a JWT-based authentication system using Spring Boot. It supports the full authentication lifecycle, including:

- User registration with email confirmation
- Login with JWT issuance
- Refresh tokens
- Logout with token revocation
- Token versioning to invalidate all sessions
- Common JWT flows and security best practices

The system is designed to support both **single-device logout** (invalidate only the current session) and **global logout** (invalidate all sessions for a user).

All endpoints follow RESTful conventions for resource-oriented APIs.

## Core Concepts

### Tokens
- **Access Token (JWT)**: Short-lived token used to access protected resources.
- **Refresh Token**: Long-lived token used to obtain a new access token without re-authentication.

### Token Versioning
A **token version** is stored per user. It is embedded in JWT claims. When the version changes, all existing access/refresh tokens become invalid. This enables **logout-all-devices**.

### Token Revocation
Refresh tokens (and optionally access tokens) are stored or tracked so they can be revoked during logout. This enables **logout-current-device**.

## Architecture

A clean, layered structure keeps the auth flows maintainable:

com.example.auth
├─ api               # controllers, DTOs, validation
├─ application       # use cases (login, logout, refresh, confirm email)
├─ domain            # entities, value objects, domain services
├─ infrastructure    # persistence, email provider, JWT, token store
└─ shared            # exceptions, utils, constants

## Data Model (Recommended)

### Users
- `id` (UUID)
- `email`
- `password_hash`
- `status` (PENDING/ACTIVE)
- `token_version`
- `created_at`

### RefreshTokens
- `id`
- `user_id`
- `token_hash`
- `expires_at`
- `revoked_at`
- `device_id`

### ConfirmationTokens
- `id`
- `token`
- `email`
- `expires_at`
- `used`
- `created_at`

## Authentication Flows

### 1) Registration + Email Confirmation
1. User submits registration data.
2. System creates user in a **pending** state.
3. System sends a confirmation email with a verification link/token.
4. User confirms the email.
5. User becomes **active** and can log in.

### 2) Login
1. User submits credentials.
2. System validates credentials and account status.
3. System issues:
   - Access token (JWT)
   - Refresh token
4. Refresh token is persisted for revocation checks.

### 3) Access Protected Resources
1. Client includes access token in Authorization header: `Bearer <token>`.
2. System validates token signature, expiration, and token version.
3. Request proceeds if valid.

### 4) Refresh Token
1. Client sends refresh token.
2. System validates:
   - Token signature and expiration
   - Revocation status
   - Token version
3. System issues a new access token (and optionally a new refresh token).

### 5) Logout (Current Device)
1. Client requests logout for the current session.
2. System revokes the refresh token (and optionally access token).
3. Current session becomes invalid, but other sessions remain active.

### 6) Logout (All Devices)
1. Client requests global logout.
2. System increments user token version.
3. All existing tokens become invalid on next validation.

## API Endpoints (Suggested)

### Auth
- `POST /auth/register` — create account (pending, sends confirmation email)
- `POST /auth/confirm` — confirm email via token, activate account
- `POST /auth/login` — issue access + refresh tokens (requires active account)
- `POST /auth/refresh` — refresh access token (optionally rotate refresh)
- `POST /auth/logout` — revoke current refresh token
- `POST /auth/logout-all` — invalidate all sessions (token version)

## JWT Claims (Suggested)
Typical claims included in the JWT:

- `sub`: User ID
- `email`: User email
- `roles`: User roles/authorities
- `ver`: Token version
- `iat`: Issued at
- `exp`: Expiration time

## Security Recommendations

- Use short lifetimes for access tokens (e.g., 5–15 minutes).
- Use longer lifetimes for refresh tokens (e.g., days/weeks).
- Rotate refresh tokens on use to reduce replay risk.
- Store refresh tokens securely (HTTP-only, Secure cookies or encrypted storage).
- Enforce email confirmation before allowing login.
- Consider rate limiting and account lockout on failed login attempts.

## Implemented Features

### Registration & Email Confirmation
- User registers with email and password
- Account created in **PENDING** status
- Confirmation token generated (UUID) with configurable expiration (default 24h)
- Confirmation email sent automatically
- User confirms via token → account becomes **ACTIVE**
- Only active accounts can log in
- Confirmation token marked as used after validation
- Expired/invalid tokens rejected

### Login, Logout & Token Management
- Login validates credentials and account status, issues access + refresh tokens
- Refresh tokens are persisted and versioned; refresh rotates the token
- Logout (current device): revokes the current refresh token
- Logout (all devices): increments user token version and deletes all refresh tokens, invalidating every active session on next validation

## Configuration (High-Level)

Common configuration areas include:

- JWT secret or key pair
- Access/refresh token expiration times
- Email provider settings
- Database persistence for users and refresh tokens
- **Confirmation token expiration** (hours): `app.confirm-token.expiration-hours`

Check [src/main/resources/application.yaml](src/main/resources/application.yaml) for project-specific configuration values.

## Running the Project

Use Gradle to run the application:

- `./gradlew bootRun`

## Development with Docker

This project includes a Docker setup for local development with PostgreSQL.

### Normal mode

- Start:
   - `docker compose --profile app up --build`
- Start with mock email enabled:
   - `APP_MAIL_MOCK_ENABLED=true docker compose --profile app up --build`
- Logs:
   - `docker compose --profile app logs -f app`
- Stop:
   - `docker compose --profile app down`

The app runs on `http://localhost:8080` and connects to the database service defined in [docker-compose.yml](docker-compose.yml).

### Debug with Docker Compose

- Start app in debug mode (opens debug port `5005`):
   - `docker compose --profile debug up --build`
- Start in debug mode with mock email enabled:
   - `APP_MAIL_MOCK_ENABLED=true docker compose --profile debug up --build`
- Attach your IDE debugger to `localhost:5005`.
- Logs:
   - `docker compose --profile debug logs -f app-debug`
- Stop services:
   - `docker compose --profile debug down`

### Production mode

All variables must be set as system environment variables — no `.env` file is used in production. See [docs/RUN_PROJECT.md](docs/RUN_PROJECT.md) for the full list of required variables.

- Start:
   - `docker compose --profile production up --build`
- Logs:
   - `docker compose --profile production logs -f app-prod`
- Stop:
   - `docker compose --profile production down`

Uses `application-prod.yaml`: reduced logging, no SQL debug, `restart: unless-stopped`.

### Email behavior

- Default behavior uses real SMTP email service.
- Set `APP_MAIL_MOCK_ENABLED=true` to use mock email service.

Use the same profile on `up` and `down` to avoid network/container leftovers.

## Testing

- `./gradlew test`

## Notes

This documentation describes the authentication flows and features implemented by the project. If you need a concrete REST contract, map it to your actual controller endpoints and adjust names/paths as needed.
