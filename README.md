# E-Commerce CLI

A Java 8 command-line shop application backed by MySQL. It demonstrates JDBC, a HikariCP connection pool, role-based menus, and a simple DAO/service separation.

## Features

- User registration and sign-in; passwords are stored with PBKDF2 hashing.
- User profile view and updates.
- Admin category and product create/read/update/delete operations.
- Product search and stock-aware cart operations (add, list, update, remove, clear).
- Automatic creation of the `Eco_jdbc` database and application tables on startup.
- Migration support for the original schema's missing user role and product category columns.

The cart currently stores items in the `orders` table. There is no checkout or payment processor integration.

## Requirements

- JDK 8 or later
- Maven 3.6+
- MySQL 5.7+ or MySQL 8

## Run locally

The MySQL account must be allowed to create the `Eco_jdbc` database and its tables. Configure the connection before starting the application:

```powershell
$env:ECOMMERCE_DB_URL = "jdbc:mysql://localhost:3306/"
$env:ECOMMERCE_DB_USER = "root"
$env:ECOMMERCE_DB_PASSWORD = "your-local-mysql-password"
mvn clean compile exec:java
```

Defaults are `jdbc:mysql://localhost:3306/`, user `root`, and an empty password. Do not put real credentials in source control.

Register a user from the welcome menu. To promote that account to administrator, run this once in MySQL:

```sql
UPDATE users SET role = 'ADMIN' WHERE username = 'your_username';
```

New accounts are regular users by default.

## Project structure

```text
src/main/java/org/example/
  Main.java                 Application entry point and dependency wiring
  DatabaseConnection.java   MySQL connection pool and environment configuration
  DatabaseSchema.java       Table creation and legacy schema migration
  *Dao.java                 JDBC persistence operations
  *Service.java             Application and console workflows
  *Menu.java                Role-specific command-line menus
```

## Portfolio presentation

For a portfolio entry, include a short README walkthrough, a schema/ER diagram, and screenshots of the admin and customer workflows. A strong next iteration would expose the existing service operations through a Spring Boot REST API, add automated tests with a disposable MySQL test database, then build a small frontend and Docker Compose setup. Keep the current CLI as a simple proof of the JDBC version.
