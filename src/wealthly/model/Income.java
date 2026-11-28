package wealthly.model;

import wealthly.exception.InvalidAmountException;

import java.time.LocalDate;

public class Income extends Transaction {
    public static final String[] CATEGORIES = {"Salary", "Pocket Money", "Freelance", "Gift", "Other"};

    public Income(double amount, String category, LocalDate date, String note)
            throws InvalidAmountException {
        super(amount, category, date, note);
    }

    @Override
    public String getType() {
        return "INCOME";
    }

    @Override
    public double getSignedAmount() {
        return getAmount();
    }
}
