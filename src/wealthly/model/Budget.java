package wealthly.model;

public class Budget {
    private final String category;
    private final double limit;

    public Budget(String category, double limit) {
        this.category = category;
        this.limit = limit;
    }

    public String getCategory() { return category; }
    public double getLimit()    { return limit; }

    public double getUsedPercent(double spent) {
        return (spent / limit) * 100;
    }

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
