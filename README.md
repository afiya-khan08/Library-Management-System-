# Library Management System (Java)

## Overview
A **Java Library Management System** built with clean object-oriented design to manage book catalogs, member records, borrowing and return workflows, and due-date tracking. Designed for fast record management, clear state validation, and straightforward setup.

---

## How It Works
```mermaid
flowchart TD
    A["Start Application"] --> B["Main Menu"]
    B --> C["Manage Books"]
    B --> D["Manage Members"]
    B --> E["Issue Book"]
    B --> F["Return Book"]

    C --> C1["Add, Search, List, or Update Books"]
    D --> D1["Register or View Members"]

    E --> E1{"Book Available?"}
    E1 -- "Yes" --> E2["Record Loan and Mark Issued"]
    E1 -- "No" --> E3["Display Unavailable Alert"]

    F --> F1["Locate Active Loan"]
    F1 --> F2["Calculate Due Date or Fine"]
    F2 --> F3["Mark Book Available and Close Loan"]
```

---

## Features
* **Catalog Management:** Add, update, search, and list books by ID, title, author, or availability status.
* **Member Records:** Register and manage library members and their active loans.
* **Borrow & Return Workflows:** Issue books with availability checks, process returns, and track due dates.
* **Input & State Validation:** Prevents duplicate active loans, issuing unavailable copies, or invalid entries.

---

## Tech Stack
* **Language:** Java (JDK 17+ recommended)
* **Core Concepts:** Object-Oriented Programming (OOP), Collections, Exception Handling
* **Interface:** Console / CLI / Swing / JavaFX
* **Storage:** In-Memory Collections / File I/O / JDBC + MySQL

---

## Quick Start
1. **Clone the repository**
   ```bash
   git clone [https://github.com/your-username/library-management-system.git](https://github.com/your-username/library-management-system.git)
   cd library-management-system
   ```

2. **Compile the Java source files**
   ```bash
   javac src/*.java
   ```

3. **Run the application**
   ```bash
   java -cp src Main
   ```
