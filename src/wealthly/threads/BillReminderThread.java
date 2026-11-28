package wealthly.threads;

import wealthly.gui.MainWindow;
import wealthly.manager.FinanceManager;
import wealthly.model.Bill;

import java.util.HashSet;

public class BillReminderThread extends Thread {
    private static final int CHECK_EVERY_MS = 10000;
    private static final int REMIND_DAYS_BEFORE = 3;

    private final FinanceManager manager;
    private final MainWindow window;

    private final HashSet<String> alreadyReminded = new HashSet<>();

    public BillReminderThread(FinanceManager manager, MainWindow window) {
        super("Bill-Reminder-Thread");
        this.manager = manager;
        this.window = window;
        setDaemon(true);
    }

    @Override
    public void run() {
        while (true) {
            for (Bill bill : manager.getBillsSorted()) {
                long days = bill.getDaysLeft();
                if (!bill.isPaid() && days <= REMIND_DAYS_BEFORE) {
                    String key = bill.getName() + bill.getDueDate();

                    if (alreadyReminded.add(key)) {
                        if (days < 0) {
                            window.showAlert("BILL OVERDUE: " + bill.getName() + " (Rs " + bill.getAmount()
                                    + ") was due on " + bill.getDueDate());
                        } else {
                            window.showAlert("BILL REMINDER: " + bill.getName() + " (Rs " + bill.getAmount()
                                    + ") is due in " + days + " day(s)");
                        }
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
