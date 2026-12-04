# BankingApp

A console banking application written in Java.

- **Customers** register, open checking and savings accounts, move money and review their transaction history.
- **Employees** look up customers, send wire transfers, freeze and unfreeze accounts, and keep notes and an activity log on accounts.

Banking data lives in **PostgreSQL**. Employee notes and activity logs live in **MongoDB**.

## Features

**Customers**
- Register and log in. Passwords are stored as Argon2id hashes (random salt + pepper).
- Open checking or savings accounts and view balances.
- Deposit, withdraw and transfer between accounts. Overdrafts are rejected, and frozen or closed accounts can't send or receive money.
- View transaction history.
- Close an account once its balance is $0.00.
- Update their first name, last name, username, password and date of birth.

**Employees**
- Log in with employee credentials, look up a customer's accounts, and view any account's history.
- Send a wire transfer on a customer's behalf. A note is required, and the transaction records the employee's ID.
- Freeze `ACTIVE` accounts and unfreeze `FROZEN` ones. A reason is required and is saved as a note.
- Add notes with tags, view an account's notes, search an account's notes by tag, and view a customer's activity log.

Customers and employees log in separately and get separate menus. Notes and logs are never shown to customers.

## Technologies

Java 27, Maven, PostgreSQL (JDBC 42.7.4), MongoDB (`mongodb-driver-sync` 5.6.0, local or Atlas), Password4j 1.8.4 (Argon2), JUnit 5.11.4, Git/GitHub. Optional: Node.js, `@faker-js/faker` and mongosh for mock MongoDB data.

## Architecture

```
src/main/java/com/bankingapp
├── presentation/   ConsoleApp (entry point), CustomerMenu, EmployeeMenu, InputHelper, Printer
├── service/        Business rules and hashing (hashStringHandler)
├── dao/            An interface and an implementation per entity
├── model/          Customer, Employee, Account, Transaction, AccountNote, ActivityLog
├── util/           Postgres/ConnectionUtil, MongoDB/MongoConnectionUtil, MongoDB/MongoCollectionHandler
├── exception/      Application exceptions
└── configs/        pepper.properties
```

Requests flow `Console menu -> Service -> DAO interface -> JDBC or MongoDB driver`.

- **Presentation** shows menus, reads input and prints results. It has no SQL or MongoDB code.
- **Service** enforces the rules: valid amounts, no overdrafts, account status, required notes, tag normalization, hashing.
- **DAO** reads and writes the databases and maps rows and documents to models.
- **Wiring:** `ConsoleApp.main` creates the DAO implementations and passes them to the services.

Services depend only on DAO interfaces, so tests can substitute in-memory stubs.

## Database design

| Data | Database | Why |
|---|---|---|
| Customers, employees, accounts, transactions | PostgreSQL | System of record for money. Foreign keys and `UNIQUE` / `CHECK` constraints protect it. |
| Account notes, activity logs | MongoDB | Free-text records with a flexible shape. Tags are an array field that MongoDB can index. |

### PostgreSQL

The full schema is in [`src/main/resources/db/schema.sql`](src/main/resources/db/schema.sql).

| Table | Key columns |
|---|---|
| `customers` | `customer_id` PK, unique `username`, Argon2 `password_hash`, unique `ssn` (HMAC-SHA256 hash, not the plain SSN) |
| `employees` | `employee_id` PK, unique `username`, Argon2 `password_hash` |
| `accounts` | `account_num` PK, `customer_id` FK, `account_type` (`CHECKING`/`SAVINGS`), `status` (`ACTIVE`/`FROZEN`/`CLOSED`), `balance` with `CHECK (balance >= 0)` |
| `transactions` | `transaction_id` PK, `transaction_type` (`DEPOSIT`/`WITHDRAWAL`/`TRANSFER_IN`/`TRANSFER_OUT`/`WIRE`), `amount > 0`, `resulting_balance`, sender and receiver account FKs, nullable `initiated_by_employee_id` FK |

