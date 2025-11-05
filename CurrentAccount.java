public class CurrentAccount extends Account {
    private double overdraftLimit;

    public CurrentAccount(int accNo, int userId, double balance, double overdraftLimit) {
        super(accNo, userId, balance, "Current");
        this.overdraftLimit = overdraftLimit;
    }

    @Override
    public void calculateInterest() {
        // Usually current accounts don't get interest; show info
        System.out.println("Current account: no interest applied.");
    }

    @Override
    public boolean withdraw(double amount) {
        if (amount <= getBalance() + overdraftLimit) {
            setBalance(getBalance() - amount);
            return true;
        } else {
            System.out.println("Overdraft limit exceeded.");
            return false;
        }
    }
}
