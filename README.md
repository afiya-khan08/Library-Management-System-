# Library Management System (Java Swing + MySQL)

A desktop library-management application for Java 21, Swing, JDBC, Maven and MySQL.

## Features
- Admin login with PBKDF2 password hashing
- Dashboard counts for books, copies, members and active loans
- Add, edit and delete books
- Register, edit and delete members
- Issue an available book copy to a member
- Return books and calculate an overdue fee estimate (₹2 per overdue day)
- Searchable tables and validation
- SQL prepared statements and transaction handling for issue/return

## Requirements
- JDK 21+
- Maven 3.9+
- MySQL 8.x

Check tools:
```bash
java -version
mvn -version
```

## 1. Create the database
Open MySQL Workbench or log in with the MySQL CLI and run `database/schema.sql`.
The schema creates a database named `library_management`.

## 2. Configure the database
Set these environment variables before launching. Do not put real passwords in source code.

```bash
export LIBRARY_DB_URL="jdbc:mysql://localhost:3306/library_management?useSSL=false&serverTimezone=UTC"
export LIBRARY_DB_USER="root"
export LIBRARY_DB_PASSWORD="your_mysql_password"
```

If your MySQL user is not `root`, replace the user. The variables only apply to the current terminal session.

## 3. Create the first admin account
From the project root, run:
```bash
mvn -q -DskipTests compile exec:java -Dexec.mainClass=com.library.SetupAdmin
```
Enter an admin username and password when prompted. Passwords are stored as PBKDF2 hashes, not plaintext.

## 4. Run the app
```bash
mvn clean compile exec:java
```
Log in with the admin account you created.

## VS Code
1. Open the extracted `LibraryManagementSystem` folder (the one containing `pom.xml`).
2. Install **Extension Pack for Java** from Microsoft.
3. Ensure VS Code uses JDK 21 or newer.
4. Open Terminal > New Terminal and run the commands above.

## Notes
- The database connection is configured using environment variables. If the app says it cannot connect, verify MySQL is running, the database exists, and the environment variables are set in the same terminal used to run Maven.
- A book record stores the total number of copies. Issuing reduces available copies; returning increases available copies.
- The overdue fee is an estimate, not a payment-processing feature.
- This is a learning project. For production use, add role permissions, audit logging, stronger operational security, backups and automated tests.
