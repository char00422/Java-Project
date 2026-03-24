import java.util.HashMap;
import java.util.Map;
import java.util.Random;

// The Bank manages all accounts — acts like a simple in-memory database
public class Bank {

    private String bankName;
    // Key: account number, Value: Account object
    private Map<String, Account> accounts;
    private Random random;

    public Bank(String bankName) {
        this.bankName = bankName;
        this.accounts = new HashMap<>();
        this.random = new Random();
    }

    // Creates a new account and returns it
    public Account createAccount(String holderName, double initialDeposit) {
        String accNumber = generateAccountNumber();
        Account account = new Account(accNumber, holderName, initialDeposit);
        accounts.put(accNumber, account);
        return account;
    }

    // Finds and returns an account, or null if not found
    public Account findAccount(String accountNumber) {
        return accounts.get(accountNumber);
    }

    // Generates a unique 8-digit account number
    private String generateAccountNumber() {
        String accNo;
        do {
            accNo = String.format("%08d", random.nextInt(100000000));
        } while (accounts.containsKey(accNo)); // ensure no duplicates
        return accNo;
    }

    public String getBankName() {
        return bankName;
    }

    public int getTotalAccounts() {
        return accounts.size();
    }
}
