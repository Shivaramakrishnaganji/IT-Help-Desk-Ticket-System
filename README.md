# Mini Ticket Management System
### Core Java | OOP Concepts | Interview Project

---

## What Is This Project?

A **console-based IT Help Desk system** where:
- **Employees** log in and raise support tickets (laptop issues, software requests, etc.)
- **Admins** log in, view all raised tickets, and resolve them

No database. No framework. Just **5 Java classes**, pure OOP.

---

## 🏗️ Unified Architecture (Identical to Employee Management System)

To make it easy to understand, this project follows the **exact same 5-file architecture** as the Employee Management System.

```
MiniTicketSystem/
│
├── Ticket.java       ← Data Class (POJO) - Just holds ticket data
├── User.java         ← Abstract Parent Class - Holds common login fields (id, password)
├── Employee.java     ← Role A (Full Access) - Extends User, raises tickets
├── Admin.java        ← Role B (Limited Access) - Extends User, resolves tickets
└── Main.java         ← Entry Point - Handles login and runs the program
```

### How the two projects mirror each other:
| Component | Ticket System | Employee System | OOP Concept Used |
|---|---|---|---|
| **Data Class** | `Ticket.java` | `Employee.java` | Encapsulation |
| **Abstract Parent** | `User.java` | `Person.java` | Abstraction |
| **Role A (Full)** | `Employee.java` | `Admin.java` | Inheritance + Polymorphism |
| **Role B (Limited)** | `Admin.java` | `Manager.java` | Inheritance + Polymorphism |
| **Entry Point** | `Main.java` | `Main.java` | Polymorphism (Login method) |

---

## Class Diagram (How Classes Relate)

```
                    User   ← abstract class
                   (abstract)
                    │
          ┌─────────┴──────────┐
          │                    │
      Employee              Admin
    (extends User)        (extends User)
          │                    │
          │ creates             │ resolves
          ▼                    ▼
        Ticket ──────── stored in ArrayList<Ticket> in Main
```

---

## Program Flow (How It Runs)

```
Program Starts → Main.java
        │
        ▼
  ┌─── Main Menu Loop ───────────────────────┐
  │                                          │
  │   Choice 1: Employee Login               │
  │       ↓                                  │
  │   loginUser() checks ID + Password       │
  │       ↓                                  │
  │   Employee Menu:                         │
  │     1 → Raise Ticket                     │
  │     2 → View My Tickets                  │
  │     3 → Logout                           │
  │                                          │
  │   Choice 2: Admin Login                  │
  │       ↓                                  │
  │   loginUser() checks ID + Password       │
  │       ↓                                  │
  │   Admin Menu:                            │
  │     1 → View All Tickets                 │
  │     2 → Resolve Ticket                   │
  │     3 → Logout                           │
  └──────────────────────────────────────────┘
```

---

## OOP Concepts — Where Each One Appears

### 1. Encapsulation
> **"Keep fields private. Use getters and setters to control access."**

**Where:** `User.java` and `Ticket.java`
- Fields like `private String password` are hidden.
- They are only accessed through methods like `getPassword()`.

### 2. Abstraction
> **"Hide complexity. Show only what is necessary."**

**Where:** `User.java`
- `User` is an `abstract class` — meaning we cannot do `new User()`.
- It has an abstract method `public abstract void showMenu();` which forces `Employee` and `Admin` to create their own menus.

### 3. Inheritance
> **"Child class gets everything from the parent — for free."**

**Where:** `Employee.java` and `Admin.java`
- Both `extend User`. They automatically get `id`, `name`, `password` and `logout()` without rewriting them.
- They use `super(id, name, password)` in their constructors to pass data to the parent.

### 4. Polymorphism
> **"Same variable type, different actual object. Same method call, different behaviour."**

**Where:** `Main.java`
- We declare: `User emp = new Employee(...)` and `User adm = new Admin(...)`.
- We have one method: `loginUser(User u)`. It accepts both `Employee` and `Admin` because they are both a `User`.
- When we call `emp.showMenu()`, it shows the Employee menu. When we call `adm.showMenu()`, it shows the Admin menu. Java decides at runtime.

---

## Exception Handling — Detailed Explanation

### Where: `Admin.java` → `resolveTicket()`

When an Admin wants to resolve a ticket, they must enter a Ticket ID (which is a number). What if they type letters like `"abc"`? 

**Without Exception Handling:** The program crashes instantly with a `NumberFormatException` and the Admin loses their session.

**With Exception Handling (Our Code):** We use a `try-catch` block.

```java
try {
    int id = Integer.parseInt(scanner.nextLine().trim());
    // ... logic to resolve ticket ...
} catch (NumberFormatException e) {
    System.out.println("  [!] Invalid input. Please enter a numeric Ticket ID.");
}
```
If the user types `"abc"`, the program catches the error, prints a polite message, and **continues running** safely.

---

## Sample Login Credentials

| Role     | ID   | Name   | Password  |
|----------|------|--------|-----------|
| Employee | E101 | Shiva  | 1234      |
| Admin    | A101 | Ramesh | admin123  |

---

## How to Compile and Run

```bash
# Step 1: Go to the project folder
cd "c:\Users\shiva\Documents\EDIKO\Java Project\MiniTicketSystem"

# Step 2: Compile all files
javac *.java

# Step 3: Run the program
java Main
```
