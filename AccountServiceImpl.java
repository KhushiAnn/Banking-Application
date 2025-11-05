import java.sql.*;
import java.util.*;

public class AccountServiceImpl implements AccountService {
    // Collections for caching & runtime features
    private Map<Integer, Double> accountCache = new HashMap<>(); // accNo -> balance
    private List<Transaction> transactionList = new ArrayList<>();
    private Queue<Transaction> transactionQueue = new LinkedList<>();
    private Set<Integer> activeAccounts = new HashSet<>();

    // CREATE ACCOUNT: returns generated acc_no or -1 on error
    @Override
    public int createAccount(int userId, String type, double initialDeposit, Double interestRate, Double overdraftLimit) {
        String sql = "INSERT INTO accounts (user_id, acc_type, balance, interest_rate, overdraft_limit) VALUES (?, ?, ?, ?, ?) RETURNING acc_no";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, type);
            ps.setDouble(3, initialDeposit);
            if (interestRate != null) ps.setDouble(4, interestRate); else ps.setNull(4, Types.DOUBLE);
            if (overdraftLimit != null) ps.setDouble(5, overdraftLimit); else ps.setNull(5, Types.DOUBLE);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int accNo = rs.getInt("acc_no");
                accountCache.put(accNo, initialDeposit);
                activeAccounts.add(accNo);
                System.out.println("✅ Account created with number: " + accNo);
                if (initialDeposit > 0) {
                    Transaction tx = new Transaction(transactionList.size() + 1, accNo, "Initial Deposit", initialDeposit);
                    transactionList.add(tx);
                    transactionQueue.add(tx);
                }
                return accNo;
            }
        } catch (Exception e) {
            System.out.println("Error creating account: " + e.getMessage());
        }
        return -1;
    }

    @Override
    public void deposit(int accNo, double amount) {
        if (amount <= 0) { System.out.println("Deposit must be positive."); return; }
        String sql = "UPDATE accounts SET balance = balance + ? WHERE acc_no = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, amount);
            ps.setInt(2, accNo);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                accountCache.put(accNo, accountCache.getOrDefault(accNo, 0.0) + amount);
                Transaction tx = new Transaction(transactionList.size() + 1, accNo, "Deposit", amount);
                transactionList.add(tx);
                transactionQueue.add(tx);
                activeAccounts.add(accNo);
                System.out.println("✅ Deposited $" + amount + " to account " + accNo);
            } else {
                System.out.println("Account not found.");
            }
        } catch (Exception e) {
            System.out.println("Error during deposit: " + e.getMessage());
        }
    }

    @Override
    public void withdraw(int accNo, double amount) {
        if (amount <= 0) { System.out.println("Withdrawal must be positive."); return; }
        try (Connection conn = DBConnection.getConnection()) {
            // fetch balance & overdraft
            PreparedStatement ps = conn.prepareStatement("SELECT balance, overdraft_limit FROM accounts WHERE acc_no = ?");
            ps.setInt(1, accNo);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) { System.out.println("Account not found."); return; }
            double balance = rs.getDouble("balance");
            double overdraft = rs.getObject("overdraft_limit") == null ? 0.0 : rs.getDouble("overdraft_limit");

            if (amount <= balance + overdraft) {
                PreparedStatement upd = conn.prepareStatement("UPDATE accounts SET balance = balance - ? WHERE acc_no = ?");
                upd.setDouble(1, amount);
                upd.setInt(2, accNo);
                upd.executeUpdate();

                accountCache.put(accNo, accountCache.getOrDefault(accNo, balance) - amount);
                Transaction tx = new Transaction(transactionList.size() + 1, accNo, "Withdraw", amount);
                transactionList.add(tx);
                transactionQueue.add(tx);
                System.out.println("✅ Withdrawn $" + amount + " from account " + accNo);
            } else {
                System.out.println("❌ Insufficient funds / overdraft exceeded.");
            }
        } catch (Exception e) {
            System.out.println("Error during withdrawal: " + e.getMessage());
        }
    }

    @Override
    public void transfer(int fromAcc, int toAcc, double amount) {
        if (amount <= 0) { System.out.println("Transfer amount must be positive."); return; }
        // Simple transaction: withdraw then deposit (no DB transaction handling here - you can extend to use conn.setAutoCommit(false))
        withdraw(fromAcc, amount);
        deposit(toAcc, amount);
        Transaction tx = new Transaction(transactionList.size() + 1, fromAcc, "Transfer", amount);
        transactionList.add(tx);
        transactionQueue.add(tx);
        System.out.println("✅ Transfer of $" + amount + " from " + fromAcc + " to " + toAcc + " attempted.");
    }

    @Override
    public void showBalance(int accNo) {
        String sql = "SELECT balance FROM accounts WHERE acc_no = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accNo);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                double bal = rs.getDouble("balance");
                System.out.printf("💰 Balance for %d: $%.2f%n", accNo, bal);
            } else {
                System.out.println("Account not found.");
            }
        } catch (Exception e) {
            System.out.println("Error fetching balance: " + e.getMessage());
        }
    }

    @Override
    public void calculateInterest(int accNo) {
        // Simple implementation: read interest_rate if present and apply
        String sql = "SELECT interest_rate, balance FROM accounts WHERE acc_no = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accNo);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Double rate = rs.getObject("interest_rate") == null ? null : rs.getDouble("interest_rate");
                double balance = rs.getDouble("balance");
                if (rate == null) {
                    System.out.println("No interest configured for this account.");
                    return;
                }
                double interest = balance * rate / 100.0;
                PreparedStatement upd = conn.prepareStatement("UPDATE accounts SET balance = balance + ? WHERE acc_no = ?");
                upd.setDouble(1, interest);
                upd.setInt(2, accNo);
                upd.executeUpdate();
                Transaction tx = new Transaction(transactionList.size() + 1, accNo, "Interest", interest);
                transactionList.add(tx);
                transactionQueue.add(tx);
                System.out.printf("✅ Interest $%.2f applied to account %d%n", interest, accNo);
            } else {
                System.out.println("Account not found.");
            }
        } catch (Exception e) {
            System.out.println("Error calculating interest: " + e.getMessage());
        }
    }

    // Admin utilities
    @Override
    public void viewAllAccounts() {
        String sql = "SELECT acc_no, user_id, acc_type, balance FROM accounts";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("\n=== All Accounts ===");
            while (rs.next()) {
                System.out.printf("Account#: %d | UserID: %d | Type: %s | Balance: %.2f%n",
                        rs.getInt("acc_no"), rs.getInt("user_id"), rs.getString("acc_type"), rs.getDouble("balance"));
            }
        } catch (Exception e) {
            System.out.println("Error listing accounts: " + e.getMessage());
        }
    }

    // Collections-backed reports
    public void showAllTransactions() {
        System.out.println("\n📜 All transactions (most recent first):");
        transactionList.stream()
                .sorted(Comparator.comparing(Transaction::getCreatedAt).reversed())
                .forEach(System.out::println);
    }

    public void showRecentTransactions() {
        System.out.println("\n🕒 Recent transactions (queue):");
        transactionQueue.stream().limit(5).forEach(System.out::println);
    }

    public void showActiveAccounts() {
        System.out.println("\n🏦 Active Accounts in session: " + activeAccounts);
    }
}
