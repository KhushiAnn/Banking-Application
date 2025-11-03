import java.sql.*;
import java.util.Scanner;

public class BankOperations {
    private Scanner sc = new Scanner(System.in);

    // ============= USER FUNCTIONS =============
    public void userMenu(User user) {
        int choice;
        do {
            System.out.println("\n=== Welcome, " + user.getUsername() + " ===");
            System.out.println("1. Check Balance");
            System.out.println("2. Deposit Money");
            System.out.println("3. Withdraw Money");
            System.out.println("4. Logout");
            System.out.print("Enter your choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1 -> checkBalance(user);
                case 2 -> deposit(user);
                case 3 -> withdraw(user);
                case 4 -> System.out.println("Logging out...");
                default -> System.out.println("Invalid choice!");
            }
        } while (choice != 4);
    }

    private void checkBalance(User user) {
        System.out.println("💰 Current Balance: ₹" + user.getBalance());
    }

    private void deposit(User user) {
        System.out.print("Enter amount to deposit: ");
        double amt = sc.nextDouble();
        if (amt <= 0) {
            System.out.println("Amount must be positive!");
            return;
        }
        updateBalance(user, user.getBalance() + amt);
        user.setBalance(user.getBalance() + amt);
        System.out.println("✅ ₹" + amt + " deposited successfully!");
    }

    private void withdraw(User user) {
        System.out.print("Enter amount to withdraw: ");
        double amt = sc.nextDouble();
        if (amt <= 0) {
            System.out.println("Amount must be positive!");
            return;
        }
        if (amt > user.getBalance()) {
            System.out.println("❌ Insufficient funds!");
            return;
        }
        updateBalance(user, user.getBalance() - amt);
        user.setBalance(user.getBalance() - amt);
        System.out.println("✅ ₹" + amt + " withdrawn successfully!");
    }

    private void updateBalance(User user, double newBalance) {
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("UPDATE users SET balance=? WHERE id=?");
            ps.setDouble(1, newBalance);
            ps.setInt(2, user.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error updating balance: " + e.getMessage());
        }
    }

    // ============= ADMIN FUNCTIONS =============
    public void adminMenu(User admin) {
        int choice;
        do {
            System.out.println("\n=== ADMIN DASHBOARD ===");
            System.out.println("1. Create User");
            System.out.println("2. Delete User");
            System.out.println("3. View All Users");
            System.out.println("4. Logout");
            System.out.print("Enter your choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1 -> createUser();
                case 2 -> deleteUser();
                case 3 -> viewAllUsers();
                case 4 -> System.out.println("Logging out...");
                default -> System.out.println("Invalid choice!");
            }
        } while (choice != 4);
    }

    private void createUser() {
        try (Connection conn = DBConnection.getConnection()) {
            System.out.print("Enter username: ");
            String username = sc.next();
            System.out.print("Enter password: ");
            String password = sc.next();
            System.out.print("Enter initial balance: ");
            double balance = sc.nextDouble();

            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO users (username, password, role, balance) VALUES (?, ?, 'user', ?)");
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setDouble(3, balance);
            ps.executeUpdate();

            System.out.println(" User account created successfully!");
        } catch (SQLException e) {
            System.out.println("Error creating user: " + e.getMessage());
        }
    }

    private void deleteUser() {
        try (Connection conn = DBConnection.getConnection()) {
            System.out.print("Enter username to delete: ");
            String username = sc.next();

            PreparedStatement ps = conn.prepareStatement("DELETE FROM users WHERE username=?");
            ps.setString(1, username);
            int rows = ps.executeUpdate();

            if (rows > 0)
                System.out.println(" User deleted successfully!");
            else
                System.out.println(" User not found!");
        } catch (SQLException e) {
            System.out.println("Error deleting user: " + e.getMessage());
        }
    }

    private void viewAllUsers() {
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            ResultSet rs = stmt.executeQuery("SELECT * FROM users WHERE role='user'");
            System.out.println("\n=== ALL USERS ===");
            while (rs.next()) {
                System.out.printf("ID: %d | Username: %s | Balance: ₹%.2f%n",
                        rs.getInt("id"), rs.getString("username"), rs.getDouble("balance"));
            }
        } catch (SQLException e) {
            System.out.println("Error fetching users: " + e.getMessage());
        }
    }
}
