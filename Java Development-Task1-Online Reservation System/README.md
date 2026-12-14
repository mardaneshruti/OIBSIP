# Train Reservation System

A desktop application to log in, book train tickets and cancel them using a PNR number. Built with **Java Swing**, **JDBC** and **MySQL**.

---

## Features

| Feature | Description |
|---|---|
| Login | Username and password check. Invalid credentials show "Access denied". |
| Book Ticket | Passenger name, train number, train name (auto-filled), class, date, source, destination. |
| PNR Generation | A unique 10-digit PNR is generated automatically for every booking. |
| Confirmation | A dialog shows all booking details after a successful booking. |
| Cancel Ticket | Enter a PNR, press **Fetch** to see the booking, then cancel it. |
| Safe Cancellation | An "Are you sure?" dialog appears. The booking is deleted only if you choose **Yes**. |
| Validation | Empty fields, non-numeric train number, wrong date format, past dates, same source and destination. |

---

## Tech Stack

| Part | Technology |
|---|---|
| Language | Java (JDK 8 or higher) |
| GUI | Swing |
| Database | MySQL |
| Connectivity | JDBC with MySQL Connector/J |

---

## Project Structure

```
.
├── ReservationSystem.java          # Complete source code
├── mysql-connector-j-8.x.x.jar     # MySQL JDBC driver (download separately)
├── schema.sql                      # Optional: creates the database and tables
└── README.md
```

---

## Setup

### 1. Requirements

- JDK 8 or higher (`java -version` and `javac -version` should both work)
- MySQL Server installed and running
- MySQL Connector/J jar file

### 2. Create the database

The program creates the tables itself, but the **database must exist first**. In MySQL Workbench or the MySQL command line, run:

```sql
CREATE DATABASE railway;
```

Or run the optional `schema.sql` file, which creates the database, all tables and the sample data:

```
mysql -u root -p < schema.sql
```

### 3. Set your MySQL login

Open `ReservationSystem.java` and edit these lines near the top:

```java
private static final String DB_USER = "root";
private static final String DB_PASSWORD = "your_password";
```

### 4. Compile

```
javac ReservationSystem.java
```

### 5. Run

**Windows**
```
java -cp ".;mysql-connector-j-8.x.x.jar" ReservationSystem
```

**Linux / Mac**
```
java -cp ".:mysql-connector-j-8.x.x.jar" ReservationSystem
```

Replace `8.x.x` with the version of the jar you downloaded.

### 6. Default login

| Username | Password |
|---|---|
| `admin` | `admin123` |

---

## Database Design

Database name: **railway**. The three tables are created automatically on first run if they do not exist.

**users**

| Column | Type | Notes |
|---|---|---|
| username | VARCHAR(100) | Primary key |
| password_hash | VARCHAR(255) | SHA-256 hash, not plain text |

**trains**

| Column | Type | Notes |
|---|---|---|
| train_no | INT | Primary key |
| train_name | VARCHAR(150) | |

**bookings**

| Column | Type | Notes |
|---|---|---|
| pnr | BIGINT | Primary key, 10-digit, auto-generated |
| passenger_name | VARCHAR(150) | |
| train_no | INT | |
| train_name | VARCHAR(150) | |
| class_type | VARCHAR(50) | |
| journey_date | VARCHAR(20) | Format `dd-MM-yyyy` |
| source | VARCHAR(100) | |
| destination | VARCHAR(100) | |
| booked_by | VARCHAR(100) | Username who made the booking |
| booked_at | TIMESTAMP | Set automatically by MySQL |

### Sample trains (pre-loaded)

| Train No | Name |
|---|---|
| 12627 | Karnataka Express |
| 12951 | Mumbai Rajdhani |
| 12009 | Shatabdi Express |
| 11039 | Maharashtra Express |
| 12859 | Gitanjali Express |
| 12110 | Panchavati Express |

To add more trains:

```sql
INSERT INTO trains (train_no, train_name) VALUES (12345, 'Your Train Name');
```

---

## How It Works

### Main parts of the code

