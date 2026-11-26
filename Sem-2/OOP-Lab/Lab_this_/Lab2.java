class BankAccount {
    String accountHolder;
    double balance;

    BankAccount() {
        this("Unknown", 1000); // constructor chaining
        // here 'this' calles the argument construct and apllies it's logic to assign
        // default values
    }

    BankAccount(String accountHolder, double balance) {
        this.accountHolder = accountHolder;
        this.balance = balance;
    }

    void withdraw(double amount) {
        if (balance >= amount) {
            balance -= amount;
            System.out.println(accountHolder + " withdrew " + amount + ". New Balance: " + balance);
        } else {
            System.out.println(accountHolder + " has insufficient balance.");
        }
    }
}

public class Lab2 {
    public static void main(String[] args) {
        BankAccount acc1 = new BankAccount();
        BankAccount acc2 = new BankAccount("Hina", 5000);

        acc1.withdraw(200);
        acc2.withdraw(6000);

    }
}