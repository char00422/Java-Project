import java.util.ArrayList;
import java.util.List;

// Represents a bank account
public class Account {

    private static final double FRAUD_LIMIT = 50000.0;

    private String accountNumber;
    private String holderName;
    private String pin;           // 4-digit PIN for login authentication
    private double balance;
    private List<Transaction> transactions;

    // Constructor for creating a BRAND NEW account
    public Account(String accountNumber, String holderName, String pin, double initialDeposit) {
        this.accountNumber = accountNumber;
        this.holderName = holderName;
        this.pin = pin;
        this.balance = 0;
        this.transactions = new ArrayList<>();

        if (initialDeposit > 0) {
            deposit(initialDeposit);
        }
    }

    // Constructor for LOADING an account from CSV (balance and transactions already known)
    public Account(String accountNumber, String holderName, String pin, double balance, List<Transaction> transactions) {
        this.accountNumber = accountNumber;
        this.holderName = holderName;
        this.pin = pin;
        this.balance = balance;
        this.transactions = transactions;
    }

    // --- Core Banking Operations ---

    public boolean deposit(double amount) {
        if (amount <= 0) {
            System.out.println("  [ERROR] Deposit amount must be positive.");
            return false;
        }
        balance += amount;
        Transaction t = new Transaction(Transaction.Type.DEPOSIT, amount);
        checkForFraud(t);
        transactions.add(t);
        if (t.isFlagged()) {
            System.out.println("  [WARNING] Large deposit flagged for review.");
        }
        return true;
    }

    public boolean withdraw(double amount) {
        if (amount <= 0) {
            System.out.println("  [ERROR] Withdrawal amount must be positive.");
            return false;
        }
        if (amount > balance) {
            System.out.println("  [ERROR] Insufficient funds. Available: Rs. " + String.format("%.2f", balance));
            return false;
        }
        balance -= amount;
        Transaction t = new Transaction(Transaction.Type.WITHDRAWAL, amount);
        checkForFraud(t);
        transactions.add(t);
        if (t.isFlagged()) {
            System.out.println("  [WARNING] Large withdrawal flagged for review.");
        }
        return true;
    }

    // Rule-based fraud detection: flag transactions above FRAUD_LIMIT
    // Real banks use ML models, velocity checks, and geo-location rules
    private void checkForFraud(Transaction t) {
        if (t.getAmount() > FRAUD_LIMIT) {
            t.flagAsSuspicious();
        }
    }

    // --- PIN Authentication ---

    public boolean checkPin(String inputPin) {
        return this.pin.equals(inputPin);
    }

    // --- Statements ---

    public void printMiniStatement() {
        System.out.println("\n  -- Mini Statement (Last 5 Transactions) --");
        if (transactions.isEmpty()) {
            System.out.println("  No transactions yet.");
            return;
        }
        int start = Math.max(0, transactions.size() - 5);
        for (int i = start; i < transactions.size(); i++) {
            System.out.println("  " + transactions.get(i));
        }
        System.out.println("  Balance: Rs. " + String.format("%.2f", balance));
        System.out.println("  ------------------------------------------");
    }

    public void printFullStatement() {
        System.out.println("\n  -- Full Statement --");
        if (transactions.isEmpty()) {
            System.out.println("  No transactions yet.");
            return;
        }
        for (Transaction t : transactions) {
            System.out.println("  " + t);
        }
        System.out.println("  Balance: Rs. " + String.format("%.2f", balance));
        System.out.println("  --------------------");
    }

    public void printDetails() {
        System.out.println("  Account No   : " + accountNumber);
        System.out.println("  Holder Name  : " + holderName);
        System.out.println("  Balance      : Rs. " + String.format("%.2f", balance));
        System.out.println("  Transactions : " + transactions.size());
    }

    // --- CSV Serialization ---
    // Converts this account to a single CSV line for accounts.csv
    // Format: ACCOUNT_NUMBER,HOLDER_NAME,PIN,BALANCE
    public String toCsvLine() {
        return accountNumber + "," + holderName + "," + pin + "," + balance;
    }

    // --- Getters ---

    public String getAccountNumber()      { return accountNumber; }
    public String getHolderName()         { return holderName; }
    public double getBalance()            { return balance; }
    public List<Transaction> getTransactions() { return transactions; }
}
