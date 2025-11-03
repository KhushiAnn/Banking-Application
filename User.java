public class User {
    private int id;
    private String username;
    private String role;
    private double balance;

    public User(int id, String username, String role, double balance) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.balance = balance;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public double getBalance() { return balance; }

    public void setBalance(double balance) {
        this.balance = balance;
    }
}
