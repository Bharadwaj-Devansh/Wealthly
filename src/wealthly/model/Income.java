package wealthly.model;

import wealthly.exception.InvalidAmountException;

import java.time.LocalDate;

/**
 * Income IS-A Transaction  (INHERITANCE using "extends").
 * It only needs to write the two abstract methods. Everything else comes from the parent.
 */
public class Income extends Transaction {

    /** static final = a constant shared by the whole class (no object needed). */
    public static final String[] CATEGORIES = {"Salary", "Pocket Money", "Freelance", "Gift", "Other"};

    public Income(double amount, String category, LocalDate date, String note)
            throws InvalidAmountException {
        super(amount, category, date, note);   // call the parent (Transaction) constructor
    }

    @Override
    public String getType() {
        return "INCOME";
    }

    @Override
    public double getSignedAmount() {
        return getAmount();                    // money coming IN  -> positive
    }
}
