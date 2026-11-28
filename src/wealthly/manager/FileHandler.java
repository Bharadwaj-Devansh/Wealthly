package wealthly.manager;

import wealthly.exception.InvalidAmountException;
import wealthly.model.*;

import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class FileHandler {
    public static final String DATA_FOLDER = "data";
    private static final String TRANSACTIONS_FILE = DATA_FOLDER + "/transactions.txt";
    private static final String BUDGETS_FILE = DATA_FOLDER + "/budgets.txt";
    private static final String BILLS_FILE = DATA_FOLDER + "/bills.txt";
    private static final String GOALS_FILE = DATA_FOLDER + "/goals.txt";

    public static void saveAll(FinanceManager manager) {
        new File(DATA_FOLDER).mkdirs();

        List<String> lines = new ArrayList<>();
        for (Transaction t : manager.getTransactions()) lines.add(t.toFileLine());
        writeLines(TRANSACTIONS_FILE, lines);

        lines = new ArrayList<>();
        for (Budget b : manager.getBudgets()) lines.add(b.getCategory() + "," + b.getLimit());
        writeLines(BUDGETS_FILE, lines);

        lines = new ArrayList<>();
        for (Bill b : manager.getBillsSorted()) lines.add(b.toFileLine());
        writeLines(BILLS_FILE, lines);

        lines = new ArrayList<>();
        for (FinancialGoal g : manager.getGoals()) lines.add(g.toFileLine());
        writeLines(GOALS_FILE, lines);
    }

    private static void writeLines(String fileName, List<String> lines) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Could not save " + fileName + ": " + e.getMessage());
        }
    }

    public static boolean loadAll(FinanceManager manager) {
        if (!new File(TRANSACTIONS_FILE).exists()) {
            return false;
        }

        for (String line : readLines(TRANSACTIONS_FILE)) {
            try {
                String[] p = line.split(",", -1);
                double amount = Double.parseDouble(p[1]);
                LocalDate date = LocalDate.parse(p[3]);
                if (p[0].equals("INCOME")) {
                    manager.addTransaction(new Income(amount, p[2], date, p[4]));
                } else {
                    manager.addTransaction(new Expense(amount, p[2], date, p[4]));
                }
            } catch (NumberFormatException | DateTimeParseException
                     | ArrayIndexOutOfBoundsException | InvalidAmountException e) {
                System.out.println("Skipping bad line in transactions.txt: " + line);
            }
        }

        for (String line : readLines(BUDGETS_FILE)) {
            try {
                String[] p = line.split(",");
                manager.setBudget(p[0], Double.parseDouble(p[1]));
            } catch (Exception e) {
                System.out.println("Skipping bad line in budgets.txt: " + line);
            }
        }

        for (String line : readLines(BILLS_FILE)) {
            try {
                String[] p = line.split(",");
                manager.addBill(new Bill(p[0], Double.parseDouble(p[1]), LocalDate.parse(p[2]),
                        Boolean.parseBoolean(p[3]), Boolean.parseBoolean(p[4])));
            } catch (Exception e) {
                System.out.println("Skipping bad line in bills.txt: " + line);
            }
        }

        for (String line : readLines(GOALS_FILE)) {
            try {
                String[] p = line.split(",");
                manager.addGoal(new FinancialGoal(p[0], Double.parseDouble(p[1]),
                        Double.parseDouble(p[2]), LocalDate.parse(p[3])));
            } catch (Exception e) {
                System.out.println("Skipping bad line in goals.txt: " + line);
            }
        }
        return true;
    }

    private static List<String> readLines(String fileName) {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    lines.add(line);
                }
            }
        } catch (FileNotFoundException e) {
        } catch (IOException e) {
            System.out.println("Could not read " + fileName + ": " + e.getMessage());
        }
        return lines;
    }
}
