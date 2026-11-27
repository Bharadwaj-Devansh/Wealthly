package wealthly.gui;

import wealthly.exception.InvalidAmountException;

import javax.swing.*;
import java.awt.*;

/**
 * Small helper methods used by all the GUI screens.
 * All methods are STATIC, so we call them like InputHelper.parseAmount("500").
 */
public class InputHelper {

    /**
     * Converts the text typed by the user into a number.
     * EXCEPTION PROPAGATION: if the text is wrong, Double.parseDouble() throws a
     * NumberFormatException (built-in, unchecked). We catch it and throw OUR OWN
     * InvalidAmountException (custom, checked) to the screen that called us.
     */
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

    /** Shows a red error pop-up box. */
    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Invalid Input", JOptionPane.ERROR_MESSAGE);
    }

    /** 12345.5  ->  "Rs 12,345.50" */
    public static String money(double value) {
        return String.format("Rs %,.2f", value);
    }

    /** Puts a label and a component side by side (used to build the forms). */
    public static void addField(JPanel form, String label, JComponent field) {
        form.add(new JLabel(label));
        form.add(field);
    }
}
