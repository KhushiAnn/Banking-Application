import java.time.LocalDateTime;

public class Transaction {
    private int id;
    private int accNo;
    private String type;
    private double amount;
    private LocalDateTime createdAt;

    public Transaction(int id, int accNo, String type, double amount) {
        this.id = id;
        this.accNo = accNo;
        this.type = type;
        this.amount = amount;
        this.createdAt = LocalDateTime.now();
    }

    public int getId() { return id; }
    public int getAccNo() { return accNo; }
    public String getType() { return type; }
    public double getAmount() { return amount; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    @Override
    public String toString() {
        return String.format("[%s] %s $%.2f (Account: %d)", createdAt, type, amount, accNo);
    }

}
