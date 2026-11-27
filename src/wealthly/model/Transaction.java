package wealthly.model;

import wealthly.exception.InvalidAmountException;

import java.time.LocalDate;

/**
 * ABSTRACT CLASS - Transaction
 * ----------------------------
 * A transaction is any money that comes in or goes out.
 * We never create a plain "Transaction" object. We create an Income or an Expense,
 * so this class is ABSTRACT.
 *
 *          Transaction  (abstract)
 *            /      \
 *        Income    Expense        <- HIERARCHICAL INHERITANCE
 *
 * ENCAPSULATION: all fields are private. Other classes can only use them through
 * getters and setters, and setAmount() checks the value before saving it.
 */
public abstract class Transaction implements Displayable {

    private double amount;
    private String category;
    private LocalDate date;
    private String note;

    public Transaction(double amount, String category, LocalDate date, String note)
            throws InvalidAmountException {
        setAmount(amount);              // re-use the validation in setAmount()
        this.category = category;
        this.date = date;
        this.note = note;
    }

    // ---------- ABSTRACT METHODS (child classes MUST write these) ----------

    /** Returns "INCOME" or "EXPENSE". */
    public abstract String getType();

    /**
     * Income returns +amount, Expense returns -amount.
     * Adding getSignedAmount() of every transaction gives us the balance.
     * This is POLYMORPHISM: the same method call behaves differently.
     */
    public abstract double getSignedAmount();

    // ---------- GETTERS & SETTERS (Encapsulation) ----------

    public double getAmount()     { return amount; }
    public String getCategory()   { return category; }
    public LocalDate getDate()    { return date; }
    public String getNote()       { return note; }

    public void setAmount(double amount) throws InvalidAmountException {
        if (amount <= 0) {
            throw new InvalidAmountException("Amount must be greater than 0. You entered: " + amount);
        }
        this.amount = amount;
    }

    public void setNote(String note) { this.note = note; }

    // ---------- Interface method from Displayable ----------

    @Override
    public String getDetails() {
        return getType() + " | " + date + " | " + category + " | Rs " + amount + " | " + note;
    }

    /** One line that we write into transactions.txt (comma separated). */
    public String toFileLine() {
        // remove commas from the note so they don't break our file format
        return getType() + "," + amount + "," + category + "," + date + "," + note.replace(",", " ");
    }
}
