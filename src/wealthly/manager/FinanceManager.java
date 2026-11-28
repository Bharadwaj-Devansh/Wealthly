package wealthly.manager;

import wealthly.exception.InvalidAmountException;
import wealthly.model.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.PriorityQueue;

public class FinanceManager {
    private final ArrayList<Transaction> transactions = new ArrayList<>();
    private final HashMap<String, Budget> budgets = new HashMap<>();
    private final PriorityQueue<Bill> bills = new PriorityQueue<>();
    private final ArrayList<FinancialGoal> goals = new ArrayList<>();

    private boolean loading = false;

    public synchronized void loadData() {
        loading = true;
        boolean found = FileHandler.loadAll(this);
        loading = false;
        if (!found) {
            addSampleData();
        }
    }

    public synchronized void save() {
        if (!loading) {
            FileHandler.saveAll(this);
        }
    }

    public synchronized void addTransaction(Transaction t) {
        transactions.add(t);
        save();
    }

    public synchronized void removeTransaction(Transaction t) {
        transactions.remove(t);
        save();
    }

    public synchronized void editTransaction(Transaction t, double newAmount, String newNote)
            throws InvalidAmountException {
        t.setAmount(newAmount);
        t.setNote(newNote);
        save();
    }

    public synchronized List<Transaction> getTransactions() {
        return new ArrayList<>(transactions);
    }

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

    public synchronized double getBalance() {
        double balance = 0;
        for (Transaction t : transactions) {
            balance += t.getSignedAmount();
        }
        return balance;
    }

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

    public synchronized void addBill(Bill bill) {
        bills.add(bill);
        save();
    }

    public synchronized void removeBill(Bill bill) {
        bills.remove(bill);
        save();
    }

    public synchronized void payBill(Bill bill) throws InvalidAmountException {
        bill.markPaid();
        transactions.add(new Expense(bill.getAmount(), "Bills", LocalDate.now(), "Paid bill: " + bill.getName()));
        if (bill.isMonthly()) {
            bills.add(new Bill(bill.getName(), bill.getAmount(), bill.getDueDate().plusMonths(1), true, false));
        }
        save();
    }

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

            budgets.put("Food", new Budget("Food", 3000));
            budgets.put("Shopping", new Budget("Shopping", 2000));
            budgets.put("Travel", new Budget("Travel", 2000));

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
