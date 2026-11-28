package wealthly.model;

import wealthly.exception.InvalidAmountException;

import java.time.LocalDate;

public abstract class Transaction implements Displayable {
    private double amount;
    private String category;
    private LocalDate date;
    private String note;

    public Transaction(double amount, String category, LocalDate date, String note)
            throws InvalidAmountException {
        setAmount(amount);
        this.category = category;
        this.date = date;
        this.note = note;
    }

    public abstract String getType();

    public abstract double getSignedAmount();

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

    @Override
    public String getDetails() {
        return getType() + " | " + date + " | " + category + " | Rs " + amount + " | " + note;
    }

    public String toFileLine() {
        return getType() + "," + amount + "," + category + "," + date + "," + note.replace(",", " ");
    }
}
