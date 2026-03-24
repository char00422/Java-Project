import java.io.*;
import java.util.ArrayList;
import java.util.List;

// Handles reading and writing data to CSV files
// accounts.csv  — stores one account per line
// transactions.csv — stores all transactions with account number as reference
public class DataStore {

    private static final String ACCOUNTS_FILE    = "accounts.csv";
    private static final String TRANSACTIONS_FILE = "transactions.csv";

    // --- SAVE ---

    // Saves ALL accounts to accounts.csv (overwrites the file each time)
    public static void saveAccounts(List<Account> accounts) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ACCOUNTS_FILE))) {
            for (Account acc : accounts) {
                writer.write(acc.toCsvLine());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("  [ERROR] Could not save accounts: " + e.getMessage());
        }
    }

    // Saves ALL transactions of a specific account to transactions.csv
    // It rewrites only that account's lines, keeping others intact
    public static void saveTransactions(Account account, List<Account> allAccounts) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(TRANSACTIONS_FILE))) {
            // Write transactions for every account (full rewrite)
            for (Account acc : allAccounts) {
                for (Transaction t : acc.getTransactions()) {
                    // Format: ACCOUNT_NUMBER,TYPE,AMOUNT,TIMESTAMP,FLAGGED
                    writer.write(acc.getAccountNumber() + "," + t.toCsvLine());
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            System.out.println("  [ERROR] Could not save transactions: " + e.getMessage());
        }
    }

    // --- LOAD ---

    // Reads accounts.csv and returns a list of Account objects
    public static List<Account> loadAccounts() {
        List<Account> accounts = new ArrayList<>();
        File file = new File(ACCOUNTS_FILE);

        // If no file exists yet, return empty list (first run)
        if (!file.exists()) return accounts;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                // CSV format: ACCOUNT_NUMBER,HOLDER_NAME,PIN,BALANCE
                String accNo   = parts[0];
                String name    = parts[1];
                String pin     = parts[2];
                double balance = Double.parseDouble(parts[3]);

                // Load this account's transactions from transactions.csv
                List<Transaction> txns = loadTransactionsFor(accNo);
                accounts.add(new Account(accNo, name, pin, balance, txns));
            }
        } catch (IOException e) {
            System.out.println("  [ERROR] Could not load accounts: " + e.getMessage());
        }

        return accounts;
    }

    // Reads transactions.csv and returns only those matching the given account number
    private static List<Transaction> loadTransactionsFor(String accountNumber) {
        List<Transaction> transactions = new ArrayList<>();
        File file = new File(TRANSACTIONS_FILE);
        if (!file.exists()) return transactions;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                // Format: ACCOUNT_NUMBER,TYPE,AMOUNT,TIMESTAMP,FLAGGED
                String[] parts = line.split(",");
                if (parts[0].equals(accountNumber)) {
                    // Strip the account number prefix and parse the transaction
                    String txnLine = parts[1] + "," + parts[2] + "," + parts[3] + "," + parts[4];
                    transactions.add(Transaction.fromCsvLine(txnLine));
                }
            }
        } catch (IOException e) {
            System.out.println("  [ERROR] Could not load transactions: " + e.getMessage());
        }

        return transactions;
    }
}
