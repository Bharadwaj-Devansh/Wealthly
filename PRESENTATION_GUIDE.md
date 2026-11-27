# Presentation Guide – Wealthly

Everything needed to present the project and answer viva questions. **Read this once before the presentation.**

---

## Before you start (5 minutes before)

1. Delete the `data` folder (if it exists) so the app starts with fresh sample data.
2. Double-click `run.bat`. The app opens.
3. Keep `src/wealthly` open in VS Code / IntelliJ / Notepad++ to show code when asked.

---

## Who says what (about 3 minutes each)

### Speaker 1: Introduction + Transactions  *(Anusha)*
**Say:**
- "People track money in notebooks, bank apps and reminders separately. Wealthly puts income, expenses, budgets, bills and goals in **one desktop app**, built in **Java Swing**."
- Show the **Dashboard**: 4 cards, the bar chart, and the Notifications box.

**Demo:** go to **Transactions**, then add an Expense: `Food`, `450`, note `Pizza`, then click **Add**. Show that the Dashboard totals change. Type `food` in the search box.

**Code to show:** `model/Transaction.java`, `Income.java`, `Expense.java`
- "`Transaction` is an **abstract class**. `Income` and `Expense` **extend** it (**hierarchical inheritance**)."
- "`getSignedAmount()` returns **+amount** for Income and **−amount** for Expense. That's **polymorphism**: `getBalance()` just adds them all up."
- "All fields are **private** (**encapsulation**). `setAmount()` rejects negative numbers."

---

### Speaker 2: Budgets + Bills + Collections  *(Ashrut)*
**Demo:**
- **Budgets** tab: point out Food = **WARNING** (90%), Shopping = **OVER BUDGET** (125%), Travel = **OK**. Set a new budget: `Entertainment`, `400`. It is already over, so a notification appears within about 10 seconds.
- **Bills** tab: bills are sorted by due date. Select *Mobile Recharge* and click **Mark Selected as Paid**. Next month's bill appears automatically, and an Expense is added in Transactions.

**Code to show:** `manager/FinanceManager.java` (top of file), `model/Bill.java`
- "We use 4 collections: **ArrayList** for transactions and goals, **HashMap** for category → budget, **PriorityQueue** for bills, **HashSet** to avoid duplicate reminders."
- "`Bill` **implements `Comparable<Bill>`**. Its `compareTo()` compares due dates, so the **PriorityQueue** always keeps the earliest bill first."

---

### Speaker 3: Multithreading + File Handling  *(Devansh)*
**Demo:**
- Point at the **Notifications** box: "These messages were not made by clicking anything. **Background threads** created them."
- Click **Generate Report** on the Dashboard. Open `data/report.txt` and show it.
- Close the app, reopen it with `run.bat`, and show that the data is still there. Open `data/transactions.txt`.

**Code to show:** `threads/BillReminderThread.java`, `threads/BudgetMonitor.java`, `manager/FileHandler.java`
- "We made threads **both ways**: `BillReminderThread` **extends Thread**, while `BudgetMonitor` and `ReportGenerator` **implement Runnable**."
- "Each thread loops forever, checks the data, then `Thread.sleep(10000)`. They are **daemon** threads, so they stop when the app closes."
- "The GUI and 2 threads use the same `FinanceManager` at the same time, so its methods are **`synchronized`**: only one thread can enter at a time."
- "`FileHandler` saves every change to text files with `BufferedWriter`, and reads them back with `BufferedReader` on startup. It uses **try-with-resources** so files always close."

---

### Speaker 4: Goals + Exception Handling + GUI + Conclusion  *(Ojasvi)*
**Demo:**
- **Goals** tab: click **Add Money** on *Goa Trip* and type `6000`. It reaches 100%, the bar shows **COMPLETED!**, and a notification appears.
- **Show an error on purpose:** in Transactions type amount `abc`, then `-50`. A red error box appears and the app does **not** crash. Type a date like `27-11-2026` to show the date error.

