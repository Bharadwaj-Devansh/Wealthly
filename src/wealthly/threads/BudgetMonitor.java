package wealthly.threads;

import wealthly.gui.MainWindow;
import wealthly.manager.FinanceManager;
import wealthly.model.Budget;

import java.util.HashMap;
import java.util.HashSet;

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
