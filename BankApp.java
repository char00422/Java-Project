import java.util.Scanner;

// Entry point — handles the console menu and user interaction
public class BankApp {

    private static Bank bank;
    private static Scanner scanner = new Scanner(System.in);
    private static Account currentAccount = null;

    public static void main(String[] args) {
        printWelcome();
        bank = new Bank("DemoBank");

        boolean running = true;
        while (running) {
            if (currentAccount == null) {
                printMainMenu();
                int choice = readInt();
                switch (choice) {
                    case 1 -> openAccount();
                    case 2 -> login();
                    case 3 -> {
                        running = false;
                        System.out.println("\n  Goodbye! Thank you for banking with " + bank.getBankName() + ".\n");
                    }
                    default -> System.out.println("  Invalid option. Please try again.");
                }
            } else {
                printAccountMenu();
                int choice = readInt();
                switch (choice) {
                    case 1 -> doDeposit();
                    case 2 -> doWithdrawal();
                    case 3 -> doCheckBalance();
                    case 4 -> currentAccount.printMiniStatement();
                    case 5 -> currentAccount.printFullStatement();
                    case 6 -> currentAccount.printDetails();
                    case 7 -> {
                        currentAccount = null;
                        System.out.println("\n  Logged out successfully.");
                    }
                    default -> System.out.println("  Invalid option.");
                }
            }
        }

        scanner.close();
    }

    // --- Account Operations ---

    private static void openAccount() {
        System.out.println("\n  == Open New Account ==");

        System.out.print("  Enter your full name  : ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("  [ERROR] Name cannot be empty.");
            return;
        }

        // PIN setup
        System.out.print("  Set a 4-digit PIN     : ");
        String pin = scanner.nextLine().trim();
        if (!pin.matches("\\d{4}")) {
            System.out.println("  [ERROR] PIN must be exactly 4 digits.");
            return;
        }

        System.out.print("  Initial deposit (Rs.) : ");
        double deposit = readDouble();
        if (deposit < 500) {
            System.out.println("  [ERROR] Minimum initial deposit is Rs. 500.");
            return;
        }

        Account account = bank.createAccount(name, pin, deposit);
        System.out.println("\n  [OK] Account created successfully!");
        System.out.println("  Your account number   : " + account.getAccountNumber());
        System.out.println("  Please note it down to log in.");
    }

    private static void login() {
        System.out.println("\n  == Login ==");

        System.out.print("  Enter account number : ");
        String accNo = scanner.nextLine().trim();

        Account found = bank.findAccount(accNo);
        if (found == null) {
            System.out.println("  [ERROR] Account not found.");
            return;
        }

        // PIN verification — 3 attempts
        int attempts = 0;
        while (attempts < 3) {
            System.out.print("  Enter PIN            : ");
            String pin = scanner.nextLine().trim();
            if (found.checkPin(pin)) {
                currentAccount = found;
                System.out.println("  [OK] Welcome back, " + currentAccount.getHolderName() + "!");
                return;
            } else {
                attempts++;
                int remaining = 3 - attempts;
                if (remaining > 0) {
                    System.out.println("  [ERROR] Wrong PIN. " + remaining + " attempt(s) left.");
                } else {
                    System.out.println("  [ERROR] Too many failed attempts. Please try again later.");
                }
            }
        }
    }

    private static void doDeposit() {
        System.out.print("\n  Enter deposit amount (Rs.) : ");
        double amount = readDouble();
        boolean success = currentAccount.deposit(amount);
        if (success) {
            bank.saveAll(); // persist to CSV
            System.out.println("  [OK] Rs. " + String.format("%.2f", amount) + " deposited.");
            System.out.println("  New balance: Rs. " + String.format("%.2f", currentAccount.getBalance()));
        }
    }

    private static void doWithdrawal() {
        System.out.print("\n  Enter withdrawal amount (Rs.) : ");
        double amount = readDouble();
        boolean success = currentAccount.withdraw(amount);
        if (success) {
            bank.saveAll(); // persist to CSV
            System.out.println("  [OK] Rs. " + String.format("%.2f", amount) + " withdrawn.");
            System.out.println("  New balance: Rs. " + String.format("%.2f", currentAccount.getBalance()));
        }
    }

    private static void doCheckBalance() {
        System.out.println("\n  Current Balance: Rs. " + String.format("%.2f", currentAccount.getBalance()));
    }

    // --- Menus ---

    private static void printWelcome() {
        System.out.println("\n========================================");
        System.out.println("        Bank Transaction Simulator");
        System.out.println("              DemoBank v2.0");
        System.out.println("========================================");
    }

    private static void printMainMenu() {
        System.out.println("\n  ---- MAIN MENU ----");
        System.out.println("  1. Open New Account");
        System.out.println("  2. Login");
        System.out.println("  3. Exit");
        System.out.println("  -------------------");
        System.out.print("  Choose: ");
    }

    private static void printAccountMenu() {
        System.out.println("\n  ---- ACCOUNT MENU ---- [" + currentAccount.getHolderName() + "]");
        System.out.println("  1. Deposit");
        System.out.println("  2. Withdraw");
        System.out.println("  3. Check Balance");
        System.out.println("  4. Mini Statement (last 5)");
        System.out.println("  5. Full Statement");
        System.out.println("  6. Account Details");
        System.out.println("  7. Logout");
        System.out.println("  ----------------------");
        System.out.print("  Choose: ");
    }

    // --- Input Helpers ---

    private static int readInt() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static double readDouble() {
        try {
            return Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("  [ERROR] Invalid amount.");
            return -1;
        }
    }
}
