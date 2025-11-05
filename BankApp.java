import java.sql.*;
import java.util.Scanner;

public class BankApp {
    private static Scanner sc = new Scanner(System.in);
    private static AccountServiceImpl service = new AccountServiceImpl();

    public static void main(String[] args) {
        System.out.println("=== Advanced Bank Management System ===");
        while (true) {
            System.out.println("\n1. Login (User)");
            System.out.println("2. Login (Admin)");
            System.out.println("3. Register (User)");
            System.out.println("4. Exit");
            System.out.print("Choice: ");
            int ch = sc.nextInt();

            switch (ch) {
                case 1 -> userFlow();
                case 2 -> adminFlow();
                case 3 -> registerUser();
                case 4 -> { System.out.println("Goodbye!"); return; }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    // USER FLOW
    private static void userFlow() {
        System.out.print("Username: "); String username = sc.next();
        System.out.print("Password: "); String password = sc.next();

        User user = authenticateUser(username, password);
        if (user == null) { System.out.println("Invalid credentials."); return; }

        System.out.println("Welcome, " + user.getUsername());
        boolean logout = false;
        while (!logout) {
            System.out.println("\n1. Create Account (Savings/Current)");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Transfer");
            System.out.println("5. Show Balance");
            System.out.println("6. Calculate Interest");
            System.out.println("7. Show Recent Transactions");
            System.out.println("8. Logout");
            System.out.print("Choice: ");
            int c = sc.nextInt();
            switch (c) {
                case 1 -> createAccountForUser(user);
                case 2 -> {
                    int acc = InputUtil.nextInt("Account#: ");
                    double amt = InputUtil.nextDouble("Amount: ");
                    service.deposit(acc, amt);
                }
                case 3 -> {
                    int acc = InputUtil.nextInt("Account#: ");
                    double amt = InputUtil.nextDouble("Amount: ");
                    service.withdraw(acc, amt);
                }
                case 4 -> {
                    int from = InputUtil.nextInt("From acc#: ");
                    int to = InputUtil.nextInt("To acc#: ");
                    double amt = InputUtil.nextDouble("Amount: ");
                    service.transfer(from, to, amt);
                }
                case 5 -> {
                    int acc = InputUtil.nextInt("Account#: ");
                    service.showBalance(acc);
                }
                case 6 -> {
                    int acc = InputUtil.nextInt("Account#: ");
                    service.calculateInterest(acc);
                }
                case 7 -> service.showRecentTransactions();
                case 8 -> logout = true;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    // ADMIN FLOW
    private static void adminFlow() {
        System.out.print("Admin username: "); String username = sc.next();
        System.out.print("Password: "); String password = sc.next();

        Admin admin = authenticateAdmin(username, password);
        if (admin == null) { System.out.println("Invalid admin credentials."); return; }

        System.out.println("Welcome admin: " + admin.getUsername());
        boolean logout = false;
        while (!logout) {
            System.out.println("\n1. View All Accounts");
            System.out.println("2. Create User");
            System.out.println("3. Delete User");
            System.out.println("4. View All Transactions");
            System.out.println("5. Show Active Accounts");
            System.out.println("6. Logout");
            System.out.print("Choice: ");
            int c = sc.nextInt();
            switch (c) {
                case 1 -> service.viewAllAccounts();
                case 2 -> registerUser();
                case 3 -> deleteUser();
                case 4 -> service.showAllTransactions();
                case 5 -> service.showActiveAccounts();
                case 6 -> logout = true;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    // REGISTER USER
    private static void registerUser() {
        System.out.print("New username: "); String username = sc.next();
        System.out.print("New password: "); String password = sc.next();

        String sql = "INSERT INTO users (username, password) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ps.executeUpdate();
            System.out.println("✅ User created.");
        } catch (Exception e) {
            System.out.println("Error creating user: " + e.getMessage());
        }
    }

    private static void deleteUser() {
        System.out.print("Username to delete: "); String username = sc.next();
        String sql = "DELETE FROM users WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "✅ User deleted." : "No such user.");
        } catch (Exception e) {
            System.out.println("Error deleting user: " + e.getMessage());
        }
    }

    private static void createAccountForUser(User user) {
        System.out.print("Account type (SAVINGS/CURRENT): "); String type = sc.next().trim();
        System.out.print("Initial deposit: "); double init = sc.nextDouble();
        if (type.equalsIgnoreCase("SAVINGS")) {
            System.out.print("Interest rate (percent): "); double rate = sc.nextDouble();
            int accNo = service.createAccount(user.getId(), "Savings", init, rate, null);
            System.out.println("Created Savings account: " + accNo);
        } else if (type.equalsIgnoreCase("CURRENT")) {
            System.out.print("Overdraft limit: "); double od = sc.nextDouble();
            int accNo = service.createAccount(user.getId(), "Current", init, null, od);
            System.out.println("Created Current account: " + accNo);
        } else {
            System.out.println("Invalid type.");
        }
    }

    // Authentication helpers
    private static User authenticateUser(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new User(rs.getInt("id"), rs.getString("username"), rs.getString("password"));
            }
        } catch (Exception e) {
            System.out.println("Login error: " + e.getMessage());
        }
        return null;
    }

    private static Admin authenticateAdmin(String username, String password) {
        String sql = "SELECT * FROM admin WHERE username = ? AND password = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Admin(rs.getInt("id"), rs.getString("username"), rs.getString("password"));
            }
        } catch (Exception e) {
            System.out.println("Admin login error: " + e.getMessage());
        }
        return null;
    }
}
