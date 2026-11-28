package wealthly.gui;

import wealthly.exception.InvalidAmountException;

import javax.swing.*;
import java.awt.*;

public class InputHelper {
    public static double parseAmount(String text) throws InvalidAmountException {
        double value;
        try {
            value = Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            throw new InvalidAmountException("'" + text + "' is not a valid number.");
        }
        if (value <= 0) {
            throw new InvalidAmountException("Amount must be greater than 0.");
        }
        return value;
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Invalid Input", JOptionPane.ERROR_MESSAGE);
    }

    public static String money(double value) {
        return String.format("Rs %,.2f", value);
    }

    public static void addField(JPanel form, String label, JComponent field) {
        form.add(new JLabel(label));
        form.add(field);
    }
}
