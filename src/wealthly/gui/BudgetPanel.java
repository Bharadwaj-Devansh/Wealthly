package wealthly.gui;

import wealthly.exception.InvalidAmountException;
import wealthly.manager.FinanceManager;
import wealthly.model.Budget;
import wealthly.model.Expense;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.HashMap;
import java.util.List;

/**
 * BUDGETS screen: set a spending limit for a category and see how much is used.
 * Status is OK (green), WARNING at 80% (orange) or OVER BUDGET at 100% (red).
 */
public class BudgetPanel extends JPanel {

    private final FinanceManager manager;
    private final MainWindow window;

    private final JComboBox<String> categoryBox = new JComboBox<>(Expense.CATEGORIES);
    private final JTextField limitField = new JTextField(8);
    private final DefaultTableModel tableModel;
    private final JTable table;
    private List<Budget> shown;

    public BudgetPanel(FinanceManager manager, MainWindow window) {
        this.manager = manager;
        this.window = window;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ----- Form -----
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.setBorder(BorderFactory.createTitledBorder("Set Monthly Budget  (setting it again replaces the old limit)"));
        InputHelper.addField(form, "Category:", categoryBox);
        InputHelper.addField(form, "Limit (Rs):", limitField);
        JButton setButton = new JButton("Set Budget");
        form.add(setButton);
        setButton.addActionListener(e -> setBudget());

        // ----- Table -----
        String[] columns = {"Category", "Limit", "Spent", "Remaining", "Used %", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(24);
        table.getColumnModel().getColumn(5).setCellRenderer(new StatusColourRenderer());

        // ----- Button -----
        JButton removeButton = new JButton("Remove Selected Budget");
        removeButton.addActionListener(e -> removeSelected());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(removeButton);

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    private void setBudget() {
        try {
            double limit = InputHelper.parseAmount(limitField.getText());
            manager.setBudget((String) categoryBox.getSelectedItem(), limit);
            limitField.setText("");
            window.refreshAll();
        } catch (InvalidAmountException e) {
            InputHelper.showError(this, e.getMessage());
        }
    }

    private void removeSelected() {
        int row = table.getSelectedRow();
        if (row == -1) {
            InputHelper.showError(this, "Please select a budget first.");
            return;
        }
        manager.removeBudget(shown.get(row).getCategory());
        window.refreshAll();
    }

    public void refresh() {
        HashMap<String, Double> spending = manager.getSpendingByCategory();
        shown = manager.getBudgets();
        tableModel.setRowCount(0);
        for (Budget b : shown) {
            double spent = spending.getOrDefault(b.getCategory(), 0.0);
            tableModel.addRow(new Object[]{
                    b.getCategory(),
                    InputHelper.money(b.getLimit()),
                    InputHelper.money(spent),
                    InputHelper.money(b.getLimit() - spent),
                    (int) b.getUsedPercent(spent) + "%",
                    b.getStatus(spent)
            });
        }
    }

    /**
     * Colours the "Status" cell. This is a small class INSIDE BudgetPanel
     * (an inner class) that EXTENDS a Swing class and OVERRIDES one method.
     */
    private static class StatusColourRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            Component cell = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            String status = String.valueOf(value);
            if (status.equals("OVER BUDGET")) {
                cell.setForeground(MainWindow.RED);
            } else if (status.equals("WARNING")) {
                cell.setForeground(MainWindow.ORANGE);
            } else {
                cell.setForeground(MainWindow.GREEN);
            }
            cell.setFont(cell.getFont().deriveFont(Font.BOLD));
            return cell;
        }
    }
}
