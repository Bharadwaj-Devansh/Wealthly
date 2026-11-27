package wealthly.threads;

import wealthly.gui.MainWindow;
import wealthly.manager.FinanceManager;
import wealthly.model.Budget;

import java.util.HashMap;
import java.util.HashSet;

/**
 * MULTITHREADING - Way 2: "implements Runnable"
 * ---------------------------------------------
 * This class is not a Thread itself. It is a "task" that we give to a Thread:
 *
 *      Thread t = new Thread(new BudgetMonitor(manager, window));
 *      t.start();
 *
 * Every 10 seconds it compares spending with each budget and warns the user
 * when spending reaches 80% (WARNING) or 100% (OVER BUDGET).
 */
public class BudgetMonitor implements Runnable {

    private static final int CHECK_EVERY_MS = 10000;

    private final FinanceManager manager;
    private final MainWindow window;
    private final HashSet<String> alreadyWarned = new HashSet<>();

    public BudgetMonitor(FinanceManager manager, MainWindow window) {
        this.manager = manager;
        this.window = window;
    }

    @Override
    public void run() {
        while (true) {
            HashMap<String, Double> spending = manager.getSpendingByCategory();

            for (Budget budget : manager.getBudgets()) {
                double spent = spending.getOrDefault(budget.getCategory(), 0.0);
                String status = budget.getStatus(spent);

                if (!status.equals("OK")) {
                    // key includes the status, so we warn again if WARNING later becomes OVER BUDGET
                    String key = budget.getCategory() + "-" + status;
                    if (alreadyWarned.add(key)) {
                        window.showAlert("BUDGET " + status + ": " + budget.getCategory() + " - spent Rs "
                                + spent + " of Rs " + budget.getLimit()
                                + " (" + (int) budget.getUsedPercent(spent) + "%)");
                    }
                }
            }

            try {
                Thread.sleep(CHECK_EVERY_MS);
            } catch (InterruptedException e) {
                return;
            }
        }
    }
}
