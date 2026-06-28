# SecureBank API

SecureBank API is a Java 21 and Spring Boot 3 digital banking backend. It is built as a modular monolith with JWT security, JPA/Flyway persistence, pessimistic locking for money movement, idempotent transaction requests, RabbitMQ-backed notification publishing, Actuator metrics, Docker, and CI.

## Stack

- Java 21, Spring Boot 3, Maven
- Spring Security, JWT, BCrypt
- Spring Data JPA, Hibernate, PostgreSQL, Flyway
- Redis-ready configuration, RabbitMQ notifications
- OpenAPI/Swagger, Actuator, Micrometer Prometheus registry
- JUnit 5, Mockito, Spring Security Test, Testcontainers dependencies

## Run Locally

Start infrastructure and the app:

```bash
docker compose up --build
```

Or run only dependencies and start the app from Maven:

```bash
docker compose up -d postgres redis rabbitmq
mvn spring-boot:run
```

Swagger UI:

```text
http://localhost:8080/swagger-ui.html
```

Health and metrics:

```text
http://localhost:8080/actuator/health
http://localhost:8080/actuator/prometheus
```

## Environment Variables

```env
DB_URL=jdbc:postgresql://localhost:5432/securebank
DB_USERNAME=securebank
DB_PASSWORD=securebank
JWT_SECRET=change-this-secret-to-at-least-64-characters-for-production-use-now
JWT_ACCESS_TOKEN_EXPIRATION=900000
JWT_REFRESH_TOKEN_EXPIRATION=604800000
REDIS_HOST=localhost
REDIS_PORT=6379
RABBITMQ_HOST=localhost
RABBITMQ_PORT=5672
ADMIN_EMAIL=admin@securebank.local
ADMIN_PASSWORD=Admin123!
```

## Default Admin

At startup the app creates an admin if `ADMIN_EMAIL` does not already exist:

```text
email: admin@securebank.local
password: Admin123!
```

Change the password through `ADMIN_PASSWORD` before exposing the app outside local development.

## Main Endpoints

Authentication:

```http
POST /api/v1/auth/register
POST /api/v1/auth/login
POST /api/v1/auth/refresh-token
POST /api/v1/auth/logout
GET  /api/v1/auth/me
```

Users and accounts:

```http
GET   /api/v1/users/me
PATCH /api/v1/users/me
POST  /api/v1/accounts
GET   /api/v1/accounts
GET   /api/v1/accounts/{accountId}
GET   /api/v1/accounts/{accountId}/statement?from=2026-01-01&to=2026-01-31
```

Transactions:

```http
POST /api/v1/transactions/deposit
POST /api/v1/transactions/withdraw
POST /api/v1/transactions/transfer
GET  /api/v1/transactions
GET  /api/v1/transactions/{transactionId}
```

Beneficiaries and notifications:

```http
POST   /api/v1/beneficiaries
GET    /api/v1/beneficiaries
DELETE /api/v1/beneficiaries/{id}
GET    /api/v1/notifications
PATCH  /api/v1/notifications/{id}/read
```

Admin:

```http
GET   /api/v1/admin/users
GET   /api/v1/admin/users/{id}
PATCH /api/v1/admin/users/{id}/status
GET   /api/v1/admin/accounts
GET   /api/v1/admin/audit-logs
```

## Example Requests

Register:

```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"ada@example.com","password":"Password123!","firstName":"Ada","lastName":"Lovelace","phoneNumber":"+1555000001"}'
```

Create an account:

```bash
curl -X POST http://localhost:8080/api/v1/accounts \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"accountType":"SAVINGS","currency":"USD"}'
```

Deposit with idempotency:

```bash
curl -X POST http://localhost:8080/api/v1/transactions/deposit \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"accountId":"ACCOUNT_UUID","amount":100.00,"description":"Initial funding","idempotencyKey":"deposit-001"}'
```

## Architecture

The code is split by business capability under `com.securebank`: `auth`, `user`, `account`, `transaction`, `beneficiary`, `notification`, `audit`, `security`, `config`, and `common`.

Controllers only handle HTTP concerns. Services own business rules. Repositories isolate persistence. DTOs keep API payloads separate from JPA entities. Global exception handling returns consistent JSON errors.

Money operations use `BigDecimal`, database transactions, account row locks, and idempotency records. Transfers lock accounts in UUID order to reduce deadlock risk, debit and credit in one transaction, and create a durable transaction record.

## Tests

Run:

```bash
mvn test
```

The project includes focused service and web tests, plus Testcontainers dependencies for PostgreSQL-backed expansion.

## Future Improvements

- Add PDF statement rendering behind the existing statement service boundary.
- Add Redis-backed distributed rate limiting for auth endpoints.
- Add outbox table and relay for exactly-once notification publishing.
- Add customer KYC workflows and admin account status management.
- Add Grafana dashboards and alert rules.
