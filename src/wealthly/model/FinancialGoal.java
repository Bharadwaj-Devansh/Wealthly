package wealthly.model;

import wealthly.exception.InvalidAmountException;

import java.time.LocalDate;

/**
 * FinancialGoal = something we are saving money for.
 * Example: "New Laptop", target Rs 60000, saved Rs 15000 so far.
 */
public class FinancialGoal implements Displayable {

    private final String name;
    private final double targetAmount;
    private double savedAmount;
    private final LocalDate deadline;

    public FinancialGoal(String name, double targetAmount, double savedAmount, LocalDate deadline) {
        this.name = name;
        this.targetAmount = targetAmount;
        this.savedAmount = savedAmount;
        this.deadline = deadline;
    }

    public String getName()         { return name; }
    public double getTargetAmount() { return targetAmount; }
    public double getSavedAmount()  { return savedAmount; }
    public LocalDate getDeadline()  { return deadline; }

    /** Add money to the goal. Throws our custom exception if the amount is wrong. */
    public void addMoney(double amount) throws InvalidAmountException {
        if (amount <= 0) {
            throw new InvalidAmountException("Amount to add must be greater than 0.");
        }
        savedAmount = savedAmount + amount;
    }

    /** Progress from 0 to 100 (never more than 100). */
    public int getProgressPercent() {
        int percent = (int) ((savedAmount / targetAmount) * 100);
        return Math.min(percent, 100);
    }

    public boolean isCompleted() {
        return savedAmount >= targetAmount;
    }

    @Override
    public String getDetails() {
        return name + " | saved Rs " + savedAmount + " of Rs " + targetAmount
                + " (" + getProgressPercent() + "%) | deadline " + deadline;
    }

    public String toFileLine() {
        return name.replace(",", " ") + "," + targetAmount + "," + savedAmount + "," + deadline;
    }
}
