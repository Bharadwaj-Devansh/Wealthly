package wealthly.gui;

import wealthly.manager.FinanceManager;

import javax.swing.*;
import java.awt.*;
import java.time.LocalTime;

public class MainWindow extends JFrame {
    public static final Color GREEN = new Color(46, 160, 67);
    public static final Color RED = new Color(214, 69, 65);
    public static final Color BLUE = new Color(52, 116, 235);
    public static final Color ORANGE = new Color(230, 140, 20);
    public static final Color DARK = new Color(33, 37, 41);

    private final DashboardPanel dashboardPanel;
    private final TransactionPanel transactionPanel;
    private final BudgetPanel budgetPanel;
    private final BillPanel billPanel;
    private final GoalPanel goalPanel;
    private final JTextArea alertArea = new JTextArea(6, 40);

    public MainWindow(FinanceManager manager) {
        super("Wealthly - Personal Finance Manager");

        dashboardPanel = new DashboardPanel(manager, this);
        transactionPanel = new TransactionPanel(manager, this);
        budgetPanel = new BudgetPanel(manager, this);
        billPanel = new BillPanel(manager, this);
        goalPanel = new GoalPanel(manager, this);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Dashboard", dashboardPanel);
        tabs.addTab("Transactions", transactionPanel);
        tabs.addTab("Budgets", budgetPanel);
        tabs.addTab("Bills", billPanel);
        tabs.addTab("Goals", goalPanel);
        tabs.addChangeListener(e -> refreshAll());

        JLabel header = new JLabel("  Wealthly  -  Personal Finance Manager");
        header.setFont(new Font("SansSerif", Font.BOLD, 22));
        header.setForeground(Color.WHITE);
        header.setOpaque(true);
        header.setBackground(DARK);
        header.setPreferredSize(new Dimension(100, 50));

        alertArea.setEditable(false);
        alertArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane alertScroll = new JScrollPane(alertArea);
        alertScroll.setBorder(BorderFactory.createTitledBorder("Notifications  (sent by background threads)"));

        setLayout(new BorderLayout());
        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        add(alertScroll, BorderLayout.SOUTH);

        setSize(1100, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        refreshAll();
    }

    public void refreshAll() {
        dashboardPanel.refresh();
        transactionPanel.refresh();
        budgetPanel.refresh();
        billPanel.refresh();
        goalPanel.refresh();
    }

    public void showAlert(String message) {
        String time = LocalTime.now().withNano(0).toString();
        SwingUtilities.invokeLater(() -> {
            alertArea.append("[" + time + "]  " + message + "\n");
            alertArea.setCaretPosition(alertArea.getDocument().getLength());
        });
    }
}
