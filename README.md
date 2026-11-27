# Wealthly – Personal Finance Manager

A simple desktop app, written in **Java (Swing)**, to track income and expenses, set budgets, remember bills and save towards goals.

> **Course:** Object Oriented Programming using Java Lab (24B15CS215), B.Tech 3rd Semester, JIIT
> **Team:** Anusha Jain · Ashrut Kothiyal · Devansh Bharadwaj · Ojasvi Dutt
> **Submitted to:** Dr. Astha Singh · Dr. Shyla

![Dashboard](docs/screenshots/dashboard.png)

---

## How to run it (3 steps)

### Step 1: Install Java (only once)
1. Go to **https://adoptium.net** and click the big **Download Temurin** button (any version 8 or newer works; the latest is fine).
2. Run the installer. On the "Custom Setup" screen, make sure **"Add to PATH"** and **"Set JAVA_HOME"** are turned on.
3. To check: open Command Prompt and type `javac -version`. It should print a version number.

### Step 2: Download this project
- On this GitHub page click the green **`<> Code`** button, then **Download ZIP**, then **unzip** it.
- *(or, if you have git: `git clone https://github.com/Bharadwaj-Devansh/Wealthly.git`)*

### Step 3: Run
- **Windows:** double-click **`run.bat`**
- **Mac / Linux:** open a terminal in the folder and type `sh run.sh`

The app opens with **sample data** already filled in, so it's ready to demo immediately.

> **Using an IDE instead?** Open the `Wealthly` folder in **IntelliJ IDEA** or **VS Code** (with the Java extension), mark `src` as the source folder if it asks, open `src/wealthly/Main.java` and press **Run**.

> **Want to reset the data back to the sample?** Close the app, delete the `data` folder, and run it again.

---

## Features

| Screen | What you can do |
|---|---|
| **Dashboard** | Total income, total expense, balance, unpaid bills, a bar chart of spending by category, upcoming bills, goal progress, and a **Generate Report** button |
| **Transactions** | Add income/expense, choose a category, **edit**, **delete**, and **search** live while typing |
| **Budgets** | Set a monthly limit per category. Status shows **OK** (green), **WARNING** at 80% (orange) or **OVER BUDGET** at 100% (red) |
| **Bills** | Add one-time or monthly bills, always **sorted by due date**. "Mark as Paid" records it as an expense and, for monthly bills, creates next month's bill automatically |
| **Goals** | Create savings goals with a **progress bar**, then add money to them |
| **Notifications** | **Background threads** post bill reminders and budget warnings here automatically |

All data is **saved automatically** to text files in the `data/` folder, so nothing is lost when you close the app.

---

## Project structure

```
Wealthly/
├── run.bat / run.sh                 <- double-click to compile + run
├── README.md                        <- this file
├── PRESENTATION_GUIDE.md            <- who presents what + viva questions
└── src/wealthly/
    ├── Main.java                    <- program starts here
    │
    ├── model/                       <- the "things" in our app
    │   ├── Displayable.java         (interface)
    │   ├── Transaction.java         (abstract class)
    │   ├── Income.java              (extends Transaction)
    │   ├── Expense.java             (extends Transaction)
    │   ├── Budget.java
    │   ├── Bill.java                (implements Comparable)
    │   └── FinancialGoal.java
    │
    ├── exception/
    │   └── InvalidAmountException.java   (our custom exception)
    │
    ├── manager/                     <- the "brain": stores and saves data
    │   ├── FinanceManager.java      (ArrayList, HashMap, PriorityQueue, synchronized)
    │   └── FileHandler.java         (reads/writes the data/*.txt files)
    │
    ├── threads/                     <- background work
    │   ├── BillReminderThread.java  (extends Thread)
    │   ├── BudgetMonitor.java       (implements Runnable)
    │   └── ReportGenerator.java     (implements Runnable, uses StringBuilder)
    │
    └── gui/                         <- everything you see on screen
        ├── MainWindow.java          (JFrame with tabs + notifications)
        ├── DashboardPanel.java
        ├── ChartPanel.java          (bar chart drawn with Graphics)
        ├── TransactionPanel.java
        ├── BudgetPanel.java
        ├── BillPanel.java
        ├── GoalPanel.java
        └── InputHelper.java         (input checking helpers)
```

---

## Where each syllabus topic is used

