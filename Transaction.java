import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Represents a single bank transaction (deposit or withdrawal)
public class Transaction {

    // What kind of transaction it is
    public enum Type {
        DEPOSIT, WITHDRAWAL
    }

    private Type type;
    private double amount;
    private String timestamp;
    private boolean flagged; // true if this looks suspicious

    public Transaction(Type type, double amount) {
        this.type = type;
        this.amount = amount;
        this.flagged = false;

        // Record the exact time this transaction happened
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        this.timestamp = LocalDateTime.now().format(formatter);
    }

    public void flagAsSuspicious() {
        this.flagged = true;
    }

    public boolean isFlagged() {
        return flagged;
    }

    public Type getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    // How this transaction looks when printed
    @Override
    public String toString() {
        String flag = flagged ? " ⚑ [FLAGGED]" : "";
        String direction = (type == Type.DEPOSIT) ? "+" : "-";
        return String.format("[%s]  %s  %s₹%.2f%s", timestamp, type, direction, amount, flag);
    }
}
