import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

// Manages all accounts in memory and coordinates saving/loading with DataStore
public class Bank {

    private String bankName;
    private Map<String, Account> accounts; // key: account number
    private Random random;

    public Bank(String bankName) {
        this.bankName = bankName;
        this.random = new Random();
        this.accounts = new HashMap<>();

        // Load existing accounts from CSV on startup
        List<Account> loaded = DataStore.loadAccounts();
        for (Account acc : loaded) {
            accounts.put(acc.getAccountNumber(), acc);
        }

        System.out.println("  [INFO] Loaded " + accounts.size() + " existing account(s) from storage.");
    }

    // Creates a new account, saves it, and returns it
    public Account createAccount(String holderName, String pin, double initialDeposit) {
        String accNumber = generateAccountNumber();
        Account account = new Account(accNumber, holderName, pin, initialDeposit);
        accounts.put(accNumber, account);
        saveAll(); // persist immediately
        return account;
    }

    // Finds an account by number, or returns null
    public Account findAccount(String accountNumber) {
        return accounts.get(accountNumber);
    }

    // Call this after every deposit/withdrawal to persist changes
    public void saveAll() {
        List<Account> allAccounts = new ArrayList<>(accounts.values());
        DataStore.saveAccounts(allAccounts);
        DataStore.saveTransactions(null, allAccounts);
    }

    // Generates a unique 8-digit account number
    private String generateAccountNumber() {
        String accNo;
        do {
            accNo = String.format("%08d", random.nextInt(100000000));
        } while (accounts.containsKey(accNo));
        return accNo;
    }

    public String getBankName()  { return bankName; }
    public int getTotalAccounts() { return accounts.size(); }
}
