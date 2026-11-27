package wealthly.gui;

import wealthly.manager.FinanceManager;
import wealthly.model.Bill;
import wealthly.model.FinancialGoal;
import wealthly.threads.ReportGenerator;

import javax.swing.*;
import java.awt.*;

/**
 * DASHBOARD - the home screen.
 * Shows 4 summary cards, the bar chart, upcoming bills, goal progress,
 * and a button that starts the Report Generation thread.
 */
public class DashboardPanel extends JPanel {

    private final FinanceManager manager;

    private final JLabel incomeLabel = new JLabel();
    private final JLabel expenseLabel = new JLabel();
    private final JLabel balanceLabel = new JLabel();
    private final JLabel billsLabel = new JLabel();
    private final ChartPanel chart;
    private final JTextArea summaryArea = new JTextArea();

    public DashboardPanel(FinanceManager manager, MainWindow window) {
        this.manager = manager;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ----- Top: 4 cards -----
        JPanel cards = new JPanel(new GridLayout(1, 4, 10, 0));
        cards.add(createCard("Total Income", incomeLabel, MainWindow.GREEN));
        cards.add(createCard("Total Expense", expenseLabel, MainWindow.RED));
        cards.add(createCard("Current Balance", balanceLabel, MainWindow.BLUE));
        cards.add(createCard("Unpaid Bills", billsLabel, MainWindow.ORANGE));
        add(cards, BorderLayout.NORTH);

        // ----- Centre: chart -----
        chart = new ChartPanel(manager);
        add(chart, BorderLayout.CENTER);

        // ----- Right: upcoming bills + goals -----
        summaryArea.setEditable(false);
        summaryArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane summaryScroll = new JScrollPane(summaryArea);
        summaryScroll.setPreferredSize(new Dimension(340, 100));
        summaryScroll.setBorder(BorderFactory.createTitledBorder("Upcoming Bills & Goals"));
        add(summaryScroll, BorderLayout.EAST);

        // ----- Bottom: report button -----
        JButton reportButton = new JButton("Generate Report  (runs on a new thread)");
        reportButton.addActionListener(e -> {
            Thread reportThread = new Thread(new ReportGenerator(manager, window), "Report-Thread");
            reportThread.start();
            window.showAlert("Report thread started... the GUI is still free to use.");
        });
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(reportButton);
        add(bottom, BorderLayout.SOUTH);
    }

    /** Builds one coloured card with a title and a big number. */
    private JPanel createCard(String title, JLabel valueLabel, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(color);
        card.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));

        valueLabel.setForeground(Color.WHITE);
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 22));

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    public void refresh() {
        incomeLabel.setText(InputHelper.money(manager.getTotalIncome()));
        expenseLabel.setText(InputHelper.money(manager.getTotalExpense()));
        balanceLabel.setText(InputHelper.money(manager.getBalance()));
        billsLabel.setText(String.valueOf(manager.getUnpaidBillCount()));

        StringBuilder sb = new StringBuilder();
        sb.append("UPCOMING BILLS\n");
        for (Bill bill : manager.getBillsSorted()) {
            if (!bill.isPaid()) {
                sb.append(String.format(" %-16s %4d days\n", bill.getName(), bill.getDaysLeft()));
            }
        }
        sb.append("\nSAVINGS GOALS\n");
        for (FinancialGoal goal : manager.getGoals()) {
            sb.append(String.format(" %-16s %4d%%\n", goal.getName(), goal.getProgressPercent()));
        }
        summaryArea.setText(sb.toString());

        chart.repaint();   // ask Java to call paintComponent() again
    }
}
