package wealthly.threads;

import wealthly.gui.MainWindow;
import wealthly.manager.FileHandler;
import wealthly.manager.FinanceManager;
import wealthly.model.Displayable;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * REPORT GENERATION THREAD (implements Runnable)
 * ----------------------------------------------
 * Started when the user clicks "Generate Report" on the Dashboard.
 * Builds a text report using StringBuilder and writes it to data/report.txt.
 * It runs on a NEW thread, so the GUI stays responsive while the report is made.
 */
public class ReportGenerator implements Runnable {

    private final FinanceManager manager;
    private final MainWindow window;

    public ReportGenerator(FinanceManager manager, MainWindow window) {
        this.manager = manager;
        this.window = window;
    }

    @Override
    public void run() {
        // StringBuilder is faster than "+" when joining many strings
        StringBuilder sb = new StringBuilder();
        sb.append("========== WEALTHLY FINANCE REPORT ==========\n");
        sb.append("Generated on: ").append(LocalDateTime.now().withNano(0)).append("\n\n");

        sb.append("Total Income  : Rs ").append(manager.getTotalIncome()).append("\n");
        sb.append("Total Expense : Rs ").append(manager.getTotalExpense()).append("\n");
        sb.append("Balance       : Rs ").append(manager.getBalance()).append("\n\n");

        sb.append("--- Spending by Category ---\n");
        for (Map.Entry<String, Double> entry : manager.getSpendingByCategory().entrySet()) {
            sb.append(entry.getKey()).append(" : Rs ").append(entry.getValue()).append("\n");
        }

        // POLYMORPHISM: Transactions, Bills and Goals are all "Displayable",
        // so we can put them in one list and call getDetails() on each.
        List<Displayable> everything = new ArrayList<>();
        everything.addAll(manager.getTransactions());
        everything.addAll(manager.getBillsSorted());
        everything.addAll(manager.getGoals());

        sb.append("\n--- All Records ---\n");
        for (Displayable item : everything) {
            sb.append(item.getDetails()).append("\n");
        }

        String fileName = FileHandler.DATA_FOLDER + "/report.txt";
        try (FileWriter writer = new FileWriter(fileName)) {
            writer.write(sb.toString());
            window.showAlert("REPORT READY: saved to " + fileName + "  (made by " + Thread.currentThread().getName() + ")");
        } catch (IOException e) {
            window.showAlert("REPORT FAILED: " + e.getMessage());
        }
    }
}
