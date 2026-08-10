# ATM

A command-line ATM application that simulates interactions between customers and a retail bank.

## Prerequisites

- Java 17+
- Maven 3.x

The application uses in-memory storage, so no database or external service is required.

---

## Running the Application

The application is started using the required `start.sh` script located at the project root.

### Linux / macOS / Bash

From the project root:

```bash
chmod +x start.sh
./start.sh
```

The script performs a clean Maven build, runs the tests, and starts the application.

Each invocation starts with a clean state because customer and debt information is stored only in memory.

### Run with Maven

To build and test the application manually:

```bash
mvn clean package
```

To run the generated JAR:

```bash
java -jar target/atm-1.0-SNAPSHOT.jar
```

---

## Available Commands

### Login

```text
login [name]
```

Logs in as the specified customer. If the customer does not exist, the customer is created.

Example:

```text
login Alice
```

### Deposit

```text
deposit [amount]
```

Deposits the specified amount into the currently logged-in customer's account.

If the customer has an outstanding debt, the deposit is first used to repay the outstanding debt. Any remaining amount is added to the customer's balance.

### Withdraw

```text
withdraw [amount]
```

Withdraws the specified amount from the currently logged-in customer's account.

The amount must be greater than zero and the customer must have sufficient balance.

### Transfer

```text
transfer [target] [amount]
```

Transfers the specified amount from the logged-in customer to the target customer.

If the sender has insufficient balance, the available balance is transferred and the remaining amount becomes a debt owed by the sender to the target customer.

### Logout

```text
logout
```

Logs out the currently logged-in customer.

---

# Example Session

The following is an example interaction with the application.

```text
$ login Alice
Hello, Alice!
Your balance is $0

$ deposit 100
Your balance is $100

$ logout
Goodbye, Alice!

$ login Bob
Hello, Bob!
Your balance is $0

$ deposit 80
Your balance is $80

$ transfer Alice 50
Transferred $50 to Alice
Your balance is $30

$ transfer Alice 100
Transferred $30 to Alice
Your balance is $0
Owed $70 to Alice

$ deposit 30
Transferred $30 to Alice
Your balance is $0
Owed $40 to Alice

$ logout
Goodbye, Bob!

$ login Alice
Hello, Alice!
Your balance is $210
Owed $40 from Bob

$ transfer Bob 30
Your balance is $210
Owed $10 from Bob

$ logout
Goodbye, Alice!

$ login Bob
Hello, Bob!
Your balance is $0
Owed $10 to Alice

$ deposit 100
Transferred $10 to Alice
Your balance is $90

$ logout
Goodbye, Bob!
```

---

# Business Rules and Assumptions

The following decisions are made for cases that require clarification or are not fully specified by the functional requirements.

### Customer creation

`login [name]` creates the customer if the customer does not already exist.

Customer lookup is case-insensitive, so `Alice`, `alice`, and `ALICE` refer to the same customer.

### Login state

Only one customer can be logged in at a time.

Attempting to log in while another customer is already logged in is rejected.

Operations that require a logged-in customer are rejected when nobody is logged in.

### Invalid amounts

Deposit, withdrawal, and transfer amounts must be greater than zero.

Zero and negative amounts are rejected.

### Insufficient balance during transfer

When the sender does not have enough balance to complete a transfer:

1. The sender's available balance is transferred to the target.
2. The remaining amount becomes an outstanding debt.
3. The debt is associated with the sender and target customer.

For example:

```text
Bob balance = $30

transfer Alice 100
```

results in:

```text
Bob balance = $0
Alice receives = $30
Bob owes Alice = $70
```

### Existing debt

There is a single outstanding debt relationship between a debtor and creditor.

If another amount becomes owed between the same two customers, the existing debt is increased instead of creating a separate debt.

### Debt repayment through deposit

When a customer who owes money deposits funds, the outstanding debt is repaid before the customer's own balance is increased.

For example:

```text
Bob owes Alice = $40

Bob deposits $50
```

results in:

```text
Alice receives = $40
Bob balance = $10
Outstanding debt = $0
```

### Debt reduction through transfer

When a customer who owes another customer transfers money to that creditor, the transfer reduces the outstanding debt.

For example:

```text
Bob owes Alice = $40

Bob transfers Alice $30
```

results in:

```text
Bob owes Alice = $10
```

### Self-transfer

A customer cannot transfer money to themselves.

### Fresh application state

The application uses in-memory repositories and does not persist data.

Restarting the application creates a new customer/debt state.

---

# Error Handling

The application uses domain-specific exceptions for business failures, including:

- `AlreadyLoggedInException`
- `CustomerNotFoundException`
- `InsufficientBalanceException`
- `InvalidAmountException`
- `InvalidTransferException`

The CLI handles application errors and displays a user-friendly error message without terminating the application.

---

# Design

The application is separated into CLI, command, service, domain, and repository responsibilities.

The main design practices used are:

- Command Pattern for CLI operations
- Repository Pattern for data access abstraction
- Constructor-based dependency injection
- Interface-based service and repository abstractions
- Encapsulation of domain state
- Domain-specific exceptions
- `BigDecimal` for monetary calculations


# Testing

Run all tests using:

```bash
mvn test
```

The test suite covers the repository and service layers, including:

- Customer repository operations
- Debt repository operations
- Login and logout
- Duplicate login handling
- Deposits
- Withdrawals
- Invalid amounts
- Insufficient balance
- Transfers
- Self-transfer validation
- Debt creation
- Existing debt accumulation
- Partial debt repayment
- Complete debt repayment
- Unknown customer handling

---

# Technology

- Java 17
- Maven
- JUnit 5
- `BigDecimal` for monetary calculations
- In-memory repositories

No database or external service is required.

