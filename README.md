# Auth Gateway

Custom OAuth2-style authentication module using Java 21, Spring Boot, MongoDB and Redis.

This project intentionally uses opaque bearer tokens stored in Redis, with MongoDB used for users, clients, sessions and audit history.

## Supported Grants

- `client_credentials`
- `password`
- `refresh_token`

## Main Endpoints

- `POST /oauth/token`
- `POST /oauth/logout`
- `POST /oauth/check_token`
- `POST /api/admin/users`
- `POST /api/admin/clients`

## Local Services

The app expects:

- MongoDB on `localhost:27017`
- Redis on `localhost:6379`

## Run Locally

```powershell
docker compose up -d
mvn spring-boot:run
```