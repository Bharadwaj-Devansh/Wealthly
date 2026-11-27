package wealthly.gui;

import wealthly.manager.FinanceManager;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * GRAPHICS - a bar chart drawn by hand.
 * ----------------------------------
 * We override paintComponent(Graphics g), which Java calls every time this panel
 * needs to be drawn. Inside it we draw text and rectangles ourselves.
 * (This is the same idea as the paint() method in an Applet.)
 *
 * Bars: Income (green), Expense (red), then spending in each category (blue).
 */
public class ChartPanel extends JPanel {

    private final FinanceManager manager;

    public ChartPanel(FinanceManager manager) {
        this.manager = manager;
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createTitledBorder("Income vs Expense  &  Category-wise Spending"));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 1. Collect the bars we want to draw
        List<String> labels = new ArrayList<>();
        List<Double> values = new ArrayList<>();
        List<Color> colors = new ArrayList<>();

        labels.add("Total Income");  values.add(manager.getTotalIncome());  colors.add(MainWindow.GREEN);
        labels.add("Total Expense"); values.add(manager.getTotalExpense()); colors.add(MainWindow.RED);

        // TreeMap keeps the categories sorted alphabetically
        TreeMap<String, Double> byCategory = new TreeMap<>(manager.getSpendingByCategory());
        for (Map.Entry<String, Double> entry : byCategory.entrySet()) {
            labels.add("   " + entry.getKey());
            values.add(entry.getValue());
            colors.add(MainWindow.BLUE);
        }

        // 2. Find the biggest value, so the longest bar fills the width
        double max = 1;
        for (double v : values) {
            max = Math.max(max, v);
        }

        // 3. Draw each bar
        int labelWidth = 130;
        int amountWidth = 120;
        int top = 30;
        int rowHeight = Math.max(18, Math.min(32, (getHeight() - top - 15) / labels.size()));
        int maxBarWidth = getWidth() - labelWidth - amountWidth - 30;

        g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
        for (int i = 0; i < labels.size(); i++) {
            int y = top + i * rowHeight;
            int barWidth = (int) ((values.get(i) / max) * maxBarWidth);

            g2.setColor(Color.DARK_GRAY);
            g2.drawString(labels.get(i), 15, y + rowHeight / 2 + 5);

            g2.setColor(colors.get(i));
            g2.fillRoundRect(labelWidth + 15, y + 3, barWidth, rowHeight - 6, 8, 8);

            g2.setColor(Color.DARK_GRAY);
            g2.drawString(InputHelper.money(values.get(i)), labelWidth + 25 + barWidth, y + rowHeight / 2 + 5);
        }
    }
}
