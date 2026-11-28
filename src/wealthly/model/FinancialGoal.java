package wealthly.model;

import wealthly.exception.InvalidAmountException;

import java.time.LocalDate;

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

    public void addMoney(double amount) throws InvalidAmountException {
        if (amount <= 0) {
            throw new InvalidAmountException("Amount to add must be greater than 0.");
        }
        savedAmount = savedAmount + amount;
    }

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
