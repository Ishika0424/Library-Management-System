import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class OverdueBooksPanel extends JFrame {
    public OverdueBooksPanel() {
        setTitle("Overdue Books");
        setSize(700, 400);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        String[] columns = {"Issue ID", "Student ID", "Book ID", "Issue Date", "Due Date", "Return Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/smart_library_db", "root", "Rtyui@3456")) {
            String query = "SELECT issue_id, student_id, book_id, issue_date, due_date FROM issued_books " +
                           "WHERE return_date IS NULL AND due_date < CURDATE()";
            try (PreparedStatement stmt = conn.prepareStatement(query);
                 ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    model.addRow(new Object[]{
                            rs.getInt("issue_id"),
                            rs.getInt("student_id"),
                            rs.getInt("book_id"),
                            rs.getDate("issue_date"),
                            rs.getDate("due_date"),
                            "Not Returned"
                    });
                }
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error fetching overdue books: " + e.getMessage());
        }

        add(new JScrollPane(table), BorderLayout.CENTER);
        setVisible(true);
    }
}
