import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class BorrowingStatusScreen extends JFrame {
    private String studentUsername;
    private Connection conn;

    public BorrowingStatusScreen(String username) {
        this.studentUsername = username;
        try {
            this.conn = DBConnection.getConnection();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Database connection failed: " + e.getMessage());
            return;
        }

        setTitle("Borrowing Status - " + studentUsername);
        setSize(600, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JTextArea statusArea = new JTextArea();
        statusArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(statusArea);
        add(scrollPane, BorderLayout.CENTER);

        JButton backButton = new JButton("Back");
        backButton.addActionListener(e -> {
            dispose();
            new StudentDashboard(studentUsername);
        });
        add(backButton, BorderLayout.SOUTH);

        try {
            int studentId = getStudentId();
            if (studentId == -1) {
                statusArea.setText("Student not found.");
                return;
            }

            String query = "SELECT bt.transaction_id, b.title, bt.issue_date, bt.due_date, bt.status, bt.fine_amount " +
                           "FROM Book_Transactions bt JOIN Books b ON bt.book_id = b.book_id " +
                           "WHERE bt.student_id = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, studentId);
            ResultSet rs = stmt.executeQuery();

            StringBuilder status = new StringBuilder("Borrowing Status:\n\n");
            while (rs.next()) {
                status.append("Book: ").append(rs.getString("title"))
                      .append("\nTransaction ID: ").append(rs.getInt("transaction_id"))
                      .append("\nIssue Date: ").append(rs.getString("issue_date"))
                      .append("\nDue Date: ").append(rs.getString("due_date"))
                      .append("\nStatus: ").append(rs.getString("status"))
                      .append("\nFine: $").append(rs.getDouble("fine_amount"))
                      .append("\n\n");
            }
            statusArea.setText(status.toString());
        } catch (SQLException ex) {
            statusArea.setText("Error: " + ex.getMessage());
        }

        setVisible(true);
    }

    private int getStudentId() throws SQLException {
        String query = "SELECT user_id FROM Users WHERE username = ? AND role = 'Student'";
        PreparedStatement stmt = conn.prepareStatement(query);
        stmt.setString(1, studentUsername);
        ResultSet rs = stmt.executeQuery();
        if (rs.next()) {
            return rs.getInt("user_id");
        }
        return -1;
    }
}