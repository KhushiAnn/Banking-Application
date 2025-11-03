import java.sql.*;
import java.util.Scanner;

public class BankApp {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        BankOperations ops = new BankOperations();

        System.out.println("=== Welcome to Java Bank ===");

        while (true) {
            System.out.print("\nEnter username: ");
            String username = sc.next();
            System.out.print("Enter password: ");
            String password = sc.next();

            User user = authenticate(username, password);
            if (user == null) {
                System.out.println(" Invalid username or password!");
                continue;
            }

            if (user.getRole().equals("admin")) {
                ops.adminMenu(user);
            } else {
                ops.userMenu(user);
            }
        }
    }

    private static User authenticate(String username, String password) {
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT * FROM users WHERE username=? AND password=?");
            ps.setString(1, username);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("role"),
                        rs.getDouble("balance"));
            }
        } catch (SQLException e) {
            System.out.println("Login error: " + e.getMessage());
        }
        return null;
    }
}
