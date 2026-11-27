package wealthly.gui;

import wealthly.exception.InvalidAmountException;
import wealthly.manager.FinanceManager;
import wealthly.model.FinancialGoal;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * GOALS screen: create savings goals and see a progress bar for each one.
 */
public class GoalPanel extends JPanel {

    private final FinanceManager manager;
    private final MainWindow window;

    private final JTextField nameField = new JTextField(12);
    private final JTextField targetField = new JTextField(8);
    private final JTextField deadlineField = new JTextField(LocalDate.now().plusMonths(3).toString(), 9);
    private final JPanel goalsList = new JPanel();

    public GoalPanel(FinanceManager manager, MainWindow window) {
        this.manager = manager;
        this.window = window;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ----- Form -----
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.setBorder(BorderFactory.createTitledBorder("New Savings Goal"));
        InputHelper.addField(form, "Goal name:", nameField);
        InputHelper.addField(form, "Target (Rs):", targetField);
        InputHelper.addField(form, "Deadline (yyyy-mm-dd):", deadlineField);
        JButton addButton = new JButton("Add Goal");
        form.add(addButton);
        addButton.addActionListener(e -> addGoal());

        // ----- List of goals (one row per goal, stacked vertically) -----
        goalsList.setLayout(new BoxLayout(goalsList, BoxLayout.Y_AXIS));
        JPanel holder = new JPanel(new BorderLayout());
        holder.add(goalsList, BorderLayout.NORTH);   // keeps rows at the top
        JScrollPane scroll = new JScrollPane(holder);
        scroll.setBorder(BorderFactory.createTitledBorder("My Goals"));

        add(form, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    private void addGoal() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            InputHelper.showError(this, "Please enter a goal name.");
            return;
        }
        try {
            double target = InputHelper.parseAmount(targetField.getText());
            LocalDate deadline = LocalDate.parse(deadlineField.getText().trim());
            manager.addGoal(new FinancialGoal(name, target, 0, deadline));
            nameField.setText("");
            targetField.setText("");
            window.refreshAll();
        } catch (InvalidAmountException e) {
            InputHelper.showError(this, e.getMessage());
        } catch (DateTimeParseException e) {
            InputHelper.showError(this, "Date must be in the format yyyy-mm-dd, e.g. 2027-03-01");
        }
    }

    /** Builds one row: name + details | progress bar | buttons. */
    private JPanel createGoalRow(FinancialGoal goal) {
        JPanel row = new JPanel(new BorderLayout(15, 0));
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        JLabel info = new JLabel("<html><b>" + goal.getName() + "</b><br>"
                + InputHelper.money(goal.getSavedAmount()) + " of " + InputHelper.money(goal.getTargetAmount())
                + "  |  deadline " + goal.getDeadline() + "</html>");
        info.setPreferredSize(new Dimension(320, 40));

        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue(goal.getProgressPercent());
        bar.setStringPainted(true);   // shows "45%" on the bar
        bar.setString(goal.isCompleted() ? "COMPLETED!" : goal.getProgressPercent() + "%");

        JButton addMoneyButton = new JButton("Add Money");
        JButton deleteButton = new JButton("Delete");
        addMoneyButton.addActionListener(e -> addMoney(goal));
        deleteButton.addActionListener(e -> {
            manager.removeGoal(goal);
            window.refreshAll();
        });
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        buttons.add(addMoneyButton);
        buttons.add(deleteButton);

        row.add(info, BorderLayout.WEST);
        row.add(bar, BorderLayout.CENTER);
        row.add(buttons, BorderLayout.EAST);
        return row;
    }

    private void addMoney(FinancialGoal goal) {
        String input = JOptionPane.showInputDialog(this, "How much money to add to '" + goal.getName() + "'?");
        if (input == null) return;   // Cancel pressed
        try {
            manager.addMoneyToGoal(goal, InputHelper.parseAmount(input));
            if (goal.isCompleted()) {
                window.showAlert("GOAL COMPLETED: " + goal.getName() + "! Congratulations!");
            }
            window.refreshAll();
        } catch (InvalidAmountException e) {
            InputHelper.showError(this, e.getMessage());
        }
    }

    public void refresh() {
        goalsList.removeAll();
        for (FinancialGoal goal : manager.getGoals()) {
            goalsList.add(createGoalRow(goal));
        }
        if (manager.getGoals().isEmpty()) {
            goalsList.add(new JLabel("  No goals yet. Add one using the form above."));
        }
        goalsList.revalidate();
        goalsList.repaint();
    }
}