A transfer or wire writes two transaction rows: the sender's (`TRANSFER_OUT` or `WIRE`) and the receiver's (`TRANSFER_IN`). Each account's history shows its own side.

### MongoDB

Both collections are in the `BankingDB` database.

```js
// accountNotes
{ _id: ObjectId(...),
  accountId: NumberLong(1000000001),   // accounts.account_num
  employeeId: NumberLong(1),           // employees.employee_id
  note: "Customer asked for a wire to account 1000000003.",
  tags: ["wire-transfer", "customer-request"],
  timestamp: ISODate("2026-12-01T15:30:00Z") }

// activityLogs
{ _id: ObjectId(...),
  employeeId: NumberLong(1),           // employees.employee_id
  customerId: NumberLong(1),           // customers.customer_id
  actionType: "WIRE_TRANSFER",         // VIEW_ACCOUNTS, WIRE_TRANSFER, FREEZE_ACCOUNT, UNFREEZE_ACCOUNT, CREATE_NOTE
  timestamp: ISODate("2026-12-01T15:30:02Z"),
  details: "Wired $250.00 from account 1000000001 to account 1000000003" }
```

The app doesn't create indexes. Create them once in mongosh:

```js
use BankingDB
db.accountNotes.createIndex({ accountId: 1, timestamp: -1 })
db.accountNotes.createIndex({ tags: 1 })                       // multikey index for tag searches
db.activityLogs.createIndex({ customerId: 1, timestamp: -1 })
db.activityLogs.createIndex({ actionType: 1 })
```

### Note tags

`AccountNoteService` normalizes tags before saving: trim, lowercase, collapse spaces/underscores/hyphens into one hyphen, drop blanks and duplicates. A note with no usable tags is saved as `general`.

| Typed | Saved as |
|---|---|
| `" Customer Request "` | `customer-request` |
| `"fraud_review"` | `fraud-review` |
| `"wire-transfer, Wire Transfer"` | `wire-transfer` |
| *(blank)* | `general` |

Suggested tags shown to employees: `general`, `suspicious-activity`, `customer-request`, `wire-transfer`, `identity-verified`, `fraud-review`, `account-frozen`, `account-unfrozen`, `customer-contact`, `follow-up-required`, `resolved`. Employees can also type new ones.

## Cross-database consistency

MongoDB documents reference PostgreSQL rows by storing their IDs (`accountId`, `employeeId`, `customerId`). MongoDB can't enforce these, so the app does: employees pick accounts that were loaded from PostgreSQL.

PostgreSQL is the system of record:

1. **PostgreSQL first.** MongoDB is written only after the banking change succeeds.
2. **MongoDB failures never undo banking changes.** If a note or log write fails, the wire, freeze or unfreeze stays in place and the employee sees a warning, for example `Warning: the wire worked, but the note could not be saved.`
3. **Notes are collected first.** A required note is typed before the action runs.
4. **Recovery is manual.** A lost note can be re-entered with **Add a note to an account**. A failed log entry is reported but not retried.

## Setup

**Prerequisites:** Java 27+, Maven and PostgreSQL. Optional: Node.js and mongosh for mock data and indexes.

**1. PostgreSQL.** Create a database, then load the schema and sample data:

```bash
createdb <your_database>
psql -d <your_database> -f src/main/resources/db/schema.sql
psql -d <your_database> -f src/main/resources/db/sample_data.sql
```

> `schema.sql` **drops** the four tables before recreating them.

