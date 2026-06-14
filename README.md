# ExpenseTracker

A complete Core Java 17 console application for tracking expenses with JDBC and MySQL 8.

## Requirements

- Java 17
- MySQL 8
- MySQL Connector/J JAR file, renamed or referenced as `mysql-connector.jar`

## Database Setup

1. Install and start MySQL 8.
2. Log in to MySQL and run this schema first:

```sql
CREATE DATABASE expense_tracker;

USE expense_tracker;

CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE expenses (
    expense_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    category ENUM('Food','Travel','Shopping','Bills','Entertainment','Other') NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    description VARCHAR(255),
    date DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);
```

## Configure Database Connection

Edit `db.properties`:

```properties
db.url=jdbc:mysql://localhost:3306/expense_tracker
db.username=root
db.password=your_password
```

## Compile

Place `mysql-connector.jar` in the project root, then run:

```bash
javac -cp .;mysql-connector.jar **/*.java
```

On Windows PowerShell, if `**/*.java` is not expanded, use:

```powershell
javac -cp ".;mysql-connector.jar" Main.java util\DBConnection.java model\User.java model\Expense.java dao\UserDAO.java dao\ExpenseDAO.java service\UserService.java service\ExpenseService.java
```

## Run

```bash
java -cp .;mysql-connector.jar Main
```

The app provides registration, login, adding expenses, viewing expenses, filtering by category or date range, monthly summaries, deletion, and total spending.
