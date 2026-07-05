# API Documentation

Base URL: `http://localhost:8080`

Use this header for protected endpoints:

```http
Authorization: Bearer <accessToken>
Content-Type: application/json
```

## 1. Register User

`POST /api/auth/register`

Request:

```json
{
  "fullName": "Aarav Sharma",
  "email": "aarav@example.com",
  "password": "Password@123"
}
```

Response `201 Created`:

```json
{
  "tokenType": "Bearer",
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "userId": 1,
  "fullName": "Aarav Sharma",
  "email": "aarav@example.com"
}
```

## 2. Login User

`POST /api/auth/login`

Request:

```json
{
  "email": "aarav@example.com",
  "password": "Password@123"
}
```

Response `200 OK`:

```json
{
  "tokenType": "Bearer",
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "userId": 1,
  "fullName": "Aarav Sharma",
  "email": "aarav@example.com"
}
```

## 3. Create Account

`POST /api/accounts`

Request:

```json
{
  "accountHolderName": "Aarav Sharma",
  "initialDeposit": 5000.00
}
```

Response `201 Created`:

```json
{
  "id": 1,
  "accountNumber": "101234567890",
  "accountHolderName": "Aarav Sharma",
  "balance": 5000.00,
  "status": "ACTIVE",
  "createdAt": "2026-07-06T10:30:00"
}
```

## 4. View All Accounts

`GET /api/accounts`

Response `200 OK`:

```json
[
  {
    "id": 1,
    "accountNumber": "101234567890",
    "accountHolderName": "Aarav Sharma",
    "balance": 5000.00,
    "status": "ACTIVE",
    "createdAt": "2026-07-06T10:30:00"
  }
]
```

## 5. View Account

`GET /api/accounts/{accountNumber}`

Response `200 OK`:

```json
{
  "id": 1,
  "accountNumber": "101234567890",
  "accountHolderName": "Aarav Sharma",
  "balance": 5000.00,
  "status": "ACTIVE",
  "createdAt": "2026-07-06T10:30:00"
}
```

## 6. Check Balance

`GET /api/accounts/{accountNumber}/balance`

Response `200 OK`:

```json
{
  "accountNumber": "101234567890",
  "balance": 5000.00
}
```

## 7. Deposit Money

`POST /api/transactions/deposit`

Request:

```json
{
  "accountNumber": "101234567890",
  "amount": 1500.00
}
```

Response `201 Created`:

```json
{
  "id": 2,
  "transactionReference": "TXN-6D0FE75C5F7B4C8A",
  "type": "DEPOSIT",
  "amount": 1500.00,
  "balanceAfter": 6500.00,
  "accountNumber": "101234567890",
  "relatedAccountNumber": null,
  "description": "Cash deposit",
  "createdAt": "2026-07-06T10:35:00"
}
```

## 8. Withdraw Money

`POST /api/transactions/withdraw`

Request:

```json
{
  "accountNumber": "101234567890",
  "amount": 750.00
}
```

Response `201 Created`:

```json
{
  "id": 3,
  "transactionReference": "TXN-197C3919464C4980",
  "type": "WITHDRAWAL",
  "amount": 750.00,
  "balanceAfter": 5750.00,
  "accountNumber": "101234567890",
  "relatedAccountNumber": null,
  "description": "Cash withdrawal",
  "createdAt": "2026-07-06T10:40:00"
}
```

## 9. Transfer Money

`POST /api/transactions/transfer`

Request:

```json
{
  "fromAccountNumber": "101234567890",
  "toAccountNumber": "109876543210",
  "amount": 1000.00
}
```

Response `201 Created`:

```json
[
  {
    "id": 4,
    "transactionReference": "TXN-9E15A905E964480A",
    "type": "TRANSFER_OUT",
    "amount": 1000.00,
    "balanceAfter": 4750.00,
    "accountNumber": "101234567890",
    "relatedAccountNumber": "109876543210",
    "description": "Transfer to account 109876543210",
    "createdAt": "2026-07-06T10:45:00"
  },
  {
    "id": 5,
    "transactionReference": "TXN-9E15A905E964480A",
    "type": "TRANSFER_IN",
    "amount": 1000.00,
    "balanceAfter": 1000.00,
    "accountNumber": "109876543210",
    "relatedAccountNumber": "101234567890",
    "description": "Transfer from account 101234567890",
    "createdAt": "2026-07-06T10:45:00"
  }
]
```

## 10. View Transaction History

`GET /api/transactions/account/{accountNumber}`

Response `200 OK`:

```json
[
  {
    "id": 4,
    "transactionReference": "TXN-9E15A905E964480A",
    "type": "TRANSFER_OUT",
    "amount": 1000.00,
    "balanceAfter": 4750.00,
    "accountNumber": "101234567890",
    "relatedAccountNumber": "109876543210",
    "description": "Transfer to account 109876543210",
    "createdAt": "2026-07-06T10:45:00"
  },
  {
    "id": 3,
    "transactionReference": "TXN-197C3919464C4980",
    "type": "WITHDRAWAL",
    "amount": 750.00,
    "balanceAfter": 5750.00,
    "accountNumber": "101234567890",
    "relatedAccountNumber": null,
    "description": "Cash withdrawal",
    "createdAt": "2026-07-06T10:40:00"
  }
]
```

## Error Response Format

Validation error:

```json
{
  "timestamp": "2026-07-06T10:50:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Request validation failed",
  "path": "/api/transactions/deposit",
  "validationErrors": {
    "amount": "Deposit amount must be greater than zero"
  }
}
```

Insufficient balance:

```json
{
  "timestamp": "2026-07-06T10:52:00",
  "status": 409,
  "error": "Conflict",
  "message": "Insufficient balance for this transaction",
  "path": "/api/transactions/withdraw",
  "validationErrors": null
}
```
