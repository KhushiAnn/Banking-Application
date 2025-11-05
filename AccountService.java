public interface AccountService {
    void deposit(int accNo, double amount);
    void withdraw(int accNo, double amount);
    void transfer(int fromAcc, int toAcc, double amount);
    void showBalance(int accNo);
    void calculateInterest(int accNo);
    int createAccount(int userId, String type, double initialDeposit, Double interestRate, Double overdraftLimit);
    void viewAllAccounts(); // admin utility
}
