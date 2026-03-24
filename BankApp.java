import java.util.Scanner;

// Entry point — handles the console menu and user interaction
public class BankApp {

    private static Bank bank = new Bank("DemoBank");
    private static Scanner scanner = new Scanner(System.in);
    private static Account currentAccount = null; // the logged-in account

    public static void main(String[] args) {
        printWelcome();

        boolean running = true;
        while (running) {
            if (currentAccount == null) {
                // Not logged in — show main menu
                printMainMenu();
                int choice = readInt();
                switch (choice) {
                    case 1 -> openAccount();
                    case 2 -> login();
                    case 3 -> { running = false; System.out.println("\n  Goodbye! Thank you for banking with " + bank.getBankName() + ".\n"); }
                    default -> System.out.println("  Invalid option. Please try again.");
                }
            } else {
                // Logged in — show account menu
                printAccountMenu();
                int choice = readInt();
                switch (choice) {
                    case 1 -> doDeposit();
                    case 2 -> doWithdrawal();
                    case 3 -> doCheckBalance();
                    case 4 -> currentAccount.printMiniStatement();
                    case 5 -> currentAccount.printFullStatement();
                    case 6 -> currentAccount.printDetails();
                    case 7 -> { currentAccount = null; System.out.println("\n  Logged out successfully."); }
                    default -> System.out.println("  Invalid option.");
                }
            }
        }

        scanner.close();
    }

    // --- Account Operations ---

    private static void openAccount() {
        System.out.println("\n  ── Open New Account ──");
        System.out.print("  Enter your full name : ");
        String name = scanner.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("  Name cannot be empty.");
            return;
        }

        System.out.print("  Initial deposit (₹) : ");
        double deposit = readDouble();

        if (deposit < 500) {
            System.out.println("  Minimum initial deposit is ₹500.");
            return;
        }

        Account account = bank.createAccount(name, deposit);
        System.out.println("\n  ✓ Account created successfully!");
        System.out.println("  Your account number : " + account.getAccountNumber());
        System.out.println("  Please save this number to log in later.");
    }

    private static void login() {
        System.out.println("\n  ── Login ──");
        System.out.print("  Enter account number : ");
        String accNo = scanner.nextLine().trim();

        Account found = bank.findAccount(accNo);
        if (found == null) {
            System.out.println("  ✗ Account not found. Please check your account number.");
        } else {
            currentAccount = found;
            System.out.println("  ✓ Welcome back, " + currentAccount.getHolderName() + "!");
        }
    }

    private static void doDeposit() {
        System.out.print("\n  Enter deposit amount (₹) : ");
        double amount = readDouble();
        boolean success = currentAccount.deposit(amount);
        if (success) {
            System.out.println("  ✓ ₹" + String.format("%.2f", amount) + " deposited successfully.");
            System.out.println("  New balance: ₹" + String.format("%.2f", currentAccount.getBalance()));
        }
    }

    private static void doWithdrawal() {
        System.out.print("\n  Enter withdrawal amount (₹) : ");
        double amount = readDouble();
        boolean success = currentAccount.withdraw(amount);
        if (success) {
            System.out.println("  ✓ ₹" + String.format("%.2f", amount) + " withdrawn successfully.");
            System.out.println("  New balance: ₹" + String.format("%.2f", currentAccount.getBalance()));
        }
    }

    private static void doCheckBalance() {
        System.out.println("\n  Current Balance: ₹" + String.format("%.2f", currentAccount.getBalance()));
    }

    // --- Menus ---

    private static void printWelcome() {
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║       Welcome to " + bank.getBankName() + "            ║");
        System.out.println("║   Bank Transaction Simulator v1.0    ║");
        System.out.println("╚══════════════════════════════════════╝\n");
    }

    private static void printMainMenu() {
        System.out.println("\n  ┌─────────────────────────┐");
        System.out.println("  │         MAIN MENU        │");
        System.out.println("  ├─────────────────────────┤");
        System.out.println("  │  1. Open New Account     │");
        System.out.println("  │  2. Login                │");
        System.out.println("  │  3. Exit                 │");
        System.out.println("  └─────────────────────────┘");
        System.out.print("  Choose: ");
    }

    private static void printAccountMenu() {
        System.out.println("\n  ┌─────────────────────────┐");
        System.out.println("  │       ACCOUNT MENU       │");
        System.out.println("  ├─────────────────────────┤");
        System.out.println("  │  1. Deposit              │");
        System.out.println("  │  2. Withdraw             │");
        System.out.println("  │  3. Check Balance        │");
        System.out.println("  │  4. Mini Statement       │");
        System.out.println("  │  5. Full Statement       │");
        System.out.println("  │  6. Account Details      │");
        System.out.println("  │  7. Logout               │");
        System.out.println("  └─────────────────────────┘");
        System.out.print("  Choose: ");
    }

    // --- Input Helpers ---

    private static int readInt() {
        try {
            int val = Integer.parseInt(scanner.nextLine().trim());
            return val;
        } catch (NumberFormatException e) {
            return -1; // invalid, handled by switch default
        }
    }

    private static double readDouble() {
        try {
            return Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("  Invalid amount entered.");
            return -1;
        }
    }
}

