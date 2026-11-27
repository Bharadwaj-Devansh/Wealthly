package wealthly.manager;

import wealthly.exception.InvalidAmountException;
import wealthly.model.*;

import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * FILE HANDLING
 * -------------
 * Saves all data into simple text files inside the "data" folder, so nothing is
 * lost when the app is closed. Every line is one record, values separated by commas.
 *
 *   data/transactions.txt   ->  EXPENSE,1200.0,Food,2026-11-12,Canteen
 *   data/budgets.txt        ->  Food,3000.0
 *   data/bills.txt          ->  WiFi,799.0,2026-12-03,true,false
 *   data/goals.txt          ->  New Laptop,60000.0,15000.0,2027-05-27
 *
 * All methods are STATIC: we call them as FileHandler.saveAll(...) without
 * creating a FileHandler object.
 */
public class FileHandler {

    public static final String DATA_FOLDER = "data";
    private static final String TRANSACTIONS_FILE = DATA_FOLDER + "/transactions.txt";
    private static final String BUDGETS_FILE = DATA_FOLDER + "/budgets.txt";
    private static final String BILLS_FILE = DATA_FOLDER + "/bills.txt";
    private static final String GOALS_FILE = DATA_FOLDER + "/goals.txt";

    // =====================================================================
    //  SAVE
    // =====================================================================

    public static void saveAll(FinanceManager manager) {
        new File(DATA_FOLDER).mkdirs();   // create the folder if it doesn't exist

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

    /** Writes a list of lines into a file. "try-with-resources" closes the file automatically. */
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

    // =====================================================================
    //  LOAD
    // =====================================================================

    /** Returns false if there are no saved files yet (first time running the app). */
    public static boolean loadAll(FinanceManager manager) {
        if (!new File(TRANSACTIONS_FILE).exists()) {
            return false;
        }

        for (String line : readLines(TRANSACTIONS_FILE)) {
            try {
                String[] p = line.split(",", -1);   // p = parts
                double amount = Double.parseDouble(p[1]);
                LocalDate date = LocalDate.parse(p[3]);
                if (p[0].equals("INCOME")) {
                    manager.addTransaction(new Income(amount, p[2], date, p[4]));
                } else {
                    manager.addTransaction(new Expense(amount, p[2], date, p[4]));
                }
            } catch (NumberFormatException | DateTimeParseException
                     | ArrayIndexOutOfBoundsException | InvalidAmountException e) {
                // MULTI-CATCH: one bad line should not crash the whole app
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

    /** Reads every non-empty line of a file. If the file is missing, returns an empty list. */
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
            // file not created yet - that's fine, just return the empty list
        } catch (IOException e) {
            System.out.println("Could not read " + fileName + ": " + e.getMessage());
        }
        return lines;
    }
}
