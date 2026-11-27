package wealthly.manager;

import wealthly.exception.InvalidAmountException;
import wealthly.model.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.PriorityQueue;

/**
 * FinanceManager = the "brain" of the app. It stores ALL the data.
 *
 * JAVA COLLECTIONS used here:
 *   ArrayList<Transaction>    -> list of all incomes & expenses
 *   HashMap<String, Budget>   -> category name  ->  budget  (fast lookup by key)
 *   PriorityQueue<Bill>       -> bills automatically ordered by due date
 *   ArrayList<FinancialGoal>  -> list of savings goals
 *
 * SYNCHRONIZATION:
 *   The GUI and two background threads all use this object at the same time.
 *   Every method is "synchronized", so only ONE thread can be inside this
 *   object at a time. This stops the data from getting mixed up.
 *
 * COMPOSITION / AGGREGATION:
 *   FinanceManager HAS-A list of transactions, bills, budgets and goals.
 */
public class FinanceManager {

    private final ArrayList<Transaction> transactions = new ArrayList<>();
    private final HashMap<String, Budget> budgets = new HashMap<>();
    private final PriorityQueue<Bill> bills = new PriorityQueue<>();
    private final ArrayList<FinancialGoal> goals = new ArrayList<>();

    private boolean loading = false;   // while loading from files we don't save

    // =====================================================================
    //  LOAD / SAVE
    // =====================================================================

    /** Called once when the app starts. */
    public synchronized void loadData() {
        loading = true;
        boolean found = FileHandler.loadAll(this);
        loading = false;
        if (!found) {
            addSampleData();   // first run: no files yet, so show some example data
        }
    }

    /** Saves everything to the data/ folder. Called after every change. */
    public synchronized void save() {
        if (!loading) {
            FileHandler.saveAll(this);
        }
    }

    // =====================================================================
    //  TRANSACTIONS
    // =====================================================================

    public synchronized void addTransaction(Transaction t) {
        transactions.add(t);
        save();
    }

    public synchronized void removeTransaction(Transaction t) {
        transactions.remove(t);
        save();
    }

    /** Edit = change the amount and note of an existing transaction. */
    public synchronized void editTransaction(Transaction t, double newAmount, String newNote)
            throws InvalidAmountException {
        t.setAmount(newAmount);
        t.setNote(newNote);
        save();
    }

    /** Returns a COPY, so the GUI can loop over it safely while threads run. */
    public synchronized List<Transaction> getTransactions() {
        return new ArrayList<>(transactions);
    }

    /** Search by category or note (String methods: toLowerCase + contains). */
    public synchronized List<Transaction> search(String text) {
        String key = text.toLowerCase().trim();
        List<Transaction> result = new ArrayList<>();
        for (Transaction t : transactions) {
            if (t.getCategory().toLowerCase().contains(key)
                    || t.getNote().toLowerCase().contains(key)
                    || t.getType().toLowerCase().contains(key)) {
                result.add(t);
            }
        }
        return result;
    }

    public synchronized double getTotalIncome() {
        double total = 0;
        for (Transaction t : transactions) {
            if (t instanceof Income) {
                total += t.getAmount();
            }
        }
        return total;
    }

    public synchronized double getTotalExpense() {
        double total = 0;
        for (Transaction t : transactions) {
            if (t instanceof Expense) {
                total += t.getAmount();
            }
        }
        return total;
    }

    /** POLYMORPHISM: getSignedAmount() is + for Income and - for Expense. */
    public synchronized double getBalance() {
        double balance = 0;
        for (Transaction t : transactions) {
            balance += t.getSignedAmount();
        }
        return balance;
    }

    /** HashMap: category -> total money spent in that category. */
    public synchronized HashMap<String, Double> getSpendingByCategory() {
        HashMap<String, Double> map = new HashMap<>();
        for (Transaction t : transactions) {
            if (t instanceof Expense) {
                double old = map.getOrDefault(t.getCategory(), 0.0);
                map.put(t.getCategory(), old + t.getAmount());
            }
        }
        return map;
    }

    // =====================================================================
    //  BUDGETS
    // =====================================================================

