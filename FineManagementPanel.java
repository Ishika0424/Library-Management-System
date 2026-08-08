import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class FineManagementPanel extends JPanel {

    private JTable fineTable;
    private DefaultTableModel model;

    public FineManagementPanel() {
        setLayout(new BorderLayout());

        JLabel title = new JLabel("Fine Management", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        add(title, BorderLayout.NORTH);

        model = new DefaultTableModel(new Object[]{
                "Fine ID", "Student ID", "Book ID", "Issue Date", "Due Date", "Days Overdue", "Fine Amount"
        }, 0);

        fineTable = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(fineTable);
        add(scrollPane, BorderLayout.CENTER);

        JButton markPaidButton = new JButton("Mark as Paid");
        markPaidButton.addActionListener(e -> markFineAsPaid());
        add(markPaidButton, BorderLayout.SOUTH);

        loadFineData();
    }
    private void loadFineData() {
        model.setRowCount(0); // Clear previous data
    
        String url = "jdbc:mysql://localhost:3306/smart_library_db";
        String user = "root";
        String password = "Rtyui@3456";
        String query = """
            SELECT f.fine_id, f.student_id, f.book_id, b.issue_date, b.due_date, f.amount
            FROM fines f
            JOIN borrowed_books b ON f.borrow_id = b.transaction_id
            WHERE f.paid = 0 AND f.student_id IN (1001, 1002)
        """;
        
        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
    
            while (rs.next()) {
                int fineId = rs.getInt("fine_id");
                int studentId = rs.getInt("student_id");
                int bookId = rs.getInt("book_id");
                Date issueDate = rs.getDate("issue_date");
                Date dueDate = rs.getDate("due_date");
                double amount = rs.getDouble("amount");
    
                long daysOverdue = 0;
                if (dueDate != null) {
                    LocalDate today = LocalDate.now();
                    daysOverdue = ChronoUnit.DAYS.between(dueDate.toLocalDate(), today);
                    if (daysOverdue < 0) daysOverdue = 0;
                }
    
                model.addRow(new Object[]{
                        fineId, studentId, bookId, issueDate, dueDate, daysOverdue, "₹" + amount
                });
            }
    
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading fine data: " + e.getMessage());
        }
    }

    private void markFineAsPaid() {
        int selectedRow = fineTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a fine to mark as paid.");
            return;
        }
        int fineId = (int) model.getValueAt(selectedRow, 0);
        String url = "jdbc:mysql://localhost:3306/smart_library_db";
        String user = "root";
        String password = "Rtyui@3456";
        String query = "UPDATE fines SET paid = 1 WHERE fine_id = ?";
        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, fineId);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Fine marked as paid.");
            loadFineData();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error updating fine: " + e.getMessage());
        }
    }
}