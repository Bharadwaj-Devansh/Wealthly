package wealthly.model;

/**
 * Budget = a spending limit for ONE category.
 * Example: "Food" -> Rs 3000 per month.
 */
public class Budget {

    private final String category;
    private final double limit;

    public Budget(String category, double limit) {
        this.category = category;
        this.limit = limit;
    }

    public String getCategory() { return category; }
    public double getLimit()    { return limit; }

    /** How much of the budget is used, in percent. */
    public double getUsedPercent(double spent) {
        return (spent / limit) * 100;
    }

    /**
     * Returns "OK", "WARNING" (80% or more used) or "OVER BUDGET".
     * Uses simple if-else control statements.
     */
    public String getStatus(double spent) {
        double percent = getUsedPercent(spent);
        if (percent >= 100) {
            return "OVER BUDGET";
        } else if (percent >= 80) {
            return "WARNING";
        } else {
            return "OK";
        }
    }
}
