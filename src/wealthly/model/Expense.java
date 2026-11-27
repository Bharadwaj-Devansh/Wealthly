package wealthly.model;

import wealthly.exception.InvalidAmountException;

import java.time.LocalDate;

/**
 * Expense IS-A Transaction  (INHERITANCE using "extends").
 */
public class Expense extends Transaction {

    public static final String[] CATEGORIES =
            {"Food", "Travel", "Shopping", "Bills", "Education", "Entertainment", "Health", "Other"};

    public Expense(double amount, String category, LocalDate date, String note)
            throws InvalidAmountException {
        super(amount, category, date, note);
    }

    @Override
    public String getType() {
        return "EXPENSE";
    }

    @Override
    public double getSignedAmount() {
        return -getAmount();                   // money going OUT -> negative
    }
}
