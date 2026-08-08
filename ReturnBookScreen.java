import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ReturnBookScreen extends JFrame {
    private String studentUsername;
    private Connection conn;

    public ReturnBookScreen(String username) {
        this.studentUsername = username;

        try {
            this.conn = DBConnection.getConnection();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Database connection failed: " + e.getMessage());
            return;
        }

        setTitle("Return Book - " + studentUsername);
        setSize(400, 300);
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel bookIdLabel = new JLabel("Book ID:");
        JTextField bookIdField = new JTextField(15);
        JButton returnButton = new JButton("Return Book");
        JButton backButton = new JButton("Back");

        gbc.gridx = 0; gbc.gridy = 0;
        add(bookIdLabel, gbc);
        gbc.gridx = 1;
        add(bookIdField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        add(returnButton, gbc);
        gbc.gridy = 2;
        add(backButton, gbc);

        returnButton.addActionListener(e -> {
            String bookId = bookIdField.getText().trim();
            try {
                returnBook(bookId);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        backButton.addActionListener(e -> {
            dispose();
            new StudentDashboard(studentUsername);
        });

        setVisible(true);
    }

    private int getStudentId() throws SQLException {
        String query = "SELECT user_id FROM users WHERE username = ? AND role = 'Student'";
        PreparedStatement stmt = conn.prepareStatement(query);
        stmt.setString(1, studentUsername);
        ResultSet rs = stmt.executeQuery();
        if (rs.next()) {
            return rs.getInt("user_id");
        }
        return -1;
    }

    private void returnBook(String bookId) throws Exception {
        int studentId = getStudentId();
        if (studentId == -1) {
            JOptionPane.showMessageDialog(this, "Student not found.");
            return;
        }

        String checkQuery = "SELECT transaction_id, due_date FROM book_transactions WHERE book_id = ? AND student_id = ? AND status = 'Issued'";
        PreparedStatement checkStmt = conn.prepareStatement(checkQuery);
        checkStmt.setString(1, bookId);
        checkStmt.setInt(2, studentId);
        ResultSet rs = checkStmt.executeQuery();

        if (!rs.next()) {
            JOptionPane.showMessageDialog(this, "Book not borrowed or already returned.");
            return;
        }

        int transactionId = rs.getInt("transaction_id");
        String dueDateStr = rs.getString("due_date");

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date dueDate = sdf.parse(dueDateStr);
        Date returnDate = new Date();

        long diffDays = (returnDate.getTime() - dueDate.getTime()) / (1000 * 60 * 60 * 24);
        double fineAmount = Math.max(0, diffDays * 10.0);

        // Update transaction
        String updateTransaction = "UPDATE book_transactions SET return_date = ?, fine_amount = ?, status = 'Returned' WHERE transaction_id = ?";
        PreparedStatement updateStmt = conn.prepareStatement(updateTransaction);
        updateStmt.setString(1, sdf.format(returnDate));
        updateStmt.setDouble(2, fineAmount);
        updateStmt.setInt(3, transactionId);
        updateStmt.executeUpdate();

        // Update available copies
        String updateBook = "UPDATE books SET available_copies = available_copies + 1 WHERE book_id = ?";
        PreparedStatement bookStmt = conn.prepareStatement(updateBook);
        bookStmt.setString(1, bookId);
        bookStmt.executeUpdate();

        // Add fine and notification if needed
        if (fineAmount > 0) {
            String fineInsert = "INSERT INTO fines (transaction_id, student_id, amount, status, issued_date) VALUES (?, ?, ?, 'Pending', ?)";
            PreparedStatement fineStmt = conn.prepareStatement(fineInsert);
            fineStmt.setInt(1, transactionId);
            fineStmt.setInt(2, studentId);
            fineStmt.setDouble(3, fineAmount);
            fineStmt.setString(4, sdf.format(returnDate));
            fineStmt.executeUpdate();

            String notifInsert = "INSERT INTO notifications (user_id, type, message, status, created_at) VALUES (?, 'Fine', ?, 'Sent', NOW())";
            PreparedStatement notifStmt = conn.prepareStatement(notifInsert);
            notifStmt.setInt(1, studentId);
            notifStmt.setString(2, "Fine of ₹" + fineAmount + " issued for late return.");
            notifStmt.executeUpdate();
        }

        JOptionPane.showMessageDialog(this, "Book returned successfully!" +
                (fineAmount > 0 ? " Fine: ₹" + fineAmount : ""));
        dispose();
        new StudentDashboard(studentUsername);
    }
}
