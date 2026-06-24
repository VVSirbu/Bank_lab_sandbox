# Lexora Bank

Training Spring Boot REST API for a fictional bank.

## Story

Lexora Bank is a fictional training bank where students practice real banking workflows without touching real money.

The project is intentionally simple now, but the architecture keeps controllers, services, repositories and DTOs separated so the app can grow gradually.

## Fictional currencies

| Code | Name |
| --- | --- |
| LUM | Luma |
| ATHR | Athenor |
| CSMR | Cosmara |

## Documentation

Swagger UI:

```text
http://localhost:8080/swagger-ui.html
```

OpenAPI JSON:

```text
http://localhost:8080/v3/api-docs
```

Public project info endpoint:

```http
GET /api/project-info
```

## Run

```bash
mvn spring-boot:run
```

H2 console: `http://localhost:8080/h2-console`

JDBC URL: `jdbc:h2:mem:fakebank`

## API flow

Register:

```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "student",
  "password": "secret123"
}
```

Use the returned token:

```http
Authorization: Bearer <token>
```

Create account:

```http
POST /api/accounts
Content-Type: application/json

{
  "currency": "LUM"
}
```

Deposit:

```http
POST /api/accounts/1/deposit
Content-Type: application/json

{
  "amount": 100
}
```

Withdraw:

```http
POST /api/accounts/1/withdraw
Content-Type: application/json

{
  "amount": 25
}
```

Transfer:

```http
POST /api/transfers
Content-Type: application/json

{
  "fromAccountId": 1,
  "toAccountId": 2,
  "amount": 10
}
```

Other useful endpoints:

- `GET /api/project-info`
- `POST /api/auth/login`
- `GET /api/accounts`
- `GET /api/accounts/{accountId}/balance`
- `GET /api/accounts/transactions`
- `GET /api/accounts/{accountId}/transactions`

## Database migration later

The project uses Spring Data JPA and H2 in PostgreSQL compatibility mode. To migrate later:

1. Add a PostgreSQL or MySQL JDBC driver dependency.
2. Change `spring.datasource.*` in `application.yml`.
3. Replace `ddl-auto: update` with proper migrations using Flyway or Liquibase.
