# E-Wallet System

This is a simple E-Wallet system built with **Java Spring Boot** and **PostgreSQL**.  
The system supports concurrent credit (deposit) and debit (withdrawal) transactions with thread-safe operations.

## Technologies

- Java 17+
- Spring Boot
- Spring Data JPA
- PostgreSQL
- Maven
- JUnit 5 for testing

## Database Schema

```sql
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    balance DECIMAL(15, 2) NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE transactions (
    id SERIAL PRIMARY KEY,
    user_id INTEGER REFERENCES users(id),
    amount DECIMAL(15, 2) NOT NULL,
    type VARCHAR(10) NOT NULL CHECK (type IN ('credit', 'debit')),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_transactions_user_id ON transactions(user_id);
```


## Running the Project
./mvnw spring-boot:run

## Testing
./mvnw test

## API Endpoints
POST /api/transactions/credit – credit a user account

POST /api/transactions/debit – debit a user account
