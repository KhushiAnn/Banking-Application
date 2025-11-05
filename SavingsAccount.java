public class SavingsAccount extends Account {
    private double interestRate; // percent

    public SavingsAccount(int accNo, int userId, double balance, double interestRate) {
        super(accNo, userId, balance, "Savings");
        this.interestRate = interestRate;
    }

    @Override
    public void calculateInterest() {
        double interest = getBalance() * interestRate / 100.0;
        setBalance(getBalance() + interest);
        System.out.printf("Interest %.2f applied to account %d. New balance: %.2f%n",
                interest, getAccNo(), getBalance());
    }

    @Override
    public boolean withdraw(double amount) {
        if (amount <= getBalance()) {
            setBalance(getBalance() - amount);
            return true;
        } else {
            System.out.println("Insufficient funds in savings account.");
            return false;
        }
    }
}