    /** If a budget for this category already exists, it is replaced. */
    public synchronized void setBudget(String category, double limit) throws InvalidAmountException {
        if (limit <= 0) {
            throw new InvalidAmountException("Budget limit must be greater than 0.");
        }
        budgets.put(category, new Budget(category, limit));
        save();
    }

    public synchronized void removeBudget(String category) {
        budgets.remove(category);
        save();
    }

    public synchronized List<Budget> getBudgets() {
        return new ArrayList<>(budgets.values());
    }

    // =====================================================================
    //  BILLS
    // =====================================================================

    public synchronized void addBill(Bill bill) {
        bills.add(bill);
        save();
    }

    public synchronized void removeBill(Bill bill) {
        bills.remove(bill);
        save();
    }

    /**
     * Marks a bill as paid and records it as an Expense automatically.
     * If the bill is monthly, next month's bill is created.
     */
    public synchronized void payBill(Bill bill) throws InvalidAmountException {
        bill.markPaid();
        transactions.add(new Expense(bill.getAmount(), "Bills", LocalDate.now(), "Paid bill: " + bill.getName()));
        if (bill.isMonthly()) {
            bills.add(new Bill(bill.getName(), bill.getAmount(), bill.getDueDate().plusMonths(1), true, false));
        }
        save();
    }

    /**
     * A PriorityQueue does not keep its items in order when you loop over it.
     * Only poll() gives the "smallest" (earliest due) item. So we copy the queue
     * and poll() one by one to get a fully sorted list.
     */
    public synchronized List<Bill> getBillsSorted() {
        PriorityQueue<Bill> copy = new PriorityQueue<>(bills);
        List<Bill> sorted = new ArrayList<>();
        while (!copy.isEmpty()) {
            sorted.add(copy.poll());
        }
        return sorted;
    }

    public synchronized int getUnpaidBillCount() {
        int count = 0;
        for (Bill b : bills) {
            if (!b.isPaid()) count++;
        }
        return count;
    }

    // =====================================================================
    //  GOALS
    // =====================================================================

    public synchronized void addGoal(FinancialGoal goal) {
        goals.add(goal);
        save();
    }

    public synchronized void removeGoal(FinancialGoal goal) {
        goals.remove(goal);
        save();
    }

    public synchronized void addMoneyToGoal(FinancialGoal goal, double amount) throws InvalidAmountException {
        goal.addMoney(amount);
        save();
    }

    public synchronized List<FinancialGoal> getGoals() {
        return new ArrayList<>(goals);
    }

    // =====================================================================
    //  SAMPLE DATA (only used the very first time the app runs)
    // =====================================================================

    private void addSampleData() {
        LocalDate today = LocalDate.now();
        try {
            transactions.add(new Income(25000, "Pocket Money", today.minusDays(20), "Monthly pocket money"));
            transactions.add(new Income(8000, "Freelance", today.minusDays(10), "Website design project"));
            transactions.add(new Expense(1200, "Food", today.minusDays(15), "Canteen"));
            transactions.add(new Expense(1500, "Food", today.minusDays(5), "Dinner with friends"));
            transactions.add(new Expense(2500, "Shopping", today.minusDays(8), "New shoes"));
            transactions.add(new Expense(900, "Travel", today.minusDays(6), "Metro card recharge"));
            transactions.add(new Expense(3000, "Education", today.minusDays(12), "Java book and course"));
            transactions.add(new Expense(500, "Entertainment", today.minusDays(3), "Movie tickets"));

            budgets.put("Food", new Budget("Food", 3000));          // 2700 spent -> WARNING
            budgets.put("Shopping", new Budget("Shopping", 2000));  // 2500 spent -> OVER BUDGET
            budgets.put("Travel", new Budget("Travel", 2000));      //  900 spent -> OK

            bills.add(new Bill("Mobile Recharge", 299, today.plusDays(2), true, false));
            bills.add(new Bill("WiFi", 799, today.plusDays(6), true, false));
            bills.add(new Bill("College Bus Fee", 4500, today.plusDays(20), false, false));

            goals.add(new FinancialGoal("New Laptop", 60000, 15000, today.plusMonths(6)));
            goals.add(new FinancialGoal("Goa Trip", 15000, 9000, today.plusMonths(2)));
        } catch (InvalidAmountException e) {
            System.out.println("Sample data error: " + e.getMessage());
        }
        save();
    }
}
