# Banking Management System Backend

A production-style Banking Management System backend built with Java 21, Spring Boot, Spring Security, Spring Data JPA, MySQL, JWT, Maven, Lombok, and Hibernate Validation.

This project is designed for a Software Development Engineer internship portfolio: it is small enough to explain clearly, but includes real backend concerns such as authentication, authorization, validation, transaction history, global exception handling, and concurrent balance updates.

## Tech Stack

- Java 21
- Spring Boot 3.5.7
- Spring Security
- Spring Data JPA
- MySQL
- JWT authentication with BCrypt password hashing
- Maven
- Lombok
- Hibernate Validation

## Features

- User registration and login
- JWT-protected APIs
- BCrypt password storage
- Create bank account
- View accounts and account balance
- Deposit money
- Withdraw money
- Transfer money between accounts
- View account transaction history
- Ownership validation for authenticated users
- Pessimistic row locking for money movement
- Global exception handling with clean JSON errors

## Folder Structure

```text
src/main/java/com/portfolio/banking
|-- config              # Spring Security and JWT filter configuration
|-- controller          # REST API endpoints
|-- dto                 # Request and response DTOs
|-- entity              # JPA entities and enums
|-- exception           # Custom exceptions and global handler
|-- repository          # Spring Data JPA repositories
|-- service             # Business logic and transaction workflows
`-- BankingManagementApplication.java
```

## Database Schema

Core tables:

- `users`: stores registered customers and hashed passwords.
- `bank_accounts`: stores account number, account holder, balance, status, and owner.
- `transactions`: stores ledger entries for deposits, withdrawals, and transfers.

Relationship summary:

- One `User` has many `BankAccount` records.
- One `BankAccount` has many `Transaction` records.
- A transfer creates two transaction rows with the same `transactionReference`: one `TRANSFER_OUT` for the sender and one `TRANSFER_IN` for the receiver.

See [docs/DATABASE_SCHEMA.md](docs/DATABASE_SCHEMA.md) for the Mermaid diagram.

## Authentication Flow

1. User registers with full name, email, and password.
2. Password is hashed with BCrypt before saving.
3. User logs in with email and password.
4. Spring Security authenticates credentials.
5. `JwtService` generates a signed JWT.
6. Client sends `Authorization: Bearer <token>` for protected APIs.
7. `JwtAuthenticationFilter` validates the token and sets the authenticated user in the security context.

## Transfer Money Workflow

1. The authenticated user calls `POST /api/transactions/transfer`.
2. Service validates that source and destination account numbers are different.
3. Amount is validated as positive with up to two decimal places.
4. Source and target accounts are loaded with pessimistic write locks.
5. Source account ownership is checked against the authenticated user.
6. Source balance is checked.
7. Money is debited from the source and credited to the target inside one database transaction.
8. Two transaction rows are saved with the same reference.
9. If any step fails, the database transaction rolls back.

## Run Locally

Create a MySQL database user or update credentials through environment variables.

```bash
export DB_URL="jdbc:mysql://localhost:3306/banking_management?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC"
export DB_USERNAME="root"
export DB_PASSWORD="password"
export JWT_SECRET="M2IxM2Y0ZDdhMTA5NDk3YmE4MzZjZWU5OWE1N2JmYmY1YmFkNzU0Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZQ=="

mvn spring-boot:run
```

On Windows PowerShell:

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="password"
$env:JWT_SECRET="M2IxM2Y0ZDdhMTA5NDk3YmE4MzZjZWU5OWE1N2JmYmY1YmFkNzU0Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZQ=="
mvn spring-boot:run
```

## API Overview

Base URL: `http://localhost:8080`

Public endpoints:

- `POST /api/auth/register`
- `POST /api/auth/login`

Protected endpoints:

- `POST /api/accounts`
- `GET /api/accounts`
- `GET /api/accounts/{accountNumber}`
- `GET /api/accounts/{accountNumber}/balance`
- `POST /api/transactions/deposit`
- `POST /api/transactions/withdraw`
- `POST /api/transactions/transfer`
- `GET /api/transactions/account/{accountNumber}`

Full examples are available in [docs/API_DOCUMENTATION.md](docs/API_DOCUMENTATION.md).

## Postman

Import this file into Postman:

```text
postman/BankingManagementSystem.postman_collection.json
```

The collection includes variables for `baseUrl`, `token`, `accountNumber`, and `secondAccountNumber`.

## Common Interview Questions

1. Why did you use layered architecture?
   - It separates web concerns, business logic, persistence, entities, and error handling. This makes the system easier to test, explain, and maintain.

2. Why use DTOs instead of exposing entities directly?
   - DTOs keep API contracts stable, avoid leaking persistence details, and let validation rules live at the request boundary.

3. How is password security handled?
   - Passwords are never stored as plain text. They are hashed with BCrypt through Spring Security's `PasswordEncoder`.

4. How does JWT authentication work here?
   - Login returns a signed JWT. The filter validates the token on every protected request and loads the authenticated user into the security context.

5. How do you prevent users from accessing other accounts?
   - Every account operation compares the account owner's email with the authenticated principal email.

6. How do you prevent overdrafts?
   - Withdrawals and transfers compare the requested amount with the current account balance and throw `InsufficientBalanceException` if the balance is too low.

7. How do you handle concurrent transfers?
   - Account rows are loaded with pessimistic write locks during deposit, withdrawal, and transfer operations.

8. Why does a transfer create two transaction rows?
   - Each account gets its own ledger entry and balance-after value. This makes account statements simple and accurate.

9. What happens if the transfer credit succeeds but the debit fails?
   - The service method is annotated with `@Transactional`, so all database changes roll back if any step fails.

10. How would you improve this for production?
    - Add refresh tokens, audit logging, idempotency keys, rate limiting, account types, admin APIs, monitoring, and integration tests with Testcontainers.
