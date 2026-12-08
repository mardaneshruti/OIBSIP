# ATM Machine Simulation (Java)

A simple console-based ATM simulation written in Java. The user logs in with a User ID and PIN, then can check transaction history, withdraw, deposit, and transfer money between accounts.

## Features

- Login with User ID and PIN (access denied after 3 wrong attempts)
- Main menu with 5 options
- Balance check before withdraw and transfer ("Insufficient Funds" is shown if balance is low)
- Transfer money to another account (both accounts are updated)
- All transactions are stored in an `ArrayList` and shown in Transaction History
- Basic input checking (no letters in amount, no zero or negative amounts)

## Tech Stack

- Language: Java
- Type: Console application
- Concepts used: Classes and Objects, Encapsulation, ArrayList, Scanner, Loops, Exception Handling

## Project Structure

The whole program is in one file, `main.java`, which has 5 classes:

| Class | Purpose |
|---|---|
| `main` | Entry point. Creates the bank and sample accounts, then starts the ATM |
| `ATM` | Handles login, menu, and user input/output |
| `Bank` | Stores all accounts, finds an account, and checks login |
| `Account` | Stores ID, PIN, name, balance and the list of transactions |
| `Transaction` | Stores one transaction (type, amount, balance after, details, time) |

## How to Run

1. Make sure Java (JDK) is installed. Check with:
   ```
   java -version
   ```
2. Open a terminal in the folder that has `main.java`.
3. Compile:
   ```
   javac main.java
   ```
4. Run:
   ```
   java main
   ```

## Sample Accounts (for testing)

| User ID | PIN | Name | Starting Balance |
|---|---|---|---|
| 1001 | 1234 | Rohini | Rs. 5000 |
| 1002 | 4321 | Harsh | Rs. 3000 |
| 1003 | 1111 | Aarya | Rs. 10000 |

## Menu Options

| Option | Description |
|---|---|
| 1. Transaction History | Shows all transactions done in the current session |
| 2. Withdraw | Takes an amount, checks balance, reduces balance, logs it |
| 3. Deposit | Takes an amount, adds to balance, logs it |
| 4. Transfer | Takes recipient ID and amount, checks balance, updates both accounts, logs it |
| 5. Quit | Shows a goodbye message and exits |

## Sample Output

```
===== Welcome to Simple Bank ATM =====
Enter User ID: 1001
Enter PIN: 1234
Login successful. Hello, Rohini!

1. Transaction History
2. Withdraw
3. Deposit
4. Transfer
5. Quit
Choose an option: 2
Enter amount: 1000
Please collect your cash. New balance: Rs.4000.0
```

## Limitations

- Data is not saved. Balances and history reset every time the program is closed.
- Accounts are hard-coded in `main.java`.
- PINs are stored as plain text (fine for a learning project, not for a real bank).

## Possible Improvements

- Save accounts and transactions in a file or database
- Add a "Check Balance" option
- Add a "Change PIN" option
- Add a GUI using Java Swing

## Author

Shruti V. Mardane
B.Sc. Computer Science
