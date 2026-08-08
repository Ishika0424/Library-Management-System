import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ManageLibrariansPanel extends JPanel {
    private JTable table;
    private DefaultTableModel tableModel;

    public ManageLibrariansPanel() {
        setLayout(new BorderLayout());

        JLabel title = new JLabel("Manage Librarians", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        add(title, BorderLayout.NORTH);

        // Table setup
        String[] columns = {"User ID", "Username", "Email", "Phone"};
        tableModel = new DefaultTableModel(columns, 0);
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // Bottom Refresh Button
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadLibrarians());
        JPanel btnPanel = new JPanel();
        btnPanel.add(refreshBtn);
        add(btnPanel, BorderLayout.SOUTH);

        loadLibrarians();
    }

    private void loadLibrarians() {
        tableModel.setRowCount(0); // Clear existing data

        try {
            // Connect to MySQL
            Connection conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/smart_library_db", "root", "Rtyui@3456");

            String query = "SELECT user_id, username, email, phone FROM users WHERE role = 'librarian'";
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int userId = rs.getInt("user_id");
                String username = rs.getString("username");
                String email = rs.getString("email");
                String phone = rs.getString("phone");
                tableModel.addRow(new Object[]{userId, username, email, phone});
            }

            conn.close();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to load librarians", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