**2. MongoDB.** Use a local server or an Atlas cluster. On Atlas, add your IP address under **Network Access**, or the connection fails with an SSL error. The collections are created on first write. Create the [indexes](#mongodb) above.

Optional mock data (random IDs, doesn't match the PostgreSQL sample data):

```bash
npm install
mongosh "<your_mongodb_connection_url>" accountNotesGenerate.js
mongosh "<your_mongodb_connection_url>" activityLogsGenerate.js
```

**3. Configuration.** Git ignores these two files, so create them in `src/main/resources/`:

```properties
# sqldb.properties
CONNECTION_URL=jdbc:postgresql://localhost:5432/<your_database>
CONNECTION_USERNAME=<your_username>
CONNECTION_PASSWORD=<your_password>
```

```properties
# mongodb.properties  (Atlas: mongodb+srv://<user>:<password>@<cluster-host>/)
CONNECTION_URL=mongodb://localhost:27017/
DATABASE_NAME=BankingDB
```

Hashing reads a pepper from `src/main/java/com/bankingapp/configs/pepper.properties`. The sample passwords were hashed with it, so changing it breaks the sample logins.

> Configuration files are opened by relative path, so run the app from the project root.

## Running

```bash
mvn compile exec:java -Dexec.mainClass=com.bankingapp.Main                    # optional: checks both connections
mvn compile exec:java -Dexec.mainClass=com.bankingapp.presentation.ConsoleApp  # starts the app
```

In IntelliJ, run `com.bankingapp.presentation.ConsoleApp` with the working directory set to the project root.

Choose menu options by typing a number and pressing Enter.

### Sample logins

| Role | Username | Password |
|---|---|---|
| Employee (ID 1) | `rgreen` | `hash_rachel` |
| Employee (ID 2) | `jlee` | `hash_jordan` |
| Customer (ID 1) | `alice` | `hash_alice` |
| Customer (ID 2) | `bob` | `hash_bob` |

Alice owns accounts `1000000001` (checking) and `1000000002` (savings). Bob owns `1000000003` (checking). Most employee actions ask for a **customer ID**, then list that customer's accounts to choose from.

### Employee accounts

Employees can't register through the console. They are created by seeding (`sample_data.sql`), by calling `EmployeeService.createEmployee(...)` from code, or by inserting a row whose `password_hash` came from `hashStringHandler.convertToArgon2(...)`.

## Tests

```bash
mvn test                                            # everything (needs both databases)
mvn test -Dtest='hashStringHandlerTest,*StubTest'   # no database needed
mvn test -Dtest=TransactionServiceTest              # one class
```

- **No database needed:** `CustomerServiceProfileStubTest`, `AccountServiceFreezeStubTest` and `hashStringHandlerTest`. The stub tests swap the DAO for an in-memory class.
- **Database needed:** the other service tests and all `dao/` and `util/` tests, using the databases in your properties files. They insert rows and mostly delete them afterwards, so use a development database loaded with `schema.sql` and `sample_data.sql`.

## DAO implementation

- **PostgreSQL (`CustomerDao`, `EmployeeDao`, `AccountDao`, `TransactionDao`):** each method opens a connection through `ConnectionUtil`, runs a `PreparedStatement`, and closes both with try-with-resources.
- **MongoDB (`AccountNotesDao`, `ActivityLogsDao`):** each opens a `MongoCollectionHandler` in its constructor and closes it in `close()`. `ConsoleApp` closes both on exit. Tag updates use `$addToSet`.

## Extras

- SSNs are stored as an HMAC-SHA256 hash keyed with the pepper, and duplicates are still rejected.
- Faker scripts generate mock notes and logs.
- Service tests run against stub DAOs, with no database.

## Known limitations

- **Transfers aren't one database transaction.** Each DAO call commits on its own. If crediting the receiver fails, the sender's balance is restored by a second update.
- **Missing console options:** filtering history by type or date, filtering logs by action type, and creating employees.
- **Missing note features:** filtering by author or date, searching by several tags, listing tags in use, and a list of open `suspicious-activity` flags.
- **Tag search is partial.** `AccountNotesDao.getNotesByTags` ignores `accountId`. `AccountNoteService.getNotesByTag` filters one account's notes in memory.
- **The database name is hard-coded.** The MongoDB DAOs use `"BankingDB"`; only the no-argument `MongoCollectionHandler()` reads `DATABASE_NAME`.
- **The `exception/` classes aren't thrown yet.** Services return `null` or `false`, so failure messages list possible causes instead of the exact one.
- **Sample SSNs are plain text** in `sample_data.sql`. Customers who register through the app get hashed SSNs.
- **`pepper.properties` is committed** so the sample logins work. A real deployment would keep it out of Git.