| Lab module (syllabus) | Where it is in our code |
|---|---|
| **1–2. Java basics, constructors, static, arrays, control statements** | Constructors in every model class · `static final String[] CATEGORIES` in `Income`/`Expense` · static methods in `FileHandler`, `InputHelper` · if-else in `Budget.getStatus()` |
| **3. Inheritance (hierarchical)** | `Transaction` → `Income`, `Expense` |
| **3. Association / Aggregation / Composition** | `FinanceManager` **has** lists of transactions, budgets, bills, goals · `MainWindow` **has** 5 panels |
| **4. Abstract class & abstract methods** | `Transaction` (abstract `getType()`, `getSignedAmount()`) |
| **4. Interfaces** | `Displayable` (our own) · `Comparable<Bill>` · `Runnable` |
| **4. Packages** | `model`, `exception`, `manager`, `threads`, `gui` |
| **Polymorphism** | `getBalance()` adds `getSignedAmount()` (+ for Income, − for Expense) · `ReportGenerator` calls `getDetails()` on a `List<Displayable>` |
| **Encapsulation** | All fields `private`. `setAmount()` rejects bad values |
| **5. String / StringBuilder** | `StringBuilder` in `ReportGenerator` and `DashboardPanel` · `toLowerCase()`, `contains()`, `split()`, `replace()`, `trim()`, `String.format()` |
| **6. Exception handling** | Custom checked `InvalidAmountException` · built-in `NumberFormatException`, `DateTimeParseException`, `IOException`, `InterruptedException` · **multi-catch** and **try-with-resources** in `FileHandler` · **propagation** in `InputHelper.parseAmount()` |
| **7. Collections** | `ArrayList` (transactions, goals) · `HashMap` (budgets, spending per category) · `PriorityQueue` (bills by due date) · `HashSet` (avoid duplicate reminders) · `TreeMap` (sorted chart) |
| **8. Multithreading & synchronization** | `BillReminderThread` (**extends Thread**) · `BudgetMonitor` and `ReportGenerator` (**implements Runnable**) · `synchronized` methods in `FinanceManager` · `SwingUtilities.invokeLater` |
| **9. Applet / Graphics** | Applets are removed from modern Java, so we used **Swing**. `ChartPanel.paintComponent(Graphics g)` draws the bar chart, just like an Applet's `paint(Graphics g)` |
| **File handling** | `FileHandler`: `BufferedReader`, `BufferedWriter`, `FileWriter` |

---

## Class diagram

```mermaid
classDiagram
    class Displayable {
        <<interface>>
        +getDetails() String
    }
    class Transaction {
        <<abstract>>
        -double amount
        -String category
        -LocalDate date
        -String note
        +getType()* String
        +getSignedAmount()* double
        +setAmount(double)
    }
    class Income
    class Expense
    class Bill {
        -String name
        -double amount
        -LocalDate dueDate
        -boolean monthly
        -boolean paid
        +compareTo(Bill) int
        +getDaysLeft() long
    }
    class FinancialGoal {
        -String name
        -double targetAmount
        -double savedAmount
        +addMoney(double)
        +getProgressPercent() int
    }
    class Budget {
        -String category
        -double limit
        +getStatus(double spent) String
    }
    class FinanceManager {
        -ArrayList~Transaction~ transactions
        -HashMap~String,Budget~ budgets
        -PriorityQueue~Bill~ bills
        -ArrayList~FinancialGoal~ goals
        +getBalance() double
        +getSpendingByCategory() HashMap
    }
    class FileHandler {
        +saveAll(FinanceManager)$
        +loadAll(FinanceManager)$
    }
    class BillReminderThread
    class BudgetMonitor
    class ReportGenerator
    class InvalidAmountException

    Displayable <|.. Transaction
    Displayable <|.. Bill
    Displayable <|.. FinancialGoal
    Transaction <|-- Income
    Transaction <|-- Expense
    Exception <|-- InvalidAmountException
    Thread <|-- BillReminderThread
    Runnable <|.. BudgetMonitor
    Runnable <|.. ReportGenerator
    FinanceManager o-- Transaction
    FinanceManager o-- Budget
    FinanceManager o-- Bill
    FinanceManager o-- FinancialGoal
    FinanceManager ..> FileHandler : saves with
    BillReminderThread --> FinanceManager : checks
    BudgetMonitor --> FinanceManager : checks
```

---

## How the data is saved

Every change is written immediately to simple comma-separated text files:

```
data/transactions.txt   EXPENSE,1200.0,Food,2026-11-12,Canteen
data/budgets.txt        Food,3000.0
data/bills.txt          WiFi,799.0,2026-12-03,true,false
data/goals.txt          New Laptop,60000.0,15000.0,2027-05-27
data/report.txt         created by the "Generate Report" button
```

---

## Screenshots

| Transactions | Budgets |
|---|---|
| ![Transactions](docs/screenshots/transactions.png) | ![Budgets](docs/screenshots/budgets.png) |

| Bills | Goals |
|---|---|
| ![Bills](docs/screenshots/bills.png) | ![Goals](docs/screenshots/goals.png) |
