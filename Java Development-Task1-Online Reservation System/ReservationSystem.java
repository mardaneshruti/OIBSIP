import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Train Reservation System - Java Swing + JDBC + MySQL
 *
 * Features: Login, Book ticket (auto PNR), Cancel by PNR (with confirmation).
 * Default login: admin / admin123
 *
 * Before running:
 * 1. Create the MySQL database: CREATE DATABASE railway;
 * 2. Update DB_USER and DB_PASSWORD below.
 * 3. Add MySQL Connector/J to the Java classpath.
 */
public class ReservationSystem {

    // ===================== DATABASE CONFIGURATION =====================
    private static final String DB_URL =
            "jdbc:mysql://localhost:3306/railway?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "Pass@2002";

    static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);

    static final String[] CLASSES = {
            "Sleeper (SL)", "AC 3 Tier (3A)", "AC 2 Tier (2A)",
            "AC First (1A)", "Chair Car (CC)"
    };

    // ===================== DATABASE CONNECTION =====================
    static Connection connect() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    // ===================== PASSWORD HASHING =====================
    // Kept consistent with the original project. For a production system,
    // use a password-hashing algorithm such as BCrypt or PBKDF2.
    static String hash(String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // ===================== DATABASE INITIALIZATION =====================
    static void initDatabase() throws SQLException {
        try (Connection c = connect(); Statement st = c.createStatement()) {

            st.execute(
                    "CREATE TABLE IF NOT EXISTS users (" +
                            "username VARCHAR(100) PRIMARY KEY, " +
                            "password_hash VARCHAR(255) NOT NULL)"
            );

            st.execute(
                    "CREATE TABLE IF NOT EXISTS trains (" +
                            "train_no INT PRIMARY KEY, " +
                            "train_name VARCHAR(150) NOT NULL)"
            );

            st.execute(
                    "CREATE TABLE IF NOT EXISTS bookings (" +
                            "pnr BIGINT PRIMARY KEY, " +
                            "passenger_name VARCHAR(150) NOT NULL, " +
                            "train_no INT NOT NULL, " +
                            "train_name VARCHAR(150) NOT NULL, " +
                            "class_type VARCHAR(50) NOT NULL, " +
                            "journey_date VARCHAR(20) NOT NULL, " +
                            "source VARCHAR(100) NOT NULL, " +
                            "destination VARCHAR(100) NOT NULL, " +
                            "booked_by VARCHAR(100) NOT NULL, " +
                            "booked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"
            );

            // Create the default admin account if it does not already exist.
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT IGNORE INTO users(username, password_hash) VALUES(?, ?)")) {
                ps.setString(1, "admin");
                ps.setString(2, hash("admin123"));
                ps.executeUpdate();
            }

            // Insert sample trains if they do not already exist.
            Object[][] trains = {
                    {12627, "Karnataka Express"},
                    {12951, "Mumbai Rajdhani"},
                    {12009, "Shatabdi Express"},
                    {11039, "Maharashtra Express"},
                    {12859, "Gitanjali Express"},
                    {12110, "Panchavati Express"}
            };

            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT IGNORE INTO trains(train_no, train_name) VALUES(?, ?)")) {
                for (Object[] t : trains) {
                    ps.setInt(1, (Integer) t[0]);
                    ps.setString(2, (String) t[1]);
                    ps.executeUpdate();
                }
            }
        }
    }

    // ===================== AUTHENTICATION =====================
    static boolean authenticate(String user, String pass) throws SQLException {
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT 1 FROM users WHERE username = ? AND password_hash = ?")) {
            ps.setString(1, user);
            ps.setString(2, hash(pass));

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // ===================== TRAIN LOOKUP =====================
    static String findTrainName(int trainNo) throws SQLException {
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT train_name FROM trains WHERE train_no = ?")) {
            ps.setInt(1, trainNo);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    // ===================== INSERT BOOKING =====================
    /** Inserts a booking with a unique 10-digit PNR; retries on duplicate PNR. */
    static long insertBooking(Booking b, String bookedBy) throws SQLException {
        String sql = "INSERT INTO bookings(pnr, passenger_name, train_no, train_name, class_type, " +
                "journey_date, source, destination, booked_by) VALUES(?,?,?,?,?,?,?,?,?)";

        for (int attempt = 0; attempt < 5; attempt++) {
            long pnr = ThreadLocalRandom.current().nextLong(1_000_000_000L, 10_000_000_000L);

            try (Connection c = connect();
                 PreparedStatement ps = c.prepareStatement(sql)) {

                ps.setLong(1, pnr);
                ps.setString(2, b.passenger);
                ps.setInt(3, b.trainNo);
                ps.setString(4, b.trainName);
                ps.setString(5, b.classType);
                ps.setString(6, b.date);
                ps.setString(7, b.source);
                ps.setString(8, b.destination);
                ps.setString(9, bookedBy);

                ps.executeUpdate();
                return pnr;

            } catch (SQLException e) {
                // MySQL error code 1062 means a duplicate-key violation.
                // Retry only for that case; propagate all other database errors.
                if (e.getErrorCode() != 1062) {
                    throw e;
                }
            }
        }

        throw new SQLException("Could not generate a unique PNR. Please try again.");
    }

    // ===================== FETCH BOOKING =====================
    static Booking fetchBooking(long pnr) throws SQLException {
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT * FROM bookings WHERE pnr = ?")) {
            ps.setLong(1, pnr);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }

                Booking b = new Booking();
                b.pnr = rs.getLong("pnr");
                b.passenger = rs.getString("passenger_name");
                b.trainNo = rs.getInt("train_no");
                b.trainName = rs.getString("train_name");
                b.classType = rs.getString("class_type");
                b.date = rs.getString("journey_date");
                b.source = rs.getString("source");
                b.destination = rs.getString("destination");
                return b;
            }
        }
    }

    // ===================== DELETE BOOKING =====================
    static boolean deleteBooking(long pnr) throws SQLException {
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement(
                     "DELETE FROM bookings WHERE pnr = ?")) {
            ps.setLong(1, pnr);
            return ps.executeUpdate() == 1;
        }
    }

    // ===================== MODEL =====================
    static class Booking {
        long pnr;
        String passenger, trainName, classType, date, source, destination;
        int trainNo;

        String details() {
            return "PNR              : " + pnr + "\n"
                    + "Passenger        : " + passenger + "\n"
                    + "Train            : " + trainNo + " - " + trainName + "\n"
                    + "Class            : " + classType + "\n"
                    + "Date of Journey  : " + date + "\n"
                    + "From             : " + source + "\n"
                    + "To               : " + destination;
        }
    }

    // ===================== UI HELPERS =====================
    static void addRow(JPanel p, int row, String label, JComponent field) {
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 8, 6, 8);
        gc.gridy = row;
        gc.gridx = 0;
        gc.anchor = GridBagConstraints.WEST;
        p.add(new JLabel(label), gc);

        gc.gridx = 1;
        gc.weightx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        p.add(field, gc);
    }

    static void error(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    static void dbError(Component parent, SQLException e) {
        error(parent, "Database error: " + e.getMessage());
    }

    // ===================== LOGIN =====================
    static class LoginFrame extends JFrame {
        private final JTextField userField = new JTextField(15);
        private final JPasswordField passField = new JPasswordField(15);

        LoginFrame() {
            super("Train Reservation - Login");
            setDefaultCloseOperation(EXIT_ON_CLOSE);

            JPanel form = new JPanel(new GridBagLayout());
            form.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));
            addRow(form, 0, "Username:", userField);
            addRow(form, 1, "Password:", passField);

            JButton loginBtn = new JButton("Login");
            loginBtn.addActionListener(e -> doLogin());
            getRootPane().setDefaultButton(loginBtn);

            JPanel btnPanel = new JPanel();
            btnPanel.add(loginBtn);

            add(form, BorderLayout.CENTER);
            add(btnPanel, BorderLayout.SOUTH);
            pack();
            setLocationRelativeTo(null);
        }

        private void doLogin() {
            String user = userField.getText().trim();
            String pass = new String(passField.getPassword());

            if (user.isEmpty() || pass.isEmpty()) {
                error(this, "Please enter both username and password.");
                return;
            }

            try {
                if (authenticate(user, pass)) {
                    dispose();
                    new MainFrame(user).setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(
                            this,
                            "Access denied: invalid username or password.",
                            "Access Denied",
                            JOptionPane.ERROR_MESSAGE
                    );
                    passField.setText("");
                }
            } catch (SQLException ex) {
                dbError(this, ex);
            }
        }
    }

    // ===================== MAIN WINDOW =====================
    static class MainFrame extends JFrame {
        MainFrame(String username) {
            super("Train Reservation System - Logged in as " + username);
            setDefaultCloseOperation(EXIT_ON_CLOSE);

            JTabbedPane tabs = new JTabbedPane();
            tabs.addTab("Book Ticket", new BookingPanel(username));
            tabs.addTab("Cancel Ticket", new CancelPanel());

            add(tabs);
            setSize(520, 440);
            setLocationRelativeTo(null);
        }
    }

    // ===================== BOOKING PANEL =====================
    static class BookingPanel extends JPanel {
        private final String username;
        private final JTextField nameField = new JTextField(20);
        private final JTextField trainNoField = new JTextField(20);
        private final JTextField trainNameField = new JTextField(20);
        private final JComboBox<String> classBox = new JComboBox<>(CLASSES);
        private final JTextField dateField = new JTextField(20);
        private final JTextField sourceField = new JTextField(20);
        private final JTextField destField = new JTextField(20);

        BookingPanel(String username) {
            this.username = username;
            setLayout(new BorderLayout());

            trainNameField.setEditable(false);
            dateField.setToolTipText("Format: dd-MM-yyyy (e.g. 25-12-2026)");

            JPanel form = new JPanel(new GridBagLayout());
            form.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
            addRow(form, 0, "Passenger Name:", nameField);
            addRow(form, 1, "Train Number:", trainNoField);
            addRow(form, 2, "Train Name:", trainNameField);
            addRow(form, 3, "Class:", classBox);
            addRow(form, 4, "Date (dd-MM-yyyy):", dateField);
            addRow(form, 5, "Source Station:", sourceField);
            addRow(form, 6, "Destination Station:", destField);

            JButton bookBtn = new JButton("Book Ticket");
            JButton clearBtn = new JButton("Clear");
            bookBtn.addActionListener(e -> doBook());
            clearBtn.addActionListener(e -> clearForm());

            JPanel btns = new JPanel();
            btns.add(bookBtn);
            btns.add(clearBtn);

            add(form, BorderLayout.CENTER);
            add(btns, BorderLayout.SOUTH);

            // Auto-populate train name as the train number is typed.
            trainNoField.getDocument().addDocumentListener(new DocumentListener() {
                public void insertUpdate(DocumentEvent e) {
                    updateTrainName();
                }

                public void removeUpdate(DocumentEvent e) {
                    updateTrainName();
                }

                public void changedUpdate(DocumentEvent e) {
                    updateTrainName();
                }
            });
        }

        private void updateTrainName() {
            String text = trainNoField.getText().trim();

            if (text.isEmpty()) {
                trainNameField.setText("");
                return;
            }

            try {
                String name = findTrainName(Integer.parseInt(text));
                trainNameField.setText(name == null ? "(train not found)" : name);
            } catch (NumberFormatException ex) {
                trainNameField.setText("(invalid number)");
            } catch (SQLException ex) {
                trainNameField.setText("(database error)");
            }
        }

        private void doBook() {
            String name = nameField.getText().trim();
            String trainText = trainNoField.getText().trim();
            String dateText = dateField.getText().trim();
            String src = sourceField.getText().trim();
            String dst = destField.getText().trim();

            // ---- validation ----
            if (name.isEmpty() || trainText.isEmpty() || dateText.isEmpty()
                    || src.isEmpty() || dst.isEmpty()) {
                error(this, "All fields are required.");
                return;
            }

            if (!name.matches("[A-Za-z .'-]+")) {
                error(this, "Passenger name can contain only letters and spaces.");
                return;
            }

            int trainNo;
            try {
                trainNo = Integer.parseInt(trainText);
            } catch (NumberFormatException ex) {
                error(this, "Train number must be numeric.");
                return;
            }

            LocalDate date;
            try {
                date = LocalDate.parse(dateText, DATE_FMT);
            } catch (Exception ex) {
                error(this, "Invalid date. Use the format dd-MM-yyyy (e.g. 25-12-2026).");
                return;
            }

            if (date.isBefore(LocalDate.now())) {
                error(this, "Date of journey cannot be in the past.");
                return;
            }

            if (src.equalsIgnoreCase(dst)) {
                error(this, "Source and destination cannot be the same.");
                return;
            }

            try {
                String trainName = findTrainName(trainNo);
                if (trainName == null) {
                    error(this, "Train number " + trainNo + " does not exist.");
                    return;
                }

                Booking b = new Booking();
                b.passenger = name;
                b.trainNo = trainNo;
                b.trainName = trainName;
                b.classType = (String) classBox.getSelectedItem();
                b.date = date.format(DATE_FMT);
                b.source = src;
                b.destination = dst;
                b.pnr = insertBooking(b, username);

                JOptionPane.showMessageDialog(
                        this,
                        "Booking Confirmed!\n\n" + b.details()
                                + "\n\nPlease save your PNR number.",
                        "Booking Confirmation",
                        JOptionPane.INFORMATION_MESSAGE
                );

                clearForm();

            } catch (SQLException ex) {
                dbError(this, ex);
            }
        }

        private void clearForm() {
            nameField.setText("");
            trainNoField.setText("");
            trainNameField.setText("");
            classBox.setSelectedIndex(0);
            dateField.setText("");
            sourceField.setText("");
            destField.setText("");
        }
    }

    // ===================== CANCEL PANEL =====================
    static class CancelPanel extends JPanel {
        private final JTextField pnrField = new JTextField(15);
        private final JTextArea detailsArea = new JTextArea(9, 30);
        private final JButton cancelBtn = new JButton("Cancel Booking");
        private Booking current;

        CancelPanel() {
            setLayout(new BorderLayout(8, 8));
            setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            JButton fetchBtn = new JButton("Fetch");
            JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
            top.add(new JLabel("PNR Number:"));
            top.add(pnrField);
            top.add(fetchBtn);

            detailsArea.setEditable(false);
            detailsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
            detailsArea.setBorder(BorderFactory.createTitledBorder("Booking Details"));

            cancelBtn.setEnabled(false);
            JPanel bottom = new JPanel();
            bottom.add(cancelBtn);

            add(top, BorderLayout.NORTH);
            add(new JScrollPane(detailsArea), BorderLayout.CENTER);
            add(bottom, BorderLayout.SOUTH);

            fetchBtn.addActionListener(e -> doFetch());
            cancelBtn.addActionListener(e -> doCancel());
        }

        private void doFetch() {
            current = null;
            cancelBtn.setEnabled(false);
            detailsArea.setText("");

            String text = pnrField.getText().trim();

            if (text.isEmpty()) {
                error(this, "Please enter a PNR number.");
                return;
            }

            if (!text.matches("\\d{10}")) {
                error(this, "PNR must be a 10-digit number.");
                return;
            }

            try {
                Booking b = fetchBooking(Long.parseLong(text));

                if (b == null) {
                    error(this, "No booking found for PNR " + text + ".");
                    return;
                }

                current = b;
                detailsArea.setText(b.details());
                cancelBtn.setEnabled(true);

            } catch (SQLException ex) {
                dbError(this, ex);
            }
        }

        private void doCancel() {
            if (current == null) {
                return;
            }

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to cancel the booking with PNR " + current.pnr + "?",
                    "Confirm Cancellation",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (choice != JOptionPane.YES_OPTION) {
                return;
            }

            try {
                if (deleteBooking(current.pnr)) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Booking with PNR " + current.pnr + " has been cancelled.",
                            "Cancelled",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                    current = null;
                    detailsArea.setText("");
                    pnrField.setText("");
                    cancelBtn.setEnabled(false);

                } else {
                    error(this, "Booking could not be cancelled (it may already be removed).");
                }

            } catch (SQLException ex) {
                dbError(this, ex);
            }
        }
    }

    // ===================== ENTRY POINT =====================
    public static void main(String[] args) {
        try {
            // Explicit driver loading gives a clear startup error if the JAR is missing.
            Class.forName("com.mysql.cj.jdbc.Driver");
            initDatabase();

        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(
                    null,
                    "MySQL JDBC driver not found.\n"
                            + "Add MySQL Connector/J to your classpath.\n\n"
                            + e.getMessage(),
                    "Driver Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    null,
                    "Could not start MySQL database:\n" + e.getMessage()
                            + "\n\nCheck that MySQL Server is running, "
                            + "the railway database exists, and DB_USER/DB_PASSWORD are correct.",
                    "Startup Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
