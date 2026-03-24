import java.util.ArrayList;
import java.util.List;

// Represents a bank account — the core of our application
public class Account {

    // The limit above which a transaction is auto-flagged as suspicious
    private static final double FRAUD_LIMIT = 50000.0;

    private String accountNumber;
    private String holderName;
    private double balance;
    private List<Transaction> transactions; // full history

    public Account(String accountNumber, String holderName, double initialDeposit) {
        this.accountNumber = accountNumber;
        this.holderName = holderName;
        this.balance = 0;
        this.transactions = new ArrayList<>();

        // Record the opening deposit
        if (initialDeposit > 0) {
            deposit(initialDeposit);
        }
    }

    // --- Core banking operations ---

    public boolean deposit(double amount) {
        if (amount <= 0) {
            System.out.println("  ✗ Deposit amount must be positive.");
            return false;
        }

        balance += amount;
        Transaction t = new Transaction(Transaction.Type.DEPOSIT, amount);
        checkForFraud(t);
        transactions.add(t);

        if (t.isFlagged()) {
            System.out.println("  ⚑ WARNING: Large deposit flagged for review.");
        }
        return true;
    }

    public boolean withdraw(double amount) {
        if (amount <= 0) {
            System.out.println("  ✗ Withdrawal amount must be positive.");
            return false;
        }
        if (amount > balance) {
            System.out.println("  ✗ Insufficient funds. Available: ₹" + String.format("%.2f", balance));
            return false;
        }

        balance -= amount;
        Transaction t = new Transaction(Transaction.Type.WITHDRAWAL, amount);
        checkForFraud(t);
        transactions.add(t);

        if (t.isFlagged()) {
            System.out.println("  ⚑ WARNING: Large withdrawal flagged for review.");
        }
        return true;
    }

    // --- Fraud Detection ---
    // Simple rule-based check: flag any transaction above FRAUD_LIMIT
    // In a real bank, this would involve ML models and many more rules
    private void checkForFraud(Transaction t) {
        if (t.getAmount() > FRAUD_LIMIT) {
            t.flagAsSuspicious();
        }
    }

    // --- Statement & Info ---

    public void printMiniStatement() {
        System.out.println("\n  ── Mini Statement (Last 5 Transactions) ──");
        if (transactions.isEmpty()) {
            System.out.println("  No transactions yet.");
            return;
        }

        // Show only last 5
        int start = Math.max(0, transactions.size() - 5);
        for (int i = start; i < transactions.size(); i++) {
            System.out.println("  " + transactions.get(i));
        }
        System.out.println("  Current Balance: ₹" + String.format("%.2f", balance));
        System.out.println("  ──────────────────────────────────────────");
    }

    public void printFullStatement() {
        System.out.println("\n  ── Full Statement ──");
        if (transactions.isEmpty()) {
            System.out.println("  No transactions yet.");
            return;
        }
        for (Transaction t : transactions) {
            System.out.println("  " + t);
        }
        System.out.println("  Current Balance: ₹" + String.format("%.2f", balance));
        System.out.println("  ───────────────────");
    }

    public void printDetails() {
        System.out.println("  Account No : " + accountNumber);
        System.out.println("  Holder     : " + holderName);
        System.out.println("  Balance    : ₹" + String.format("%.2f", balance));
        System.out.println("  Txn Count  : " + transactions.size());
    }

    // --- Getters ---

    public String getAccountNumber() { return accountNumber; }
    public String getHolderName()    { return holderName; }
    public double getBalance()       { return balance; }
}
