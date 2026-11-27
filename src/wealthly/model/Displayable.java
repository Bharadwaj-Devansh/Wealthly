package wealthly.model;

/**
 * INTERFACE
 * ---------
 * Any class that "implements Displayable" promises to have a getDetails() method.
 * Transaction, Bill and FinancialGoal all implement it.
 *
 * Why is this useful? The ReportGenerator thread can treat all of them the same
 * way and just call getDetails() on each one (this is POLYMORPHISM).
 */
public interface Displayable {
    String getDetails();
}
