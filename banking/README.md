# 🏦 Mini Banking System — Java + JDBC + MySQL

A console-based banking backend built with **Java 17**, **JDBC**, and **MySQL**.  
Demonstrates relational DB design, transaction management, foreign-key relationships, and modular service architecture.

---

## ✨ Features

| Feature | Description |
|---|---|
| **Create Account** | Generates `ACC001`-style IDs, stores in `accounts`, auto-creates linked wallet |
| **Deposit** | Credits wallet balance + CREDIT entry in ledger |
| **Withdraw** | Validates funds, debits balance + DEBIT entry in ledger |
| **Check Balance** | Real-time balance from `wallets` table |
| **View Statement** | Chronological ledger history with running balance |
| **Transfer Funds** | Atomic debit + credit across two wallets in one DB transaction |
| **List Accounts** | Quick lookup of all registered accounts |

---

## 🗂 Project Structure

```
mini-banking-system/
├── pom.xml
└── src/main/java/com/banking/
    ├── db/
    │   └── DatabaseConnection.java      # Connection factory
    ├── service/
    │   ├── AccountService.java          # Account creation & listing
    │   ├── WalletService.java           # Deposit, withdraw, transfer, balance
    │   └── LedgerService.java           # Ledger recording & statement display
    └── menu/
        └── MainMenu.java                # Scanner-based console UI
```

---

## 🗄 Database Schema

```sql
-- accounts
CREATE TABLE accounts (
    account_id     VARCHAR(20)  PRIMARY KEY,
    account_holder VARCHAR(100) NOT NULL,
    phone          VARCHAR(15),
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- wallets
CREATE TABLE wallets (
    wallet_id  VARCHAR(20)    PRIMARY KEY,
    account_id VARCHAR(20)    NOT NULL UNIQUE,
    balance    DECIMAL(15,2)  NOT NULL DEFAULT 0.00,
    FOREIGN KEY (account_id) REFERENCES accounts(account_id)
);

-- ledger_entries
CREATE TABLE ledger_entries (
    entry_id       INT           PRIMARY KEY AUTO_INCREMENT,
    transaction_id VARCHAR(36)   NOT NULL UNIQUE,   -- UUID
    wallet_id      VARCHAR(20)   NOT NULL,
    entry_type     VARCHAR(10)   NOT NULL,           -- CREDIT | DEBIT
    amount         DECIMAL(15,2) NOT NULL,
    description    VARCHAR(255),
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (wallet_id) REFERENCES wallets(wallet_id)
);
```

---

## ⚙️ Setup & Run

### 1. Configure the database

Edit `DatabaseConnection.java`:
```java
private static final String DB_URL      = "jdbc:mysql://localhost:3306/banking_db";
private static final String DB_USER     = "root";
private static final String DB_PASSWORD = "your_password_here";
```

### 2. Build with Maven

```bash
mvn clean package
```

### 3. Run

```bash
java -jar target/mini-banking-system-1.0.0-jar-with-dependencies.jar
```

Or run `MainMenu.java` directly from your IDE (IntelliJ / Eclipse).

---

## 🖥 Sample Session

```
╔══════════════════════════════════════╗
║       🏦  MINI BANKING SYSTEM  🏦     ║
╚══════════════════════════════════════╝

┌──────────────────────────────────────┐
│              MAIN MENU               │
├──────────────────────────────────────┤
│  1. Create Account                   │
│  2. Deposit Funds                    │
│  3. Withdraw Funds                   │
│  4. Check Balance                    │
│  5. View Statement                   │
│  6. Transfer Funds                   │
│  7. List All Accounts                │
│  8. Delete your account              │
│  0. Exit                             │
└──────────────────────────────────────┘

Enter your choice: 1

─── Create New Account ───────────────────────
Full Name       : Priya Sharma
Phone (optional): 9876543210

✅ Account created successfully!
   Account ID : ACC001
   Wallet ID  : WAL001
```

---

## 🔑 Key Concepts Demonstrated

- **JDBC** – `PreparedStatement`, `ResultSet`, `Connection`
- **Transactions** – `setAutoCommit(false)` + `commit()` for atomicity
- **Foreign Keys** – `wallets.account_id → accounts.account_id`, `ledger_entries.wallet_id → wallets.wallet_id`
- **UUID** – `transaction_id` generated via `UUID.randomUUID()`
- **BigDecimal** – Precise monetary arithmetic (no floating-point errors)
- **Modular Design** – DB, Service, and UI layers fully separated
