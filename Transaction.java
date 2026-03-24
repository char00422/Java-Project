import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Represents a single bank transaction (deposit or withdrawal)
public class Transaction {

    public enum Type {
        DEPOSIT, WITHDRAWAL
    }

    private Type type;
    private double amount;
    private String timestamp;
    private boolean flagged;

    // Used when creating a NEW transaction right now
    public Transaction(Type type, double amount) {
        this.type = type;
        this.amount = amount;
        this.flagged = false;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        this.timestamp = LocalDateTime.now().format(formatter);
    }

    // Used when LOADING a transaction from the CSV file (timestamp already known)
    public Transaction(Type type, double amount, String timestamp, boolean flagged) {
        this.type = type;
        this.amount = amount;
        this.timestamp = timestamp;
        this.flagged = flagged;
    }

    public void flagAsSuspicious() {
        this.flagged = true;
    }

    // Converts this transaction to a CSV line for saving to file
    // Format: TYPE,AMOUNT,TIMESTAMP,FLAGGED
    public String toCsvLine() {
        return type + "," + amount + "," + timestamp + "," + flagged;
    }

    // Reads a CSV line and builds a Transaction object from it
    public static Transaction fromCsvLine(String csvLine) {
        String[] parts = csvLine.split(",");
        Type type = Type.valueOf(parts[0]);
        double amount = Double.parseDouble(parts[1]);
        String timestamp = parts[2];
        boolean flagged = Boolean.parseBoolean(parts[3]);
        return new Transaction(type, amount, timestamp, flagged);
    }

    public boolean isFlagged() { return flagged; }
    public Type getType()      { return type; }
    public double getAmount()  { return amount; }

    @Override
    public String toString() {
        String flag = flagged ? " [FLAGGED]" : "";
        String direction = (type == Type.DEPOSIT) ? "+" : "-";
        return String.format("[%s]  %-10s  %sRs. %.2f%s", timestamp, type, direction, amount, flag);
    }
}
