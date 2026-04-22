# JavaBank

A full-stack banking web application built with Spring MVC, Hibernate, and Thymeleaf. Supports customer and account management, deposits, withdrawals, transfers between accounts, and a REST API layer.

## Features

- **Customer management** — Create, view, update and delete customers
- **Account types** — Checking accounts and savings accounts (minimum balance: 100)
- **Transactions** — Deposit, withdraw, and transfer between accounts with balance validation
- **Recipients** — Each customer can manage a list of transfer recipients
- **REST API** — JSON endpoints for customers, accounts, and transfers (Jackson)
- **Unit tests** — Service, controller, and persistence layer tests with JUnit, Mockito, and Spring Test
- **Logging** — Log4j2 with dev and production configurations

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Framework | Spring MVC 4.3 |
| Persistence | Hibernate 5.3 + Spring ORM |
| Database | MySQL (production) / H2 (test) |
| Templating | Thymeleaf 3 |
| Build | Maven |
| Testing | JUnit 4, Mockito, Spring Test |
| Logging | Log4j2 |
| Server | Tomcat 7 |

## Project Structure

```
javabank/
├── src/
│   ├── main/
│   │   ├── java/org/academiadecodigo/javabank/
│   │   │   ├── command/        # DTOs (CustomerDto, AccountDto, TransferDto...)
│   │   │   ├── converters/     # DTO <-> Entity converters
│   │   │   ├── exceptions/     # Custom exceptions
│   │   │   ├── factories/      # AccountFactory
│   │   │   └── ...             # Controllers, services, persistence, model
│   │   ├── resources/
│   │   │   ├── javabank.properties
│   │   │   └── db/test-data.sql
│   │   └── webapp/WEB-INF/
│   │       ├── spring/         # Spring XML config (MVC, persistence)
│   │       ├── templates/      # Thymeleaf HTML templates
│   │       └── log4j2/         # Logging config
│   ├── test/                   # Unit and integration tests
│   └── doc/requirements.md     # System requirements specification
└── pom.xml
```

## Setup

### Prerequisites

- Java 8+
- Maven 3+
- MySQL (or use H2 for local testing)
- Tomcat 7+

### 1. Clone the repo

```bash
git clone git@github.com:jovbcorreia/javabank.git
cd javabank
```

### 2. Configure the database

Edit `src/main/resources/javabank.properties` with your MySQL credentials:

```properties
db.url=jdbc:mysql://localhost:3306/javabank
db.username=your_user
db.password=your_password
```

Seed test data:

```bash
mysql -u your_user -p javabank < src/main/resources/db/test-data.sql
```

### 3. Build

```bash
mvn clean package
```

### 4. Deploy

Deploy the generated `target/Java\ Bank.war` to Tomcat, or use the Maven plugin:

```bash
mvn tomcat7:deploy
```

The app will be available at `http://localhost:8080/javabank5`.

### 5. Run tests

```bash
mvn test
```

## Business Rules

- Checking account balance cannot go negative
- Savings account balance cannot drop below **100** (minimum balance)
- Savings accounts must reach the minimum balance to become active
- Transfers to recipients are only allowed from active accounts
- Bank total balance = sum of all customer balances