| Class / Method | Purpose |
|---|---|
| `connect()` | Opens a new MySQL connection using `DB_URL`, `DB_USER` and `DB_PASSWORD`. |
| `hash()` | Converts a password to a SHA-256 hash. |
| `initDatabase()` | Creates the tables and inserts the admin user and sample trains. |
| `authenticate()` | Checks username and hashed password. |
| `findTrainName()` | Looks up a train name from its number. |
| `insertBooking()` | Saves a booking with a unique PNR. Retries on a duplicate PNR (MySQL error 1062). |
| `fetchBooking()` | Reads one booking by PNR. |
| `deleteBooking()` | Deletes a booking by PNR. |
| `Booking` | Model class that holds one booking's data. |
| `main()` | Loads the MySQL driver, calls `initDatabase()`, then opens the login window. Shows a clear popup if the driver or database is not ready. |
| `LoginFrame` | Login window. |
| `MainFrame` | Main window with two tabs. |
| `BookingPanel` | Booking form with validation. |
| `CancelPanel` | PNR input, Fetch button, details view and cancel button. |

### Booking flow

```
Enter train number -> train name fills in automatically
        |
Press "Book Ticket"
        |
Validate all fields
        |
Generate unique 10-digit PNR -> INSERT into bookings
        |
Show confirmation dialog with the PNR
```

### Cancellation flow

```
Enter PNR -> press "Fetch" -> booking details are shown
        |
Press "Cancel Booking"
        |
"Are you sure?" dialog
        |
Yes -> DELETE from bookings        No -> nothing happens
```

---

## Validation Rules

- All fields are required.
- Passenger name can contain only letters, spaces, dots, apostrophes and hyphens.
- Train number must be numeric and must exist in the `trains` table.
- Date must be in `dd-MM-yyyy` format, must be a real date (31-02 is rejected) and cannot be in the past.
- Source and destination cannot be the same.
- PNR must be a 10-digit number.

---

## Key Points (useful for viva)

- **PreparedStatement** is used for every query, which prevents SQL injection.
- **try-with-resources** closes connections, statements and result sets automatically.
- **Passwords are hashed** with SHA-256, so they are not stored as plain text.
- **PNR uniqueness** comes from the primary key. If a random PNR already exists, MySQL reports error 1062 and the code generates a new one.
- **Strict date parsing** (`ResolverStyle.STRICT`) rejects impossible dates.
- **DocumentListener** on the train number field gives the live auto-fill of the train name.
- **Explicit driver loading** with `Class.forName` gives a clear startup message if the jar is missing.
- **Separation of concerns:** the UI classes call the database methods and never write SQL themselves.

---

## Troubleshooting

| Error | Fix |
|---|---|
| `Access denied for user 'root'` | `DB_USER` or `DB_PASSWORD` in the code is wrong. Test the same login in Workbench. |
| `Unknown database 'railway'` | Create it first: `CREATE DATABASE railway;` |
| `Communications link failure` | MySQL server is not running, or the port is not 3306. |
| "MySQL JDBC driver not found" popup | The MySQL Connector/J jar is missing from the `-cp` classpath, or the jar name in the command is wrong. |
| "Could not start MySQL database" popup | MySQL is not running, the `railway` database does not exist, or `DB_USER` / `DB_PASSWORD` is wrong. The popup also shows the exact MySQL message. |
| "Access denied" on the app login | Use `admin` / `admin123`. |
| "Invalid date" | Use `dd-MM-yyyy`, for example `25-12-2026`. |
| "Train number does not exist" | Use a sample train number or add the train to the `trains` table. |

---

## Notes

- **Do not upload your real MySQL password.** Before putting this project on GitHub or sharing the file, change `DB_PASSWORD` back to a placeholder such as `"your_password"`.
- SHA-256 is fine for a college project. A real system would use a salted, slow hash such as BCrypt or PBKDF2.
- Any logged-in user can cancel any PNR. The `booked_by` column is stored if you want to restrict this later.

---

## Possible Improvements

- Add a user registration screen
- Let users cancel only their own bookings
- Add seat availability and fare calculation
- Add a booking history view
- Replace the date text field with a date picker
