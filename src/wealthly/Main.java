package wealthly;

import wealthly.gui.MainWindow;
import wealthly.manager.FinanceManager;
import wealthly.threads.BillReminderThread;
import wealthly.threads.BudgetMonitor;

import javax.swing.*;

/**
 * ============================================================
 *   WEALTHLY - Personal Finance Manager
 *   OOP using Java Lab Project, B.Tech 3rd Semester, JIIT
 * ============================================================
 *
 * The program STARTS HERE (main method). It does 4 things:
 *   1. Creates the FinanceManager and loads saved data from the data/ folder
 *   2. Opens the main window (GUI)
 *   3. Starts the Bill Reminder background thread
 *   4. Starts the Budget Monitor background thread
 */
public class Main {

    public static void main(String[] args) {

        // Step 1: create the manager and load data
        FinanceManager manager = new FinanceManager();
        manager.loadData();

        // Swing GUIs should be created on the GUI thread, so we use invokeLater
        SwingUtilities.invokeLater(() -> {
            setNiceLookAndFeel();

            // Step 2: open the window
            MainWindow window = new MainWindow(manager);
            window.setVisible(true);
            window.showAlert("Welcome to Wealthly! Background threads are now checking your bills and budgets...");

            // Step 3: background thread no. 1  (class EXTENDS Thread)
            BillReminderThread billThread = new BillReminderThread(manager, window);
            billThread.start();

            // Step 4: background thread no. 2  (class IMPLEMENTS Runnable)
            Thread budgetThread = new Thread(new BudgetMonitor(manager, window), "Budget-Monitor-Thread");
            budgetThread.setDaemon(true);
            budgetThread.start();
        });
    }

    /** Uses the "Nimbus" theme, which looks cleaner than the default Java theme. */
    private static void setNiceLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if (info.getName().equals("Nimbus")) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
        } catch (Exception e) {
            // if Nimbus is not available, Java's default theme is used - no problem
        }
    }
}
