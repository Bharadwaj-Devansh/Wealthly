package wealthly.threads;

import wealthly.gui.MainWindow;
import wealthly.manager.FinanceManager;
import wealthly.model.Bill;

import java.util.HashSet;

/**
 * MULTITHREADING - Way 1: "extends Thread"
 * ----------------------------------------
 * This thread runs in the BACKGROUND, separately from the GUI.
 * Every 10 seconds it checks all bills. If an unpaid bill is due within 3 days
 * (or is already overdue), it sends a reminder to the Notifications box.
 *
 * Because it runs on its own thread, the GUI never freezes while it works.
 */
public class BillReminderThread extends Thread {

    private static final int CHECK_EVERY_MS = 10000;   // 10 seconds
    private static final int REMIND_DAYS_BEFORE = 3;

    private final FinanceManager manager;
    private final MainWindow window;

    /** HashSet = no duplicates. Remembers which bills we already reminded about. */
    private final HashSet<String> alreadyReminded = new HashSet<>();

    public BillReminderThread(FinanceManager manager, MainWindow window) {
        super("Bill-Reminder-Thread");   // give the thread a name
        this.manager = manager;
        this.window = window;
        setDaemon(true);                 // daemon = stops automatically when the app closes
    }

    /** run() is the code the thread executes after we call start(). */
    @Override
    public void run() {
        while (true) {
            for (Bill bill : manager.getBillsSorted()) {
                long days = bill.getDaysLeft();
                if (!bill.isPaid() && days <= REMIND_DAYS_BEFORE) {
                    String key = bill.getName() + bill.getDueDate();
                    // add() returns true only if the key was NOT already in the set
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
                Thread.sleep(CHECK_EVERY_MS);   // wait before checking again
            } catch (InterruptedException e) {
                return;                         // someone asked this thread to stop
            }
        }
    }
}
