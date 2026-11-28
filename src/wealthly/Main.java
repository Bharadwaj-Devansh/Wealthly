package wealthly;

import wealthly.gui.MainWindow;
import wealthly.manager.FinanceManager;
import wealthly.threads.BillReminderThread;
import wealthly.threads.BudgetMonitor;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        FinanceManager manager = new FinanceManager();
        manager.loadData();

        SwingUtilities.invokeLater(() -> {
            setNiceLookAndFeel();

            MainWindow window = new MainWindow(manager);
            window.setVisible(true);
            window.showAlert("Welcome to Wealthly! Background threads are now checking your bills and budgets...");

            BillReminderThread billThread = new BillReminderThread(manager, window);
            billThread.start();

            Thread budgetThread = new Thread(new BudgetMonitor(manager, window), "Budget-Monitor-Thread");
            budgetThread.setDaemon(true);
            budgetThread.start();
        });
    }

    private static void setNiceLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if (info.getName().equals("Nimbus")) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
        } catch (Exception e) {
        }
    }
}
