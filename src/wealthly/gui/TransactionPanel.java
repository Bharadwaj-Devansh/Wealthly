package wealthly.gui;

import wealthly.exception.InvalidAmountException;
import wealthly.manager.FinanceManager;
import wealthly.model.Expense;
import wealthly.model.Income;
import wealthly.model.Transaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * TRANSACTIONS screen: add, edit, delete, search and view all incomes & expenses.
 */
public class TransactionPanel extends JPanel {

    private final FinanceManager manager;
    private final MainWindow window;

    private final JComboBox<String> typeBox = new JComboBox<>(new String[]{"Expense", "Income"});
    private final JComboBox<String> categoryBox = new JComboBox<>();
    private final JTextField amountField = new JTextField(8);
    private final JTextField dateField = new JTextField(LocalDate.now().toString(), 9);
    private final JTextField noteField = new JTextField(15);
    private final JTextField searchField = new JTextField(20);

    private final DefaultTableModel tableModel;
    private final JTable table;

    /** The transactions currently shown in the table (row 0 = shown.get(0), ...). */
    private List<Transaction> shown = new ArrayList<>();

    public TransactionPanel(FinanceManager manager, MainWindow window) {
        this.manager = manager;
        this.window = window;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ----- Top: the "Add Transaction" form -----
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.setBorder(BorderFactory.createTitledBorder("Add Transaction"));
        InputHelper.addField(form, "Type:", typeBox);
        InputHelper.addField(form, "Category:", categoryBox);
        InputHelper.addField(form, "Amount:", amountField);
        InputHelper.addField(form, "Date (yyyy-mm-dd):", dateField);
        InputHelper.addField(form, "Note:", noteField);
        JButton addButton = new JButton("Add");
        form.add(addButton);

        updateCategories();
        typeBox.addActionListener(e -> updateCategories());   // change categories when type changes
        addButton.addActionListener(e -> addTransaction());

        // ----- Centre: search box + table -----
        String[] columns = {"Type", "Date", "Category", "Amount", "Note"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;   // user cannot type directly in the table
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(24);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchBar.add(new JLabel("Search (category / note / type):"));
        searchBar.add(searchField);
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                refresh();   // filter the table while the user types
            }
        });

        JPanel centre = new JPanel(new BorderLayout());
        centre.add(searchBar, BorderLayout.NORTH);
        centre.add(new JScrollPane(table), BorderLayout.CENTER);

        // ----- Bottom: edit / delete buttons -----
        JButton editButton = new JButton("Edit Selected");
        JButton deleteButton = new JButton("Delete Selected");
        editButton.addActionListener(e -> editSelected());
        deleteButton.addActionListener(e -> deleteSelected());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(editButton);
        buttons.add(deleteButton);

        add(form, BorderLayout.NORTH);
        add(centre, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    /** Shows Income categories or Expense categories depending on the chosen type. */
    private void updateCategories() {
        categoryBox.removeAllItems();
        String[] categories = typeBox.getSelectedItem().equals("Income") ? Income.CATEGORIES : Expense.CATEGORIES;
        for (String c : categories) {
            categoryBox.addItem(c);
        }
    }

    private void addTransaction() {
        try {
            double amount = InputHelper.parseAmount(amountField.getText());
            LocalDate date = LocalDate.parse(dateField.getText().trim());
            String category = (String) categoryBox.getSelectedItem();
            String note = noteField.getText().trim();

            // POLYMORPHISM: the variable type is Transaction, the object is Income OR Expense
            Transaction t;
            if (typeBox.getSelectedItem().equals("Income")) {
                t = new Income(amount, category, date, note);
            } else {
                t = new Expense(amount, category, date, note);
            }
            manager.addTransaction(t);

            amountField.setText("");
            noteField.setText("");
            window.refreshAll();

        } catch (InvalidAmountException e) {          // our custom exception
            InputHelper.showError(this, e.getMessage());
        } catch (DateTimeParseException e) {           // built-in exception
            InputHelper.showError(this, "Date must be in the format yyyy-mm-dd, e.g. 2026-11-27");
        }
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row == -1) {
            InputHelper.showError(this, "Please select a transaction in the table first.");
            return;
        }
        Transaction t = shown.get(row);
        String newAmount = JOptionPane.showInputDialog(this, "New amount:", t.getAmount());
        if (newAmount == null) return;                 // user pressed Cancel
        String newNote = JOptionPane.showInputDialog(this, "New note:", t.getNote());
        if (newNote == null) return;

        try {
            manager.editTransaction(t, InputHelper.parseAmount(newAmount), newNote.trim());
            window.refreshAll();
        } catch (InvalidAmountException e) {
            InputHelper.showError(this, e.getMessage());
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row == -1) {
            InputHelper.showError(this, "Please select a transaction in the table first.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Delete this transaction?", "Confirm",
                JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            manager.removeTransaction(shown.get(row));
            window.refreshAll();
        }
    }

    public void refresh() {
        String text = searchField.getText();
        shown = text.trim().isEmpty() ? manager.getTransactions() : manager.search(text);

        // sort newest first (lambda used as a Comparator)
        shown.sort((a, b) -> b.getDate().compareTo(a.getDate()));

        tableModel.setRowCount(0);   // clear the table
        for (Transaction t : shown) {
            tableModel.addRow(new Object[]{
                    t.getType(), t.getDate(), t.getCategory(), InputHelper.money(t.getAmount()), t.getNote()
            });
        }
    }
}
