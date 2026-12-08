import java.util.ArrayList;
import java.util.Date;
import java.util.Scanner;

// Transaction class
// This class represents a single transaction, storing its type, amount, resulting balance, details
class Transaction {
    private String type;
    private double amount;
    private double balanceAfter;
    private String details;
    private Date time;

    public Transaction(String type, double amount, double balanceAfter, String details) {
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.details = details;
        this.time = new Date();
    }

    public String toString() {
        return time + " | " + type + " | Rs." + amount + " | Balance: Rs." + balanceAfter + " | " + details;
    }
}

// Account class
// This class manages an account's details and balance.
// It also handles deposits, withdrawals, and transaction history.

class Account {
    private String accountId;
    private String pin;
    private String holderName;
    private double balance;
    private ArrayList<Transaction> history = new ArrayList<>();

    public Account(String accountId, String pin, String holderName, double balance) {
        this.accountId = accountId;
        this.pin = pin;
        this.holderName = holderName;
        this.balance = balance;
    }

    public String getAccountId() { return accountId; }
    public String getHolderName() { return holderName; }
    public double getBalance() { return balance; }

    public boolean checkPin(String enteredPin) {
        return pin.equals(enteredPin);
    }

    public boolean hasEnough(double amount) {
        return balance >= amount;
    }

    public void deposit(double amount, String details) {
        balance = balance + amount;
        history.add(new Transaction("DEPOSIT", amount, balance, details));
    }

    public void withdraw(double amount, String details) {
        balance = balance - amount;
        history.add(new Transaction("WITHDRAW", amount, balance, details));
    }

// Used for transfers so the type can be shown properly
    public void addTransfer(String type, double amount, String details) {
        if (type.equals("TRANSFER OUT")) {
            balance = balance - amount;
        } else {
            balance = balance + amount;
        }
        history.add(new Transaction(type, amount, balance, details));
    }

    public ArrayList<Transaction> getHistory() {
        return history;
    }
}

// Bank class
// It allows us to add accounts, find accounts, and verify login details.
class Bank {
    private String bankName;
    private ArrayList<Account> accounts = new ArrayList<>();

    public Bank(String bankName) {
        this.bankName = bankName;
    }

    public String getBankName() { return bankName; }

    public void addAccount(Account acc) {
        accounts.add(acc);
    }

    public Account findAccount(String id) {
        for (Account a : accounts) {
            if (a.getAccountId().equals(id)) {
                return a;
            }
        }
        return null;
    }

// Returns the account if id and pin are right, otherwise null
    public Account login(String id, String pin) {
        Account acc = findAccount(id);
        if (acc != null && acc.checkPin(pin)) {
            return acc;
        }
        return null;
    }
}

// ATM class
// It manages login, displays the menu, and performs deposits, withdrawals, transfers, and transaction history. 
class ATM {
    private Bank bank;
    private Scanner sc = new Scanner(System.in);

    public ATM(Bank bank) {
        this.bank = bank;
    }

    public void start() {
        System.out.println("===== Welcome to " + bank.getBankName() + " ATM =====");
        Account user = null;
        int attempts = 0;

        while (attempts < 3 && user == null) {
            System.out.print("Enter User ID: ");
            String id = sc.nextLine().trim();
            System.out.print("Enter PIN: ");
            String pin = sc.nextLine().trim();

            user = bank.login(id, pin);
            if (user == null) {
                attempts++;
                System.out.println("Wrong User ID or PIN. Attempts left: " + (3 - attempts));
            }
        }

        if (user == null) {
            System.out.println("Too many wrong attempts. Access denied.");
            return;
        }

        System.out.println("Login successful. Hello, " + user.getHolderName() + "!");
        showMenu(user);
    }

    private void showMenu(Account user) {
        int choice = 0;
        while (choice != 5) {
            System.out.println();
            System.out.println("1. Transaction History");
            System.out.println("2. Withdraw");
            System.out.println("3. Deposit");
            System.out.println("4. Transfer");
            System.out.println("5. Quit");
            System.out.print("Choose an option: ");

            try {
                choice = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number from 1 to 5.");
                choice = 0;
                continue;
            }

            if (choice == 1) {
                showHistory(user);
            } else if (choice == 2) {
                withdraw(user);
            } else if (choice == 3) {
                deposit(user);
            } else if (choice == 4) {
                transfer(user);
            } else if (choice == 5) {
                System.out.println("Thank you for using our ATM. Goodbye!");
            } else {
                System.out.println("Invalid option, try again.");
            }
        }
    }

    private double readAmount() {
        System.out.print("Enter amount: ");
        try {
            double amt = Double.parseDouble(sc.nextLine().trim());
            if (amt <= 0) {
                System.out.println("Amount must be more than 0.");
                return -1;
            }
            return amt;
        } catch (NumberFormatException e) {
            System.out.println("That is not a valid amount.");
            return -1;
        }
    }

    private void showHistory(Account user) {
        ArrayList<Transaction> list = user.getHistory();
        System.out.println("---- Transaction History ----");
        if (list.isEmpty()) {
            System.out.println("No transactions yet.");
        } else {
            int n = 1;
            for (Transaction t : list) {
                System.out.println(n + ". " + t);
                n++;
            }
        }
        System.out.println("Current balance: Rs." + user.getBalance());
    }

    private void withdraw(Account user) {
        double amt = readAmount();
        if (amt < 0) return;

        if (!user.hasEnough(amt)) {
            System.out.println("Insufficient Funds");
            return;
        }
        user.withdraw(amt, "Cash withdrawal");
        System.out.println("Please collect your cash. New balance: Rs." + user.getBalance());
    }

    private void deposit(Account user) {
        double amt = readAmount();
        if (amt < 0) return;

        user.deposit(amt, "Cash deposit");
        System.out.println("Amount deposited. New balance: Rs." + user.getBalance());
    }

    private void transfer(Account user) {
        System.out.print("Enter recipient account ID: ");
        String id = sc.nextLine().trim();

        Account receiver = bank.findAccount(id);
        if (receiver == null) {
            System.out.println("Recipient account not found.");
            return;
        }
        if (receiver == user) {
            System.out.println("You cannot transfer to your own account.");
            return;
        }

        double amt = readAmount();
        if (amt < 0) return;

        if (!user.hasEnough(amt)) {
            System.out.println("Insufficient Funds");
            return;
        }

        user.addTransfer("TRANSFER OUT", amt, "To account " + receiver.getAccountId());
        receiver.addTransfer("TRANSFER IN", amt, "From account " + user.getAccountId());
        System.out.println("Transfer done. New balance: Rs." + user.getBalance());
    }
}
// main class
// It creates the bank, adds sample accounts, and starts the ATM
public class main {
    public static void main(String[] args) {
        Bank bank = new Bank("national Bank");

        // some sample accounts for testing
        bank.addAccount(new Account("1001", "1234", "Rohini", 5000));
        bank.addAccount(new Account("1002", "4321", "Harsh", 3000));
        bank.addAccount(new Account("1003", "1111", "Aarya", 10000));

        ATM atm = new ATM(bank);
        atm.start();
    
}
}