package wealthly.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Bill = something we have to pay before a due date (WiFi, mobile recharge, fees...).
 *
 * It implements Comparable<Bill> so that Java knows how to SORT bills.
 * We sort by due date, so the PriorityQueue in FinanceManager always keeps
 * the bill that is due soonest at the front.
 */
public class Bill implements Comparable<Bill>, Displayable {

    private final String name;
    private final double amount;
    private final LocalDate dueDate;
    private final boolean monthly;   // true = repeats every month, false = one-time
    private boolean paid;

    public Bill(String name, double amount, LocalDate dueDate, boolean monthly, boolean paid) {
        this.name = name;
        this.amount = amount;
        this.dueDate = dueDate;
        this.monthly = monthly;
        this.paid = paid;
    }

    public String getName()       { return name; }
    public double getAmount()     { return amount; }
    public LocalDate getDueDate() { return dueDate; }
    public boolean isMonthly()    { return monthly; }
    public boolean isPaid()       { return paid; }
    public void markPaid()        { this.paid = true; }

    /** Days left until the due date. Negative means the bill is overdue. */
    public long getDaysLeft() {
        return ChronoUnit.DAYS.between(LocalDate.now(), dueDate);
    }

    /** Used by PriorityQueue to decide the order: earlier due date comes first. */
    @Override
    public int compareTo(Bill other) {
        return this.dueDate.compareTo(other.dueDate);
    }

    @Override
    public String getDetails() {
        return name + " | Rs " + amount + " | due " + dueDate + " | " + (paid ? "PAID" : "UNPAID");
    }

    public String toFileLine() {
        return name.replace(",", " ") + "," + amount + "," + dueDate + "," + monthly + "," + paid;
    }
}