**Code to show:** `exception/InvalidAmountException.java`, `gui/InputHelper.java` (`parseAmount`), `gui/ChartPanel.java`
- "`InvalidAmountException` is our **custom checked exception** (it extends `Exception`)."
- "In `parseAmount()`, Java throws a built-in `NumberFormatException`. We catch it and throw our own exception up to the screen. That is **exception propagation**."
- "The GUI is **Swing**: `JFrame`, `JTabbedPane`, `JTable`, `JProgressBar`. The chart is drawn by hand in `paintComponent(Graphics g)`, the same idea as `paint()` in an **Applet**. Applets are removed from modern Java, so Swing is the current way to do this."
- **Conclusion:** "Wealthly uses every module of our lab syllabus: OOP, packages, strings, exceptions, collections, threads, graphics and file handling."

---

## Likely viva questions (short answers)

| Question | Answer |
|---|---|
| Why is `Transaction` abstract? | We never create a plain "transaction". It is always Income or Expense. Abstract also forces both child classes to write `getType()` and `getSignedAmount()`. |
| Abstract class vs interface? | An abstract class can have fields and normal methods (`Transaction` has `amount`, getters). An interface is only a contract (`Displayable` just says "have a `getDetails()`"). A class can implement many interfaces but extend only one class. |
| Where is polymorphism? | `getBalance()` calls `getSignedAmount()` on each `Transaction`, and Java runs the Income or Expense version at run time. Also `ReportGenerator` loops over `List<Displayable>` holding transactions, bills and goals. |
| Where is method overriding? | `getType()`, `getSignedAmount()` in Income/Expense, `compareTo()` in Bill, `run()` in threads, `paintComponent()` in ChartPanel. |
| Why `PriorityQueue` for bills? | It automatically keeps the bill with the earliest due date at the front. `Bill.compareTo()` tells it how to compare. |
| Why `HashMap` for budgets? | We look up a budget by its category name. HashMap finds a key very fast and does not allow duplicate keys, so each category has only one budget. |
| Why `HashSet` in the threads? | To remember which reminders we already showed. `add()` returns `false` if it's already there, so the same reminder is never shown twice. |
| Extending `Thread` vs implementing `Runnable`? | `Runnable` is usually better because the class can still extend another class. We used both to show the difference. |
| What does `synchronized` do? | Only one thread can run a synchronized method of that object at a time. Without it, the GUI could add a transaction while a thread is reading the list, and the data could get corrupted (or throw `ConcurrentModificationException`). |
| Why `SwingUtilities.invokeLater` in `showAlert()`? | Swing is not thread-safe. Background threads must hand GUI updates to Swing's own thread (the Event Dispatch Thread). |
| What is a daemon thread? | A background thread that does not keep the program alive. When the window closes, daemon threads stop automatically. |
| Checked vs unchecked exception? | Checked (e.g. our `InvalidAmountException`, `IOException`) must be caught or declared with `throws`, otherwise the code won't compile. Unchecked (e.g. `NumberFormatException`, `DateTimeParseException`) extend `RuntimeException` and are not forced. |
| What is try-with-resources? | `try (BufferedReader r = ...) { }`. Java closes the file automatically, even if an error happens. Used in `FileHandler`. |
| Why `StringBuilder` instead of `+`? | Strings are immutable, so `+` in a loop creates many new objects. `StringBuilder` changes one object, which is faster. Used in `ReportGenerator`. |
| Why did you use text files and not a database? | Text files need no setup, and teachers/teammates can open them in Notepad. A database (JDBC/MySQL) could be added later in `FileHandler` without changing the other classes. |
| How are packages useful here? | Each package has one job: `model` (data), `manager` (logic and saving), `threads` (background work), `gui` (screens), `exception`. Easy to find and change code. |
| What would you add next? | Login for multiple users, a database, monthly reports, and exporting to Excel/PDF. |

---

## If something goes wrong

| Problem | Fix |
|---|---|
| `run.bat` says "Java JDK was not found" | Install Java from https://adoptium.net (tick **Add to PATH**), then **restart** the computer or open a new window. |
| Window opens but data looks strange | Close the app, delete the `data` folder, then run again. |
| Want to show the **reminder** again | Restart the app. Reminders show once per run. |
