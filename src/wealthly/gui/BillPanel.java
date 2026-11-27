package wealthly.gui;

import wealthly.exception.InvalidAmountException;
import wealthly.manager.FinanceManager;
import wealthly.model.Bill;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * BILLS screen: add bills, mark them paid, delete them.
 * Bills are stored in a PriorityQueue, so the bill due soonest is always on top.
 */
public class BillPanel extends JPanel {

    private final FinanceManager manager;
    private final MainWindow window;

    private final JTextField nameField = new JTextField(12);
    private final JTextField amountField = new JTextField(7);
    private final JTextField dueField = new JTextField(LocalDate.now().plusDays(7).toString(), 9);
    private final JCheckBox monthlyBox = new JCheckBox("Monthly bill");
    private final DefaultTableModel tableModel;
    private final JTable table;
    private List<Bill> shown;

    public BillPanel(FinanceManager manager, MainWindow window) {
        this.manager = manager;
        this.window = window;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ----- Form -----
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.setBorder(BorderFactory.createTitledBorder("Add Bill"));
        InputHelper.addField(form, "Bill name:", nameField);
        InputHelper.addField(form, "Amount:", amountField);
        InputHelper.addField(form, "Due date (yyyy-mm-dd):", dueField);
        form.add(monthlyBox);
        JButton addButton = new JButton("Add Bill");
        form.add(addButton);
        addButton.addActionListener(e -> addBill());

        // ----- Table -----
        String[] columns = {"Bill", "Amount", "Due Date", "Days Left", "Type", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(24);

        // ----- Buttons -----
        JButton payButton = new JButton("Mark Selected as Paid");
        JButton deleteButton = new JButton("Delete Selected");
        payButton.addActionListener(e -> paySelected());
        deleteButton.addActionListener(e -> deleteSelected());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(new JLabel("Paying a bill also adds it as an Expense.   "));
        bottom.add(payButton);
        bottom.add(deleteButton);

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    private void addBill() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            InputHelper.showError(this, "Please enter a bill name.");
            return;
        }
        try {
            double amount = InputHelper.parseAmount(amountField.getText());
            LocalDate due = LocalDate.parse(dueField.getText().trim());
            manager.addBill(new Bill(name, amount, due, monthlyBox.isSelected(), false));
            nameField.setText("");
            amountField.setText("");
            window.refreshAll();
        } catch (InvalidAmountException e) {
            InputHelper.showError(this, e.getMessage());
        } catch (DateTimeParseException e) {
            InputHelper.showError(this, "Date must be in the format yyyy-mm-dd, e.g. 2026-12-05");
        }
    }

    private void paySelected() {
        int row = table.getSelectedRow();
        if (row == -1) {
            InputHelper.showError(this, "Please select a bill first.");
            return;
        }
        Bill bill = shown.get(row);
        if (bill.isPaid()) {
            InputHelper.showError(this, "This bill is already paid.");
            return;
        }
        try {
            manager.payBill(bill);
            window.showAlert("Paid " + bill.getName() + " (Rs " + bill.getAmount() + ")"
                    + (bill.isMonthly() ? " - next month's bill was added automatically." : ""));
            window.refreshAll();
        } catch (InvalidAmountException e) {
            InputHelper.showError(this, e.getMessage());
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row == -1) {
            InputHelper.showError(this, "Please select a bill first.");
            return;
        }
        manager.removeBill(shown.get(row));
        window.refreshAll();
    }

    public void refresh() {
        shown = manager.getBillsSorted();   // already sorted by due date (PriorityQueue)
        tableModel.setRowCount(0);
        for (Bill b : shown) {
            String status;
            if (b.isPaid()) {
                status = "PAID";
            } else if (b.getDaysLeft() < 0) {
                status = "OVERDUE";
            } else {
                status = "UNPAID";
            }
            tableModel.addRow(new Object[]{
                    b.getName(),
                    InputHelper.money(b.getAmount()),
                    b.getDueDate(),
                    b.isPaid() ? "-" : String.valueOf(b.getDaysLeft()),
                    b.isMonthly() ? "Monthly" : "One-time",
                    status
            });
        }
    }
}
