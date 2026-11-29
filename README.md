# BankWise – Banking Customer & Account Portal

Interview-ready full-stack demo: Angular 22 standalone frontend + Java 21 / Spring Boot 3.5 REST API + H2 database.

## Features
- Dashboard with customer/account/transaction summaries
- Customer listing and customer creation
- Account listing and balances
- Transfer funds between accounts with validation and transaction history
- REST API validation, centralized exception handling, CORS, JPA transactions
- H2 in-memory database with seeded demo data

> This is an interview/learning demo, not production banking software. It deliberately omits real authentication, authorization, maker-checker approval, encryption/key management, fraud controls, and regulatory controls. Never use it to process real money or sensitive customer data.

## Prerequisites
- JDK 21
- Maven 3.9+
- Node.js 22.22.3+ (or a compatible Angular 22 supported Node version)
- npm

## 1. Start backend
```bash
cd backend
mvn spring-boot:run
```
API: `http://localhost:8080/api`
H2 console: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:bankdb
- User: `sa`
- Password: (blank)

## 2. Start Angular frontend
In another terminal:
```bash
cd frontend
npm install
npm start
```
Open `http://localhost:4200`.

## API quick reference
| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/dashboard` | Dashboard summary |
| GET | `/api/customers` | List customers |
| POST | `/api/customers` | Create customer |
| GET | `/api/accounts` | List accounts |
| GET | `/api/accounts/{id}` | Account details |
| GET | `/api/accounts/{id}/transactions` | Account transactions |
| POST | `/api/transfers` | Transfer between accounts |

Sample transfer:
```json
{
  "fromAccountNumber": "1000000001",
  "toAccountNumber": "1000000002",
  "amount": 250.00,
  "description": "Rent payment"
}
```

## Suggested interview explanation
“I built a retail banking portal with an Angular standalone frontend consuming Spring Boot REST APIs. The backend follows controller-service-repository layering, uses DTOs to avoid exposing persistence entities, Bean Validation for input validation, and `@Transactional` for atomic fund transfers. I used JPA/H2 for a runnable demo, and would replace H2 with PostgreSQL/Oracle, add OAuth2/OIDC or enterprise SSO, role-based authorization, idempotency keys, audit trails, maker-checker approval, and observability for production.”

## Important design discussion
- A transfer debits and credits within one database transaction; any failure rolls back both updates.
- For concurrent transfers, production code must use optimistic/pessimistic locking and retry rules.
- For distributed workflows, use an outbox pattern and Kafka; do not pretend a DB transaction spans multiple services.
- Use decimal money types (`BigDecimal`), never floating point.
- Production APIs should use pagination, authorization, rate limiting, idempotency, audit events, and masked account identifiers.
